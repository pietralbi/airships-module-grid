from pathlib import Path
import hashlib, json, sys, zipfile

release = Path(sys.argv[1]) / 'AML-0.1.3-windows.zip'
digest = lambda data: hashlib.sha256(data).hexdigest()
if digest(release.read_bytes()) != Path('scripts/aml.sha256').read_text().strip():
    raise ValueError('AML package mismatch')
build = Path('.local/grid-build')
with zipfile.ZipFile(release) as aml:
    files = {name:aml.read(name) for name in aml.namelist()}
(build/'aml-loader.jar').write_bytes(files['aml-loader.jar'])
files['modulegrid.jar'] = (build/'mods/modulegrid.jar').read_bytes()
files['modulegrid.jar.sha256'] = digest(files['modulegrid.jar']).encode()
files['bundle.json'] = json.dumps(dict(id='modulegrid',legacy='Airships Module Grid',
                                      oldJar='grid.jar',preferences='selector.properties')).encode()
files['INSTALL.txt'] = Path('workshop/ModuleGrid/INSTALL.txt').read_bytes()
dest = Path('.local/ModuleGrid-0.2.0-windows.zip')
with zipfile.ZipFile(dest,'w') as package:
    for name,data in sorted(files.items()):
        package.writestr(zipfile.ZipInfo(name),data,compress_type=zipfile.ZIP_DEFLATED)
dest.with_suffix('.zip.sha256').write_bytes(digest(dest.read_bytes()).encode())
