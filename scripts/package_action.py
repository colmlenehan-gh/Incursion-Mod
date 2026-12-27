#!/usr/bin/env python3
"""Build a self-contained private launcher-delivery ZIP from the verified current Fabric JAR."""
from pathlib import Path
import json,zipfile,hashlib
r=Path(__file__).resolve().parents[1]
v=json.loads((r/'compat/essential-version.json').read_text())
jar=r/'build/libs/Incursion-Mod-1.1.0-action.1.jar'
assert jar.is_file(), 'Build the actual Action Edition first'
with zipfile.ZipFile(jar) as j:
 assert j.testzip() is None
 assert json.loads(j.read('fabric.mod.json'))['version']=='1.1.0-action.1'
 assert 'dev/incursion/FlightRuntime.class' in j.namelist()
 assert 'dev/incursion/ActionMenus.class' in j.namelist()
 assert 'data/incursion_mod/recipe/uru_ingot.json' in j.namelist()
out=r/'delivery';out.mkdir(exist_ok=True)
pack=out/'Incursion-Mod-Action-Edition.mrpack'
index={'formatVersion':1,'game':'minecraft','versionId':'1.1.0-action.1','name':'Incursion Mod: Action Edition + Essential','summary':'Fast three-Earth multiplayer, original items, spacecraft and interactive menus.','files':[{'path':'mods/'+v['filename'],'hashes':{'sha1':v['sha1'],'sha512':v['sha512']},'env':{'client':'required','server':'unsupported'},'downloads':[v['url']],'fileSize':v['size']}],'dependencies':{'minecraft':'1.21.1','fabric-loader':'0.16.14'}}
old=r/'artifacts/v1.0-rc.1/Incursion-Mod-1.0.0-rc.1.mrpack'
with zipfile.ZipFile(old) as z,zipfile.ZipFile(pack,'w',zipfile.ZIP_DEFLATED) as p:
 p.writestr('modrinth.index.json',json.dumps(index,indent=2))
 p.writestr('overrides/mods/'+jar.name,jar.read_bytes())
 for n in z.namelist():
  if n.startswith('overrides/mods/fabric-api-') and n.endswith('.jar'):p.writestr(n,z.read(n))
 p.writestr('overrides/START-HERE.txt',(r/'ACTION-EDITION.md').read_text())
with zipfile.ZipFile(pack) as p:
 assert p.testzip() is None and len([n for n in p.namelist() if n.startswith('overrides/mods/')])==2
 assert p.read('overrides/mods/'+jar.name)==jar.read_bytes()
deliver=out/'Incursion-Mod-Action-Edition.zip'
with zipfile.ZipFile(deliver,'w',zipfile.ZIP_DEFLATED) as z:
 z.write(pack,pack.name);z.write(jar,jar.name);z.write(r/'ACTION-EDITION.md','START-HERE.md')
 z.writestr('SHA256SUMS.txt',''.join(hashlib.sha256(x.read_bytes()).hexdigest()+'  '+x.name+'\n' for x in (pack,jar)))
with zipfile.ZipFile(deliver) as z:assert z.testzip() is None
print(deliver,deliver.stat().st_size)
