#!/usr/bin/env python3
"""Modrinth import pack with verified official Essential index and exact Incursion RC1."""
from pathlib import Path
import json,zipfile,hashlib
root=Path(__file__).resolve().parents[1]
v=json.loads((root/'compat/essential-version.json').read_text())
base=root/'artifacts/v1.0-rc.1/Incursion-Mod-1.0.0-rc.1.mrpack'
target=root/'artifacts/crossplay/Incursion-Essential-1.0-rc.1.mrpack'
with zipfile.ZipFile(base) as old,zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED) as z:
 index=json.loads(old.read('modrinth.index.json'))
 index['name']='Incursion Mod + Essential'
 index['versionId']='1.0.0-rc.1-essential.1'
 index['summary']='Private Java multiplayer pack with Incursion RC1 and Essential 1.5.3'
 index['files']=[{'path':'mods/'+v['filename'],'hashes':{'sha1':v['sha1'],'sha512':v['sha512']},'env':{'client':'required','server':'unsupported'},'downloads':[v['url']],'fileSize':v['size']}]
 z.writestr('modrinth.index.json',json.dumps(index,indent=2))
 for n in old.namelist():
  if n.startswith('overrides/mods/') and n.endswith('.jar'):z.writestr(n,old.read(n))
 z.writestr('overrides/Incursion-Essential-START-HERE.txt','Everyone imports this identical .mrpack in Modrinth App (Java 1.21.1, Fabric). Create a fresh Incursion Mod world preset. Host with Essential pause menu, invite at least 2 friends. Host enables commands and runs /incursion admin setup 3 6 2 300, /incursion admin start, /incursion admin incursion 300. No Realm or paid server required. Host must remain online. Essential is installed from its official Modrinth download; exact live co-hosting not yet verified.')
with zipfile.ZipFile(target) as z:
 assert z.testzip() is None
 index=json.loads(z.read('modrinth.index.json'))
 assert index['dependencies']=={'minecraft':'1.21.1','fabric-loader':'0.16.14'}
 assert index['files'][0]['hashes']['sha1']==v['sha1']
 print(target.name,target.stat().st_size,hashlib.sha256(target.read_bytes()).hexdigest())
