#!/usr/bin/env python3
"""Expanded Incursion vanilla protocol edition for Java 1.21.1 and Geyser.
The earlier sector edition remains a distinct fallback. All gameplay runs on server.
"""
from pathlib import Path
import json, shutil, runpy, zipfile, uuid, math
ROOT=Path(__file__).resolve().parents[1]
runpy.run_path(str(ROOT/'compat/generate_crossplay.py'))
OUT=ROOT/'compat/incursion-expanded'
if OUT.exists():shutil.rmtree(OUT)
shutil.copytree(ROOT/'compat/incursion-crossplay',OUT)
F=OUT/'data/incx/function'
DEST=ROOT/'artifacts/crossplay-expanded'
DEST.mkdir(parents=True,exist_ok=True)
def write(path,s):
 p=OUT/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s)
def js(path,obj):write(path,json.dumps(obj,indent=2)+'\n')
def fn(name,lines):write('data/incx/function/'+name+'.mcfunction','\n'.join(lines)+'\n')
def edit(name,old,new):
 p=F/(name+'.mcfunction');s=p.read_text();assert old in s,(name,old);p.write_text(s.replace(old,new))
def append(name,*lines):
 p=F/(name+'.mcfunction');p.write_text(p.read_text()+'\n'.join(lines)+'\n')
def say(s,who='@s'):return 'tellraw '+who+' '+json.dumps({'text':s,'color':'aqua'},separators=(',',':'))
def title(s,who='@s'):return 'title '+who+' title '+json.dumps({'text':s,'color':'gold'},separators=(',',':'))
def score(w,o,n):return f'scoreboard players set {w} {o} {n}'
def give(w,name):
 base,model,n=relics[name]
 return f'give {w} minecraft:{base}[minecraft:custom_data={{incx_relic:"{name}"}},minecraft:custom_model_data={model},minecraft:custom_name=\'{json.dumps({"text":n,"italic":False},ensure_ascii=False)}\',minecraft:max_stack_size=1] 1'
def predicate(name):
 base,_,_=relics[name]
 return f'minecraft:{base}[minecraft:custom_data~{{incx_relic:"{name}"}}]'
def zipdir(path,src):
 with zipfile.ZipFile(path,'w',zipfile.ZIP_DEFLATED) as z:
  for p in sorted(src.rglob('*')):
   if p.is_file():z.write(p,p.relative_to(src).as_posix())
 with zipfile.ZipFile(path) as z:assert z.testzip() is None

js('pack.mcmeta',{'pack':{'pack_format':48,'description':'Incursion Expanded Crossplay — real dimensions, relics, survival season'}})
# Reuse the original mod's dimension data, which uses only vanilla registries.
for src in (ROOT/'src/main/resources/data/incursion_mod/dimension').glob('*.json'):
 js('data/incx/dimension/'+src.name,json.loads(src.read_text()))
js('data/incx/dimension/exile.json',{'type':'minecraft:overworld','generator':{'type':'minecraft:noise','settings':'minecraft:overworld','biome_source':{'type':'minecraft:fixed','biome':'minecraft:desert'}}})
# Lobby and other destinations: separate dimensions, not shared coordinates.
for n in range(1,16):
 dim=f'incx:earth_{n}'
 biome=json.loads((OUT/f'data/incx/dimension/earth_{n}.json').read_text())['generator']['biome_source']['biome'].split(':')[1].replace('_',' ').title()
 fn(f'warp/earth_{n}',[
  f'execute in {dim} run tp @s 0 295 0',
  f'execute in {dim} positioned 0 295 0 run fill -4 294 -4 4 294 4 minecraft:glass replace minecraft:air',
  f'execute in {dim} run spawnpoint @s 0 295 0',
  'effect give @s minecraft:slow_falling 120 0 true',
  title(f'EARTH {n} · {biome.upper()}'),
  say('This is a separate world. Step off the arrival platform and descend safely; set your own bed spawn after arriving.')
 ])
