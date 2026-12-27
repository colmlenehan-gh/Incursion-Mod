#!/usr/bin/env python3
"""Deterministic original art and JSON. No downloaded visual assets."""
import json, math, random, struct, zlib
from pathlib import Path
root=Path(__file__).resolve().parents[1]/'src/main/resources'
a=root/'assets/incursion_mod'; d=root/'data/incursion_mod'
def write_json(p,obj):
 p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(obj,indent=2)+'\n')
def png(p,w,h,f):
 p.parent.mkdir(parents=True,exist_ok=True)
 def chunk(t,x):return struct.pack('>I',len(x))+t+x+struct.pack('>I',zlib.crc32(t+x)&0xffffffff)
 px=b''.join(b'\0'+b''.join(bytes(f(x,y)) for x in range(w)) for y in range(h))
 p.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',w,h,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(px))+chunk(b'IEND',b''))
items={'mjolnir':('Mjolnir',(164,188,213)), 'balance_gauntlet':('Balance Gauntlet',(220,153,43)), 'stormaxe':('Stormaxe',(55,196,217)), 'core_bomb':('Core Bomb',(213,63,75)), 'escape_pod':('Escape Pod',(100,174,224)), 'concord_cell':('Concord Cell',(90,221,167)), 'anchor_cell':('Anchor Cell',(144,133,217)), 'uru_ingot':('Uru Ingot',(161,181,206)), 'heart_of_storm':('Heart of the Storm',(74,212,245)), 'living_worldwood':('Living Worldwood',(117,172,78)), 'field_guide':('Incursion Field Guide',(228,191,120)), 'project_cell':('Project Cell',(215,140,75)), 'shield_cell':('Shield Cell',(83,197,245)), 'oxygen_canister':('Oxygen Canister',(84,200,230)), 'raw_uru':('Raw Uru',(146,159,182)), 'titan_scanner':('Singularity Scanner',(195,93,207)), 'ship_drive':('Orbit Drive',(90,140,225)), 'fuel_cell':('Fuel Cell',(222,165,73)), 'missile_token':('Meteor Charge',(203,95,84)), 'ark_kit':('Ark Kit',(104,189,228)), 'merger_crystal':('Merger Crystal',(183,105,227)), 'banishment_key':('Banishment Key',(94,79,167)), 'bargain_seal':('Bargain Seal',(52,182,93))}
def art(key,c):
 def f(x,y):
  rr=(x-7.5)**2+(y-7.5)**2
  if key=='mjolnir': inside=(2<=x<=13 and 2<=y<=6) or (7<=x<=8 and 6<=y<=14)
  elif key=='stormaxe':inside=(6<=x<=8 and 3<=y<=14) or (2<=x<=13 and 2<=y<=7 and abs(x-7)<8-y//2)
  elif key=='balance_gauntlet':inside=(4<=x<=11 and 5<=y<=13) or (3<=x<=12 and 2<=y<=6 and x not in [5,8,11])
  elif key=='escape_pod':inside=(rr<39 and 2<=y<=12) or (4<=x<=11 and y==13)
  elif key=='uru_ingot':inside=3<=x<=12 and 5<=y<=11 and x+y>7 and x+y<23
  elif key=='living_worldwood':inside=4<=x<=11 and 1<=y<=14
  elif key=='field_guide':inside=2<=x<=13 and 2<=y<=13
  else:inside=rr<44 and abs(x-7.5)+abs(y-7.5)<9
  if not inside:return (0,0,0,0)
  shade=(1.15 if x<6 else .76 if x>10 else 1.0)
  if (x+y)%7==0:shade*=.84
  if key=='core_bomb' and 6<=x<=9 and 6<=y<=9:return (255,223,105,255)
  if key=='balance_gauntlet' and 5<=x<=10 and y==7:return (64,172,224,255)
  return tuple(max(0,min(255,int(v*shade))) for v in c)+(255,)
 return f
lang={}
for k,(label,col) in items.items():
 lang['item.incursion_mod.'+k]=label
 png(a/'textures/item'/f'{k}.png',16,16,art(k,col))
 write_json(a/'models/item'/f'{k}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'incursion_mod:item/'+k}})
write_json(a/'lang/en_us.json',lang)
def planet(x,y,n=64):
 xx=(x-(n-1)/2)/(n*.46);yy=(y-(n-1)/2)/(n*.46);r=xx*xx+yy*yy
 if r>1:return (0,0,0,0)
 shade=.50+.5*max(0,math.sqrt(1-r)+xx*.26-yy*.24)
 noise=math.sin(x*.31)*math.cos(y*.28)+math.sin(x*.17+y*.45)*.55
 c=(76,155,105) if noise>.22 else (42,94,174)
 if abs(yy)>.83:c=(211,232,241)
 if r>.90:c=(117,189,238)
 return tuple(int(min(255,v*shade)) for v in c)+(255,)
png(a/'textures/gui/planet.png',64,64,planet)
png(a/'icon.png',128,128,lambda x,y:planet(x,y,128) if (x-63)**2+(y-63)**2<3400 else (18,23,39,255))
recipes={
 'escape_pod':(['ICI','IRI','IPI'],{'I':'minecraft:iron_ingot','C':'minecraft:glass','R':'minecraft:redstone','P':'minecraft:piston'}),
 'core_bomb':(['ORO','RGR','ORO'],{'O':'minecraft:obsidian','R':'minecraft:redstone','G':'minecraft:gunpowder'}),
 'concord_cell':(['DRD','RER','DRD'],{'D':'minecraft:diamond','R':'minecraft:redstone_block','E':'minecraft:ender_pearl'}),
 'anchor_cell':(['OOO','IRI','OOO'],{'O':'minecraft:obsidian','I':'minecraft:iron_block','R':'minecraft:amethyst_shard'}),
 'living_worldwood':(['SSS','SLS','SSS'],{'S':'minecraft:oak_sapling','L':'minecraft:oak_log'}),
 'stormaxe':(['UHU',' IU',' W '],{'U':'incursion_mod:uru_ingot','H':'incursion_mod:heart_of_storm','I':'minecraft:iron_block','W':'incursion_mod:living_worldwood'}),
 'uru_ingot':(['III','IAI','III'],{'I':'minecraft:iron_ingot','A':'minecraft:amethyst_shard'}),
 'heart_of_storm':([' A ','ARA',' A '],{'A':'minecraft:amethyst_shard','R':'minecraft:redstone'}),
 'titan_scanner':(['IRI','RER','IRI'],{'I':'minecraft:iron_ingot','R':'minecraft:redstone','E':'minecraft:ender_eye'}),
 'ship_drive':(['III','RCR','III'],{'I':'minecraft:iron_ingot','R':'minecraft:redstone','C':'minecraft:copper_ingot'}),
 'fuel_cell':([' R ','RCR',' R '],{'R':'minecraft:redstone','C':'minecraft:charcoal'}),
 'oxygen_canister':([' I ','IGI',' I '],{'I':'minecraft:iron_ingot','G':'minecraft:glass_bottle'}),
 'missile_token':(['CRC','RNR','CRC'],{'C':'incursion_mod:project_cell','R':'minecraft:redstone','N':'minecraft:netherite_scrap'}),
 'ark_kit':(['ICI','CPC','ICI'],{'I':'minecraft:iron_block','C':'incursion_mod:project_cell','P':'incursion_mod:escape_pod'}),
 'merger_crystal':(['ACA','CEC','ACA'],{'A':'minecraft:amethyst_shard','C':'incursion_mod:project_cell','E':'minecraft:ender_pearl'}),
 'banishment_key':(['OCO','CEC','OCO'],{'O':'minecraft:obsidian','C':'incursion_mod:project_cell','E':'minecraft:ender_eye'}),
 'bargain_seal':(['GCG','CEC','GCG'],{'G':'minecraft:gold_ingot','C':'incursion_mod:project_cell','E':'minecraft:emerald'}),
 'project_cell':(['IRI','RER','IRI'],{'I':'minecraft:iron_ingot','R':'minecraft:redstone','E':'minecraft:emerald'}),
 'shield_cell':(['ILI','LAL','ILI'],{'I':'minecraft:iron_ingot','L':'minecraft:lapis_lazuli','A':'minecraft:amethyst_shard'}),
 'field_guide':(['P','B'],{'P':'minecraft:paper','B':'minecraft:book'})
}
for name,(pattern,keys) in recipes.items():write_json(d/'recipe'/f'{name}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pattern,'key':{k:{'item':v} for k,v in keys.items()},'result':{'id':'incursion_mod:'+name,'count':1}})
biomes=['plains','badlands','forest','old_growth_pine_taiga','snowy_plains','stony_peaks']
for i in range(1,16):write_json(d/'dimension'/f'earth_{i}.json',{'type':'minecraft:overworld','generator':{'type':'minecraft:noise','settings':'minecraft:overworld','biome_source':{'type':'minecraft:fixed','biome':'minecraft:'+biomes[(i-1)%6]}}})
for n,biome in [('space','the_void'),('summit','plains'),('throneworld','badlands'),('prison','desert')]:
 write_json(d/'dimension'/f'{n}.json',{'type':'minecraft:overworld','generator':{'type':'minecraft:flat','settings':{'biome':'minecraft:'+biome,'layers':[{'height':1,'block':'minecraft:bedrock'},{'height':4,'block':'minecraft:stone'},{'height':1,'block':'minecraft:smooth_stone'}],'structure_overrides':[],'lakes':False,'features':False}}})
print('Generated',len(items),'item textures/models, 19 world definitions,',len(recipes),'recipes, icon and planet art.')
blocks={'core_altar':('Earth Core Altar',(197,80,100)),'concord_terminal':('Concord Terminal',(73,190,152)),'anchor_pylon':('Anchor Pylon',(123,113,201)), 'project_terminal':('Project Terminal',(215,140,75)), 'shield_terminal':('Shield Terminal',(83,197,245)), 'meteor_silo':('Meteor Silo',(203,95,84)), 'ark_dock':('Ark Dock',(104,189,228)), 'merger_pylon':('Merger Pylon',(183,105,227)), 'exile_gate':('Exile Gate',(94,79,167)), 'bargain_altar':('Bargain Altar',(52,182,93)), 'ship_dock':('Spacecraft Hull',(86,130,166)), 'uru_ore':('Uru Ore',(108,123,155)), 'worldwood_log':('Living Worldwood Log',(112,155,64)), 'verdant_ore':('Verdant Ore',(81,187,86)), 'cinder_ore':('Cinder Ore',(230,100,51)), 'tidal_ore':('Tidal Ore',(45,162,211)), 'grove_ore':('Grove Ore',(88,144,76)), 'frost_ore':('Frost Ore',(178,222,247)), 'forge_ore':('Forge Ore',(155,140,130))}
for k,(label,col) in blocks.items():
 def texture(x,y,c=col):
  if x==0 or y==0 or x==15 or y==15:return (23,25,33,255)
  if (x+y)%5==0:return (38,44,55,255)
  if 5<=x<=10 and 5<=y<=10:return (min(255,c[0]+30),min(255,c[1]+30),min(255,c[2]+30),255)
  return c+(255,)
 png(a/'textures/block'/f'{k}.png',16,16,texture)
 write_json(a/'blockstates'/f'{k}.json',{'variants':{'':{'model':'incursion_mod:block/'+k}}})
 write_json(a/'models/block'/f'{k}.json',{'parent':'minecraft:block/cube_all','textures':{'all':'incursion_mod:block/'+k}})
 write_json(a/'models/item'/f'{k}.json',{'parent':'incursion_mod:block/'+k})
 lang['block.incursion_mod.'+k]=label
 write_json(d/'loot_table/blocks'/f'{k}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'incursion_mod:'+({'uru_ore':'raw_uru','worldwood_log':'living_worldwood'}.get(k,k[:-4]+'_shard' if k.endswith('_ore') else k))}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
for k,c in [('concord_terminal','minecraft:diamond'),('anchor_pylon','minecraft:amethyst_shard'),('project_terminal','minecraft:emerald'),('shield_terminal','minecraft:lapis_block'),('meteor_silo','minecraft:redstone_block'),('ark_dock','minecraft:iron_block'),('merger_pylon','minecraft:amethyst_block'),('exile_gate','minecraft:ender_eye'),('bargain_altar','minecraft:gold_block'),('ship_dock','minecraft:iron_block')]:
 write_json(d/'recipe'/f'{k}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['OSO','SCS','OSO'],'key':{'O':{'item':'minecraft:obsidian'},'S':{'item':'minecraft:iron_ingot'},'C':{'item':c}},'result':{'id':'incursion_mod:'+k,'count':1}})
write_json(a/'lang/en_us.json',lang)
essences={'verdant_shard':('Verdant Shard',(81,187,86)),'cinder_shard':('Cinder Shard',(230,100,51)),'tidal_shard':('Tidal Shard',(45,162,211)),'grove_shard':('Grove Shard',(88,144,76)),'frost_shard':('Frost Shard',(178,222,247)),'forge_shard':('Forge Shard',(155,140,130))}
for k,(label,col) in essences.items():
 png(a/'textures/item'/f'{k}.png',16,16,art(k,col))
 write_json(a/'models/item'/f'{k}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'incursion_mod:item/'+k}})
 lang['item.incursion_mod.'+k]=label
write_json(a/'lang/en_us.json',lang)
write_json(d/'recipe/concord_trade.json',{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[{'item':'incursion_mod:verdant_shard'},{'item':'incursion_mod:cinder_shard'},{'item':'incursion_mod:tidal_shard'},{'item':'minecraft:redstone_block'}],'result':{'id':'incursion_mod:concord_cell','count':1}})
write_json(d/'advancement/field_guide.json',{'display':{'icon':{'id':'incursion_mod:field_guide'},'title':{'text':'Across the Incursion'},'description':{'text':'Receive the Incursion field guide.'},'background':'minecraft:textures/block/deepslate.png','frame':'task','show_toast':True,'announce_to_chat':False,'hidden':False},'criteria':{'guide':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':'incursion_mod:field_guide'}]}}}})
# Standalone world preset (select it explicitly when creating a dedicated server or integrated world).
vanilla={
 'minecraft:overworld':{'type':'minecraft:overworld','generator':{'type':'minecraft:noise','settings':'minecraft:overworld','biome_source':{'type':'minecraft:multi_noise','preset':'minecraft:overworld'}}},
 'minecraft:the_nether':{'type':'minecraft:the_nether','generator':{'type':'minecraft:noise','settings':'minecraft:nether','biome_source':{'type':'minecraft:multi_noise','preset':'minecraft:nether'}}},
 'minecraft:the_end':{'type':'minecraft:the_end','generator':{'type':'minecraft:noise','settings':'minecraft:end','biome_source':{'type':'minecraft:the_end'}}}
}
dims=dict(vanilla)
for f in sorted((d/'dimension').glob('*.json')):dims['incursion_mod:'+f.stem]=json.loads(f.read_text())
write_json(d/'worldgen/world_preset/incursion.json',{'dimensions':dims})
write_json(root/'data/minecraft/tags/worldgen/world_preset/normal.json',{'replace':False,'values':['incursion_mod:incursion']})
lang['generator.incursion_mod.incursion']='Incursion Mod'
lang['entity.incursion_mod.spacecraft']='Incursion Spacecraft'
write_json(a/'lang/en_us.json',lang)

# Active stone and cracked-gauntlet visuals use the same persistent item.
base=art('balance_gauntlet',(220,153,43))
stones={(5,6):(225,73,91,255),(7,6):(62,187,255,255),(9,6):(105,230,110,255),(11,6):(185,99,235,255),(7,9):(255,221,89,255),(10,9):(255,140,63,255)}
for key,cracked in [('balance_gauntlet_active',False),('balance_gauntlet_cracked',True)]:
 def special(x,y,cracked=cracked):
  v=base(x,y)
  if cracked and v[3] and (x==y-2 or x==y-3):return (57,42,38,255)
  return stones.get((x,y),v) if not cracked else v
 png(a/'textures/item'/f'{key}.png',16,16,special)
 write_json(a/'models/item'/f'{key}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'incursion_mod:item/'+key}})
write_json(a/'models/item/balance_gauntlet.json',{'parent':'minecraft:item/generated','textures':{'layer0':'incursion_mod:item/balance_gauntlet'},'overrides':[{'predicate':{'custom_model_data':1},'model':'incursion_mod:item/balance_gauntlet_active'},{'predicate':{'custom_model_data':2},'model':'incursion_mod:item/balance_gauntlet_cracked'}]})
lang['entity.incursion_mod.thrown_relic']='Thrown Relic'
write_json(a/'lang/en_us.json',lang)

# Action edition retains both easy craft recipes and original storm interactions.
write_json(root/'data/minecraft/tags/block/mineable/pickaxe.json',{'replace':False,'values':['incursion_mod:'+k for k in blocks if k.endswith('_ore')]})
write_json(root/'data/minecraft/tags/block/needs_iron_tool.json',{'replace':False,'values':['incursion_mod:'+k for k in blocks if k.endswith('_ore')]})
write_json(root/'data/minecraft/tags/block/mineable/axe.json',{'replace':False,'values':['incursion_mod:worldwood_log']})

lang.update({'key.incursion_mod.map':'Incursion map','key.incursion_mod.actions':'Incursion actions','key.categories.incursion_mod':'Incursion Mod','screen.incursion_mod.map':'INC URSION • EARTH MAP'.replace('INC URSION','INCURSION'),'gui.incursion_mod.effects':'Effects: %s','gui.incursion_mod.no_data':'Waiting for server','theme.incursion_mod.green':'Green Frontier','theme.incursion_mod.cinder':'Red Wasteland','theme.incursion_mod.tidal':'Woodland Frontier','theme.incursion_mod.grove':'Ancient Grove','theme.incursion_mod.frost':'Frozen Bastion','theme.incursion_mod.forge':'Highland Forge'})
write_json(a/'lang/en_us.json',lang)

# Affordable action-edition launch equipment. All recipes yield real registered items.
for name,pattern,keys,count in [
 ('ship_dock',['IPI','PCP','IPI'],{'I':'minecraft:iron_ingot','P':'minecraft:oak_planks','C':'minecraft:copper_ingot'},1),
 ('fuel_cell',[' R ','RCR',' R '],{'R':'minecraft:redstone','C':'minecraft:charcoal'},4),
 ('oxygen_canister',[' I ','IGI',' I '],{'I':'minecraft:iron_ingot','G':'minecraft:glass_bottle'},4),
 ('living_worldwood',[' L ','LAL',' L '],{'L':'minecraft:oak_log','A':'minecraft:gold_ingot'},2),
 ('project_cell',['IRI','RCR','IRI'],{'I':'minecraft:iron_ingot','R':'minecraft:redstone','C':'minecraft:copper_ingot'},2)]:
 write_json(d/'recipe'/f'{name}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pattern,'key':{k:{'item':v} for k,v in keys.items()},'result':{'id':'incursion_mod:'+name,'count':count}})
# All recipes become visible on receiving the field guide; use still depends on server research tier.
adv_path=d/'advancement/field_guide.json'
adv=json.loads(adv_path.read_text())
adv['rewards']={'recipes':['incursion_mod:'+f.stem for f in sorted((d/'recipe').glob('*.json'))]}
write_json(adv_path,adv)
