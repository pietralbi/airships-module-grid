from pathlib import Path
import hashlib, sys, zipfile

release = Path(sys.argv[1]) / 'AML-0.1.7-windows.zip'
digest = lambda data: hashlib.sha256(data).hexdigest()
if digest(release.read_bytes()) != Path('scripts/aml.sha256').read_text().strip():
    raise ValueError('AML test package mismatch')
build = Path('.local/grid-build')
# The loader is used by local smoke tests only.
with zipfile.ZipFile(release) as aml:
    (build/'aml-loader.jar').write_bytes(aml.read('aml-loader.jar'))
files = {name: (Path('installer') / name).read_bytes() for name in
         ('ModuleGrid.cmd', 'Setup.ps1', 'Wizard.ps1')}
files['steam.ps1'] = Path('scripts/steam.ps1').read_bytes()
files['modulegrid.jar'] = (build/'mods/modulegrid.jar').read_bytes()
files['modulegrid.jar.sha256'] = digest(files['modulegrid.jar']).encode()
(build/'mods/modulegrid.jar.sha256').write_bytes(files['modulegrid.jar.sha256'])
files['INSTALL.txt'] = Path('workshop/ModuleGrid/INSTALL.txt').read_bytes()
dest = Path('.local/ModuleGrid-0.2.2-windows.zip')
with zipfile.ZipFile(dest,'w') as package:
    for name,data in sorted(files.items()):
        package.writestr(zipfile.ZipInfo(name),data,compress_type=zipfile.ZIP_DEFLATED)
dest.with_suffix('.zip.sha256').write_bytes(digest(dest.read_bytes()).encode())