# The original flat dimension surface is -59.
for name,loc,block in [('space',0,'quartz_block'),('summit',-1,'polished_andesite'),('prison',-2,'deepslate_bricks'),('throneworld',-3,'blackstone'),('exile',-4,'sandstone')]:
 dim=f'incx:{name}';y=295 if name=='exile' else -57
 lines=[f'execute in {dim} run tp @s 0 {y} 0',f'execute in {dim} positioned 0 {y} 0 run fill -6 {y-1} -6 6 {y-1} 6 minecraft:{block} replace minecraft:air',f'execute in {dim} run spawnpoint @s 0 {y} 0',title(name.upper())]
 if name=='space':
  lines += ['effect give @s minecraft:slow_falling 30 0 true',say('Orbit station: oxygen 180 seconds; use action 2 to land.')]
 if name=='summit':
  lines += [say('Summit Station: negotiate with the other Earths. Action 25 returns home.')]
 if name=='prison':lines += [say('Prison. Your role powers and travel are suppressed.')]
 if name=='throneworld':
  lines += [f'execute in {dim} run fill -3 {y} 4 3 {y+3} 4 minecraft:polished_blackstone_bricks replace minecraft:air',f'execute in {dim} run fill -1 {y} 2 1 {y} 3 minecraft:gold_block replace minecraft:air',say('Throneworld has formed. Surviving citizens can rebuild here.')]
 if name=='exile':lines += ['effect give @s minecraft:slow_falling 120 0 true',say('Your Earth has been exiled to a distant universe.')]
 fn(f'warp/{name}',lines)
append('warp/current',*[f'execute if score @s incx_loc matches {loc} run function incx:warp/{name}' for name,loc in [('summit',-1),('prison',-2),('throneworld',-3),('exile',-4)]])
# Enforce dimension ownership, rejoin/destroyed-world checks, but allow shared Nether/End for resource progression.
checks=[]
for n in range(1,16):
 checks += [f'execute if score @s incx_loc matches {n} if score #e{n} incx_world matches 4 run return run function incx:permanent_death',
 f'execute if score @s incx_loc matches {n} unless dimension incx:earth_{n} unless dimension minecraft:the_nether unless dimension minecraft:the_end run function incx:warp/earth_{n}']
for name,num in [('space',0),('summit',-1),('prison',-2),('throneworld',-3),('exile',-4)]:
 checks+=[f'execute if score @s incx_loc matches {num} unless dimension incx:{name} run function incx:warp/{name}']
fn('boundary',checks)
edit('host/start','Assigning Earth sectors one player at a time. Terrain is generated at the destination.','Assigning independent Earth dimensions one player at a time. Terrain is generated at each destination.')
edit('init','Incursion Crossplay installed.','Incursion Expanded Crossplay installed.')
edit('player/reset','Incursion Crossplay loaded.','Incursion Expanded Crossplay loaded.')
# New scoreboard fields. Use fresh worlds; migration is explicitly unsupported.
new=['incx_honour','incx_aid_cd','incx_power_cd','incx_prayed','incx_force','incx_jailed','incx_tech','incx_lead','incx_recipe','incx_hunger','incx_penalty','incx_pkill_prev']
edit('init','scoreboard objectives add incx_g dummy','scoreboard objectives add incx_g dummy\n'+'\n'.join('scoreboard objectives add '+x+' dummy' for x in new)+'\nscoreboard objectives add incx_pkills playerKillCount')
edit('init','scoreboard players set #phase incx_g 0','scoreboard players set #phase incx_g 0\nscoreboard players set #stormaxe incx_g 0\nscoreboard players set #contact incx_g 0')
edit('host/reset_state','scoreboard players set #phase incx_g 0','scoreboard players set #phase incx_g 0\nscoreboard players set #stormaxe incx_g 0\nscoreboard players set #contact incx_g 0')
append('player/reset',*[score('@s',x,0) for x in new],'scoreboard players add @s incx_pkills 0','scoreboard players operation @s incx_pkill_prev = @s incx_pkills','tag @s remove incx_donor')
# Citadel station and relational systems.
fn('host/contact',['execute unless score #phase incx_g matches 1..3 run return fail',score('#contact','incx_g',1),say('First Contact unlocked. Summit Station is open (action 24).','@a')])
fn('summit',['execute unless score #contact incx_g matches 1 run return fail','execute unless score @s incx_jailed matches 0 run return fail','execute if entity @s[tag=incx_space] run return fail',score('@s','incx_loc',-1),'function incx:warp/summit'])
fn('return_home',['execute unless score @s incx_jailed matches 0 run return fail','execute unless score @s incx_loc matches -1 run return fail','scoreboard players operation @s incx_loc = @s incx_earth','function incx:warp/current'])
fn('host/jail_tyrant',['execute unless score #phase incx_g matches 3..4 run return fail','execute as @a[tag=incx_tyrant,tag=!incx_dead] run function incx:jail'])
fn('jail',[score('@s','incx_jailed',1),score('@s','incx_loc',-2),'function incx:warp/prison',say('The Tyrant has been jailed.','@a')])
edit('travel','execute unless score @s incx_target matches 1..15 run return fail','execute unless score @s incx_jailed matches 0 run return fail\nexecute unless score @s incx_target matches 1..15 run return fail')
edit('escape','execute unless score #phase incx_g matches 2..3 run return fail','execute unless score @s incx_jailed matches 0 run return fail\nexecute unless score #phase incx_g matches 2..3 run return fail')
edit('ritual','execute unless entity @s[tag=incx_tyrant] run return fail','execute unless score @s incx_jailed matches 0 run return fail\nexecute unless entity @s[tag=incx_tyrant] run return fail')
edit('resolution','@a[tag=incx_tyrant,tag=!incx_dead]','@a[tag=incx_tyrant,tag=!incx_dead,scores={incx_jailed=0}]')
append('resolution','execute if score #ending incx_g matches 6 as @a[tag=incx_playing,tag=!incx_dead,scores={incx_jailed=0}] run '+score('@s','incx_loc',-3),'execute if score #ending incx_g matches 6 as @a[tag=incx_playing,tag=!incx_dead,scores={incx_jailed=0}] run function incx:warp/throneworld')
for n in range(1,16):
 edit(f'vote/{n}/16',f'scoreboard players set #e{n} incx_world 5',f'scoreboard players set #e{n} incx_world 5\nexecute as @a[tag=incx_playing,tag=!incx_dead,scores={{incx_loc={n}}}] run scoreboard players set @s incx_loc -4\nexecute as @a[tag=incx_playing,tag=!incx_dead,scores={{incx_loc=-4}}] run function incx:warp/exile')

