from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED

root = Path(__file__).parent
if __name__ == '__main__':
    output = root / 'target/filius-dark.jar'
    classes = root / 'target/classes'
    replacements = {p.relative_to(classes).as_posix(): p for p in classes.rglob('*.class')}
    resources = root / 'src/main/resources'
    assets = {p.relative_to(resources).as_posix(): p for p in (resources / 'gfx/darkmode').glob('*.png')}
    assets['gfx/filius-dark.png'] = resources / 'gfx/filius-dark.png'
    with ZipFile('C:/Program Files/Filius/filius.jar') as source, ZipFile(output, 'w', ZIP_DEFLATED) as dest:
        for item in source.infolist():
            if item.filename not in replacements and item.filename not in assets: dest.writestr(item, source.read(item.filename))
        for name, file in replacements.items(): dest.write(file, name)
        for name, file in assets.items(): dest.write(file, name)
    print(output)
