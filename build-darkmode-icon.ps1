$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$source = Join-Path $PSScriptRoot 'src\main\resources\gfx\filius-dark.png'
$output = Join-Path $PSScriptRoot 'src\main\resources\gfx\darkmode'
New-Item -ItemType Directory -Force -Path $output | Out-Null
$sizes = @(16,20,24,32,40,48,64,128,256)
$iconPath = Join-Path $output 'filius-dark.ico'
if ((Test-Path $iconPath) -and (Get-Item $iconPath).LastWriteTimeUtc -ge (Get-Item $source).LastWriteTimeUtc -and
        @($sizes | Where-Object { -not (Test-Path (Join-Path $output ('icon-' + $_ + '.png'))) }).Count -eq 0) {
    Write-Output $iconPath
    return
}
$image = [System.Drawing.Image]::FromFile($source)
$frames = [System.Collections.Generic.List[byte[]]]::new()
try {
    foreach ($size in $sizes) {
        $bitmap = [System.Drawing.Bitmap]::new($size,$size,[System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
        $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
        try {
            $graphics.Clear([System.Drawing.Color]::Transparent)
            $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
            $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
            $graphics.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
            $padding = [Math]::Max(0,[Math]::Round($size / 64))
            $ratio = [Math]::Min(($size-2*$padding)/$image.Width,($size-2*$padding)/$image.Height)
            $width = [int][Math]::Round($image.Width*$ratio)
            $height = [int][Math]::Round($image.Height*$ratio)
            $graphics.DrawImage($image,[int](($size-$width)/2),[int](($size-$height)/2),$width,$height)
            $bitmap.Save((Join-Path $output ('icon-' + $size + '.png')),[System.Drawing.Imaging.ImageFormat]::Png)
            $memory = [System.IO.MemoryStream]::new()
            try { $bitmap.Save($memory,[System.Drawing.Imaging.ImageFormat]::Png); $frames.Add($memory.ToArray()) }
            finally { $memory.Dispose() }
        } finally { $graphics.Dispose(); $bitmap.Dispose() }
    }
} finally { $image.Dispose() }
$stream = [System.IO.File]::Create($iconPath)
$writer = [System.IO.BinaryWriter]::new($stream)
try {
    $writer.Write([uint16]0); $writer.Write([uint16]1); $writer.Write([uint16]$sizes.Count)
    $offset = 6+16*$sizes.Count
    for ($i=0;$i -lt $sizes.Count;$i++) {
        $dimension = if ($sizes[$i] -eq 256) { 0 } else { $sizes[$i] }
        $writer.Write([byte]$dimension); $writer.Write([byte]$dimension)
        $writer.Write([byte]0); $writer.Write([byte]0)
        $writer.Write([uint16]1); $writer.Write([uint16]32)
        $writer.Write([uint32]$frames[$i].Length); $writer.Write([uint32]$offset)
        $offset += $frames[$i].Length
    }
    foreach ($frame in $frames) { $writer.Write([byte[]]$frame) }
} finally { $writer.Dispose(); $stream.Dispose() }
Write-Output $iconPath