# Relics with original Incursion art, native vanilla items and server-validated powers.
relics={'mjolnir':('mace',780001,'Mjolnir'),'stormaxe':('netherite_axe',780002,'Stormaxe'),'balance_gauntlet':('gold_ingot',780003,'Balance Gauntlet'),'balance_gauntlet_active':('gold_ingot',780004,'Balance Gauntlet · Stones'),'balance_gauntlet_cracked':('gold_ingot',780005,'Cracked Balance Gauntlet'),'titan_scanner':('compass',780006,'Titan Scanner'),'uru_ingot':('iron_ingot',780007,'Uru Ingot'),'heart_of_storm':('amethyst_shard',780008,'Heart of the Storm'),'living_worldwood':('oak_log',780009,'Living Worldwood')}
edit('host/assign_roles','give @a[tag=incx_thor] minecraft:trident 1',give('@a[tag=incx_thor]','mjolnir')+'\n'+score('@a[tag=incx_thor]','incx_honour',50))
edit('host/assign_roles','give @a[tag=incx_titan] minecraft:gold_ingot 1',give('@a[tag=incx_titan]','balance_gauntlet'))
edit('midpoint','title @a[tag=incx_playing] title',f'execute as @a[tag=incx_titan,tag=!incx_dead] run clear @s {predicate("balance_gauntlet")}\nexecute as @a[tag=incx_titan,tag=!incx_dead] run '+give('@s','balance_gauntlet_active')+'\ntitle @a[tag=incx_playing] title')
edit('snap','execute unless score #snap incx_g matches 0 run return fail','execute unless score #snap incx_g matches 0 run return fail\nexecute unless items entity @s weapon.mainhand '+predicate('balance_gauntlet_active')+' run return fail')
for n in range(1,16):
 append(f'snap/earth_{n}',f'clear @s {predicate("balance_gauntlet_active")} 1',give('@s','balance_gauntlet_cracked'))
