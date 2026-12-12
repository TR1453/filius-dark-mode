Unicode true
!include "MUI2.nsh"
!include "FileFunc.nsh"
!include "LogicLib.nsh"
!include "x64.nsh"
!ifndef STAGE
  !error "STAGE is required"
!endif
!ifndef OUTPUT
  !error "OUTPUT is required"
!endif
Name "Filius Dark Mode"
OutFile "${OUTPUT}"
InstallDir "$LOCALAPPDATA\Programs\Filius Dark Mode"
RequestExecutionLevel user
SetCompressor /SOLID lzma
Icon "${STAGE}\filius-dark.ico"
UninstallIcon "${STAGE}\filius-dark.ico"
VIProductVersion "2.14.0.2"
VIAddVersionKey /LANG=1031 "ProductName" "Filius Dark Mode"
VIAddVersionKey /LANG=1031 "FileDescription" "Filius Dark Mode Setup"
VIAddVersionKey /LANG=1031 "FileVersion" "2.14.0.2"
VIAddVersionKey /LANG=1031 "LegalCopyright" "Filius contributors; GPLv2 or GPLv3"
!define MUI_ABORTWARNING
!define MUI_ICON "${STAGE}\filius-dark.ico"
!define MUI_UNICON "${STAGE}\filius-dark.ico"
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_LICENSE "${STAGE}\GPLv3.txt"
!insertmacro MUI_PAGE_DIRECTORY
!insertmacro MUI_PAGE_INSTFILES
!define MUI_FINISHPAGE_RUN "$INSTDIR\Filius-Dark-Mode.exe"
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "German"
Var Portable
Function .onInit
  ${IfNot} ${RunningX64}
    MessageBox MB_ICONSTOP "Dieses Setup benoetigt Windows x64."
    Abort
  ${EndIf}
  StrCpy $Portable 0
  ${GetParameters} $0
  ClearErrors
  ${GetOptions} $0 "/PORTABLE" $1
  ${IfNot} ${Errors}
    StrCpy $Portable 1
  ${EndIf}
FunctionEnd
Section "Filius Dark Mode"
  SetShellVarContext current
  SetOutPath "$INSTDIR"
  File /r "${STAGE}\*"
  ${If} $Portable == 0
    WriteUninstaller "$INSTDIR\Uninstall.exe"
    CreateDirectory "$SMPROGRAMS\Filius Dark Mode"
    CreateShortCut "$SMPROGRAMS\Filius Dark Mode\Filius Dark Mode.lnk" "$INSTDIR\Filius-Dark-Mode.exe" "" "$INSTDIR\filius-dark.ico"
    CreateShortCut "$DESKTOP\Filius Dark Mode.lnk" "$INSTDIR\Filius-Dark-Mode.exe" "" "$INSTDIR\filius-dark.ico"
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "DisplayName" "Filius Dark Mode"
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "DisplayVersion" "2.14.0.2"
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "UninstallString" '$\"$INSTDIR\Uninstall.exe$\"'
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "InstallLocation" "$INSTDIR"
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "DisplayIcon" "$INSTDIR\filius-dark.ico"
    WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "URLInfoAbout" "https://github.com/TR1453/filius-dark-mode"
    WriteRegDWORD HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "NoModify" 1
    WriteRegDWORD HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode" "NoRepair" 1
    WriteRegStr HKCU "Software\Classes\FiliusDarkMode.Network" "" "Filius-Netzwerk (Dark Mode)"
    WriteRegStr HKCU "Software\Classes\FiliusDarkMode.Network\DefaultIcon" "" "$INSTDIR\filius-dark.ico,0"
    WriteRegStr HKCU "Software\Classes\FiliusDarkMode.Network\shell\open\command" "" '$\"$INSTDIR\Filius-Dark-Mode.exe$\" $\"%1$\"'
    WriteRegStr HKCU "Software\Classes\.fls\OpenWithProgids" "FiliusDarkMode.Network" ""
    System::Call 'shell32::SHChangeNotify(i 0x08000000, i 0, p 0, p 0)'
  ${EndIf}
SectionEnd
Section "Uninstall"
  SetShellVarContext current
  Delete "$DESKTOP\Filius Dark Mode.lnk"
  Delete "$SMPROGRAMS\Filius Dark Mode\Filius Dark Mode.lnk"
  RMDir "$SMPROGRAMS\Filius Dark Mode"
  DeleteRegKey HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\FiliusDarkMode"
  DeleteRegKey HKCU "Software\Classes\FiliusDarkMode.Network"
  DeleteRegValue HKCU "Software\Classes\.fls\OpenWithProgids" "FiliusDarkMode.Network"
  Delete "$INSTDIR\Filius-Dark-Mode.exe"
  Delete "$INSTDIR\filius.jar"
  Delete "$INSTDIR\filius-dark.ico"
  Delete "$INSTDIR\GPLv2.txt"
  Delete "$INSTDIR\GPLv3.txt"
  Delete "$INSTDIR\README.txt"
  Delete "$INSTDIR\dependencies.html"
  Delete "$INSTDIR\licenses.html"
  Delete "$INSTDIR\project-info.html"
  Delete "$INSTDIR\Uninstall.exe"
  RMDir /r "$INSTDIR\java-runtime"
  RMDir /r "$INSTDIR\lib"
  RMDir /r "$INSTDIR\config"
  RMDir /r "$INSTDIR\hilfe"
  RMDir /r "$INSTDIR\img"
  RMDir /r "$INSTDIR\images"
  RMDir /r "$INSTDIR\css"
  RMDir /r "$INSTDIR\tmpl"
  RMDir "$INSTDIR"
  System::Call 'shell32::SHChangeNotify(i 0x08000000, i 0, p 0, p 0)'
SectionEnd