# Base Thor/Titan role bonuses already present. Additional weapon power, honour, prayer.
fn('power',['execute unless score @s incx_jailed matches 0 run return fail','execute unless score @s incx_power_cd matches 0 run return fail','execute if items entity @s weapon.mainhand '+predicate('mjolnir')+' if score @s incx_honour matches 40.. run return run function incx:power/bolt','execute if items entity @s weapon.mainhand '+predicate('stormaxe')+' run return run function incx:power/axe',say('Hold a relic; Mjolnir requires honour 40+.')])
fn('power/bolt',[score('@s','incx_power_cd',200),'effect give @s minecraft:levitation 2 0 true','effect give @s minecraft:slow_falling 12 0 true','particle minecraft:electric_spark ~ ~1 ~ 1 1 1 0.1 16 normal @s','playsound minecraft:entity.lightning_bolt.thunder master @s ~ ~ ~ 0.4 1',say('Mjolnir thunder leap.')])
fn('power/axe',[score('@s','incx_power_cd',200),'execute if entity @s[tag=incx_thor] run effect give @s minecraft:levitation 3 1 true','effect give @s minecraft:slow_falling 12 0 true','effect give @s minecraft:strength 10 1 true','particle minecraft:electric_spark ~ ~1 ~ 1 1 1 0.1 20 normal @s',say('Stormaxe surge.')])
fn('pray',['execute unless entity @s[tag=incx_thor] run return fail','execute unless score #phase incx_g matches 3 run return fail','execute unless score @s incx_prayed matches 0 run return fail',score('@s','incx_prayed',1),'execute if score @s incx_honour matches 70.. run '+score('@s','incx_force',1),'execute if score @s incx_honour matches 70.. run '+title('ALLFATHER FORCE GRANTED'),'execute if score @s incx_honour matches 0..69 run '+say('Judgement denied: protect others to earn honour.'),'execute if score @s incx_honour matches ..-1 run '+title('UNWORTHY')])
fn('aid',['execute unless score @s incx_aid_cd matches 0 run return fail','execute unless items entity @s weapon.mainhand minecraft:bread run return fail','tag @s add incx_donor','execute store result score #tmp incx_g if entity @a[tag=incx_playing,tag=!incx_dead,tag=!incx_donor,distance=..8,nbt={foodLevel:10},limit=1]','execute if score #tmp incx_g matches 1.. run function incx:aid/grant','tag @s remove incx_donor'])
fn('aid/grant',['clear @s minecraft:bread 1','give @a[tag=incx_playing,tag=!incx_dead,tag=!incx_donor,distance=..8,nbt={foodLevel:10},limit=1,sort=nearest] minecraft:bread 1','scoreboard players add @s incx_honour 5',score('@s','incx_aid_cd',6000),say('Aid delivered to a hungry citizen; honour increased.')])
fn('forge',['execute unless entity @s[tag=incx_thor] run return fail','execute unless score #stormaxe incx_g matches 0 run return fail','execute unless block ~ ~-1 ~ minecraft:smithing_table run return fail','execute store result score @s incx_tmp run clear @s minecraft:netherite_ingot 0','execute unless score @s incx_tmp matches 1.. run return fail',f'execute store result score @s incx_tmp run clear @s {predicate("uru_ingot")} 0','execute unless score @s incx_tmp matches 3.. run return fail',f'execute store result score @s incx_tmp run clear @s {predicate("heart_of_storm")} 0','execute unless score @s incx_tmp matches 1.. run return fail',f'execute store result score @s incx_tmp run clear @s {predicate("living_worldwood")} 0','execute unless score @s incx_tmp matches 1.. run return fail','clear @s minecraft:netherite_ingot 1',f'clear @s {predicate("uru_ingot")} 3',f'clear @s {predicate("heart_of_storm")} 1',f'clear @s {predicate("living_worldwood")} 1',score('#stormaxe','incx_g',1),give('@s','stormaxe'),title('STORMAXE FORGED','@a')])
append('host/assign_roles','recipe give @a[tag=incx_playing] incx:uru_ingot','recipe give @a[tag=incx_playing] incx:heart_of_storm','recipe give @a[tag=incx_playing] incx:living_worldwood','recipe give @a[tag=incx_playing] incx:titan_scanner')
# Item components on recipe results. For 1.21.1 craftable via vanilla table, then forge at smithing table.
for name,ingredient,pattern in [('uru_ingot','minecraft:iron_ingot',['III','IAI','III']),('heart_of_storm','minecraft:amethyst_shard',[' I ','IRI',' I ']),('living_worldwood','minecraft:oak_log',[' I ','ISI',' I ']),('titan_scanner','minecraft:compass',[' R ','RIR',' R '])]:
 base,model,label=relics[name]
 pairs={'I':{'item':ingredient},'A':{'item':'minecraft:amethyst_shard'},'R':{'item':'minecraft:redstone'},'S':{'item':'minecraft:gold_ingot'}}
 key={k:v for k,v in pairs.items() if any(k in r for r in pattern)}
 js('data/incx/recipe/'+name+'.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pattern,'key':key,'result':{'id':'minecraft:'+base,'count':1,'components':{'minecraft:custom_data':{'incx_relic':name},'minecraft:custom_model_data':model,'minecraft:custom_name':json.dumps({'text':label,'italic':False}),'minecraft:max_stack_size':1}}})
fn('scan',['execute unless items entity @s weapon.mainhand '+predicate('titan_scanner')+' run return fail','execute unless score @s incx_power_cd matches 0 run return fail',score('@s','incx_power_cd',1200),'execute if entity @a[tag=incx_titan,tag=!incx_dead,distance=..8] run '+say('Scanner detected a nearby anomalous signature; not definitive.'),'execute unless entity @a[tag=incx_titan,tag=!incx_dead,distance=..8] run '+say('Scanner found no unusual signature.')])
edit('tick','scoreboard players remove @a[scores={incx_cd=1..}] incx_cd 1','scoreboard players remove @a[scores={incx_cd=1..}] incx_cd 1\nscoreboard players remove @a[scores={incx_power_cd=1..}] incx_power_cd 1\nscoreboard players remove @a[scores={incx_aid_cd=1..}] incx_aid_cd 1')
append('second','execute as @a[tag=incx_playing,tag=!incx_dead] if score @s incx_pkills > @s incx_pkill_prev run scoreboard players remove @s incx_honour 10','execute as @a[tag=incx_playing] run scoreboard players operation @s incx_pkill_prev = @s incx_pkills','execute if score #phase incx_g matches 3..4 run effect give @a[tag=incx_thor,tag=!incx_dead,scores={incx_force=1}] minecraft:resistance 3 2 true')
actions={24:'summit',25:'return_home',26:'aid',27:'power',28:'pray',29:'forge',30:'scan'}
insert='\n'.join(f'execute if score @s incx_action matches {n} run function incx:{f}' for n,f in actions.items())
p=F/'action.mcfunction';s=p.read_text();i=s.rfind('scoreboard players set @s incx_action 0');p.write_text(s[:i]+insert+'\n'+s[i:])
edit('action','execute unless entity @s[tag=incx_playing,tag=!incx_dead]','execute unless entity @s[tag=incx_playing,tag=!incx_dead,tag=!incx_pending]')
append('help',say('24 Summit | 25 Return home | 26 Give bread to citizen with hunger 10 | 27 Relic leap | 28 Pray | 29 Forge Stormaxe on smithing table | 30 Scan.'))
append('help',say('Forging: 3 Uru Ingots, Heart of the Storm, Living Worldwood and Netherite Ingot. Craft special ingredients in crafting table.'))
# Server-driven particle cues work without client code. These are local effects, not true sky rendering.
sphere=[]
for i in range(12):
 a=2*math.pi*i/12
 sphere.append(f'particle minecraft:end_rod ~{round(6*math.cos(a),2)} ~{round(18+6*math.sin(a),2)} ~-16 0 0 0 0 1 force @s')
fn('sky/near',sphere)
edit('environment','execute if score #phase incx_g matches 3 run effect give','execute if score #phase incx_g matches 3 as @a[tag=incx_playing,tag=!incx_dead] at @s run function incx:sky/near\nexecute if score #phase incx_g matches 3 run effect give')
# Java and optional translated Bedrock asset packs.
JA=ROOT/'compat/expanded-java-resources';BE=ROOT/'compat/expanded-bedrock-resources'
for p in (JA,BE):
 if p.exists():shutil.rmtree(p)
 p.mkdir()
def asset(path,obj):
 path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(obj,indent=2)+'\n')
asset(JA/'pack.mcmeta',{'pack':{'pack_format':34,'description':'Incursion Expanded Crossplay art (Java 1.21.1)'}})
orig=ROOT/'src/main/resources/assets/incursion_mod/textures/item'
atlas={};mapping={};overrides={}
for name,(base,model,label) in relics.items():
 for dest in (JA/f'assets/incx/textures/item/{name}.png',BE/f'textures/items/{name}.png'):
  dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(orig/f'{name}.png',dest)
 asset(JA/f'assets/incx/models/item/{name}.json',{'parent':'minecraft:item/handheld' if base in ('mace','netherite_axe') else 'minecraft:item/generated','textures':{'layer0':'incx:item/'+name}})
 overrides.setdefault(base,[]).append({'predicate':{'custom_model_data':model},'model':'incx:item/'+name})
 atlas['incx_'+name]={'textures':'textures/items/'+name}
 mapping.setdefault('minecraft:'+base,[]).append({'type':'legacy','custom_model_data':model,'bedrock_identifier':'incx:'+name,'display_name':label,'bedrock_options':{'icon':'incx_'+name,'display_handheld':base in ('mace','netherite_axe')}})
for base,entries in overrides.items():
 # Compass needs its vanilla animation overrides. Omit Java override for compass to avoid replacing standard compass animation;
 # scanner remains readable as a renamed vanilla compass.
 if base=='compass':continue
 if base=='oak_log':
  asset(JA/f'assets/minecraft/models/item/{base}.json',{'parent':'minecraft:block/oak_log','overrides':entries});continue
 asset(JA/f'assets/minecraft/models/item/{base}.json',{'parent':'minecraft:item/handheld' if base in ('mace','netherite_axe') else 'minecraft:item/generated','textures':{'layer0':'minecraft:item/'+base},'overrides':entries})
asset(BE/'manifest.json',{'format_version':2,'header':{'name':'Incursion Crossplay art','description':'Original Incursion relic textures for Bedrock Geyser mappings','uuid':str(uuid.uuid5(uuid.NAMESPACE_URL,'incursion-expanded-bedrock-header')),'version':[1,1,0],'min_engine_version':[1,21,0]},'modules':[{'type':'resources','uuid':str(uuid.uuid5(uuid.NAMESPACE_URL,'incursion-expanded-bedrock-module')),'version':[1,1,0]}]})
asset(BE/'textures/item_texture.json',{'resource_pack_name':'Incursion Expanded','texture_name':'atlas.items','texture_data':atlas})
asset(DEST/'incursion-geyser-mappings.json',{'format_version':2,'items':mapping})
zipdir(DEST/'Incursion-Crossplay-Expanded-1.1-preview.zip',OUT)
zipdir(DEST/'Incursion-Crossplay-Java-Art.zip',JA)
zipdir(DEST/'Incursion-Crossplay-Bedrock-Art.mcpack',BE)
# A vanilla client instance for the user who likes Modrinth; no Java mod/Fabric required.
with zipfile.ZipFile(DEST/'Incursion-Crossplay-Client.mrpack','w',zipfile.ZIP_DEFLATED) as z:
 z.writestr('modrinth.index.json',json.dumps({'formatVersion':1,'game':'minecraft','versionId':'1.1-preview','name':'Incursion Crossplay (Java client)','summary':'Vanilla Java 1.21.1 for joining Incursion Crossplay Expanded','files':[],'dependencies':{'minecraft':'1.21.1'}},indent=2))
 z.write(DEST/'Incursion-Crossplay-Java-Art.zip','overrides/resourcepacks/Incursion-Crossplay-Java-Art.zip')
print('Expanded crossplay:',len(list(F.rglob('*.mcfunction'))),'functions and',len(list((OUT/'data/incx/dimension').glob('*.json'))),'dimensions')
# Optional 3-Earth build for limited free-server RAM. Same gameplay; fewer registered worlds.
# Unused dimension references are parsed as identifiers and never executed with valid setup.
light=DEST/'Incursion-Crossplay-Expanded-3Earth-1.1-preview.zip'
with zipfile.ZipFile(DEST/'Incursion-Crossplay-Expanded-1.1-preview.zip') as source,zipfile.ZipFile(light,'w',zipfile.ZIP_DEFLATED) as z:
 for name in source.namelist():
  if name.startswith('data/incx/dimension/earth_') and int(Path(name).stem.split('_')[-1])>3:continue
  content=source.read(name)
  if name.startswith('data/incx/function/host/setup_') and int(Path(name).stem.split('_')[-1])>3:
   content=(say('This free-host configuration has three Earths. Install the 15-Earth pack in a fresh world for more.','@a')+'\nreturn fail\n').encode()
  if name=='data/incx/function/host/start.mcfunction':
   content=content.replace(b'matches 3..15 run return fail',b'matches 3 run return fail')
  z.writestr(name,content)
with zipfile.ZipFile(light) as z:assert z.testzip() is None
