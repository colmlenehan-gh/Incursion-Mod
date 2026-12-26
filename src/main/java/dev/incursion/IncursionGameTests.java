package dev.incursion;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import java.util.*;
public final class IncursionGameTests implements FabricGameTest {
 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=100)
 public void coreAndDimensions(GameTestHelper h){
  h.setBlock(2,2,2,IncursionMod.CORE_ALTAR);h.assertTrue(h.getBlockState(new net.minecraft.core.BlockPos(2,2,2)).is(IncursionMod.CORE_ALTAR),"Core altar did not place");
  for(int n=1;n<=15;n++)h.assertTrue(h.getLevel().getServer().getLevel(IncursionMod.key("earth_"+n))!=null,"Missing Earth "+n);
  for(String world:List.of("space","summit","throneworld","prison"))h.assertTrue(h.getLevel().getServer().getLevel(IncursionMod.key(world))!=null,"Missing "+world);
  h.setBlock(3,2,2,IncursionMod.PROJECT_TERMINAL);h.assertTrue(h.getBlockState(new net.minecraft.core.BlockPos(3,2,2)).is(IncursionMod.PROJECT_TERMINAL),"Project terminal did not place");h.setBlock(4,2,2,IncursionMod.SHIELD_TERMINAL);h.assertTrue(h.getBlockState(new net.minecraft.core.BlockPos(4,2,2)).is(IncursionMod.SHIELD_TERMINAL),"Shield terminal did not place");h.succeed();
 }
 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=100)
 public void seasonLifecycle(GameTestHelper h){Season s=new Season();var cfg=new Season.Config();cfg.totalCap=6;cfg.earthCap=2;Map<String,String> p=new LinkedHashMap<>();for(int i=0;i<6;i++)p.put("p"+i,"Citizen "+i);s.begin(p,cfg,new Random(13),1000);s.startIncursion(1000,100);h.assertTrue(s.dueMidpoint(51000)&&s.advanceMidpoint(51000)&&s.hardcore,"Midpoint failed");h.assertTrue(!s.advanceMidpoint(51001),"Midpoint duplicated");for(var e:s.earths)e.anchor=true;h.assertTrue(s.resolve()==Season.Ending.HARMONY,"Harmony not reached");h.succeed();}

 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=100)
 public void projectRegistrations(GameTestHelper h){int index=0;for(Season.Project project:Season.Project.values()){var block=IncursionMod.planBlock(project);var item=IncursionMod.planItem(project);h.setBlock(index%3,1,index/3,block);h.assertTrue(h.getBlockState(new net.minecraft.core.BlockPos(index%3,1,index/3)).is(block),"Missing project structure "+project);h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(IncursionMod.MOD_ID),"Missing project item "+project);index++;}h.succeed();}

 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=100)
 public void spaceshipAndRelicEntities(GameTestHelper h){
  ShipEntity ship=h.spawn(IncursionMod.SHIP_TYPE,2,2,2);ship.shipId="test-vessel";
  h.assertTrue(ship.getType()==IncursionMod.SHIP_TYPE,"Spacecraft type not registered");
  net.minecraft.nbt.CompoundTag tag=new net.minecraft.nbt.CompoundTag();ship.saveWithoutId(tag);h.assertTrue(tag.getString("IncursionShip").equals("test-vessel"),"Ship ID missing from entity save");
  ThrownRelic relic=h.spawn(IncursionMod.RELIC_TYPE,3,2,2);relic.setItem(new net.minecraft.world.item.ItemStack(IncursionMod.STORMAXE));h.assertTrue(relic.getItem().is(IncursionMod.STORMAXE),"Projectile did not carry exact relic");ship.discard();relic.discard();h.succeed();
 }
 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=100)
 public void blueprintRequiresEveryBlock(GameTestHelper h){
  var b=Structures.get("concord");net.minecraft.core.BlockPos center=new net.minecraft.core.BlockPos(2,2,2);h.setBlock(center,b.center());for(var c:b.cells())h.setBlock(center.offset(c.x(),c.y(),c.z()),c.block());net.minecraft.core.BlockPos absolute=h.absolutePos(center);h.assertTrue(Structures.matches(h.getLevel(),absolute,b),"Full blueprint not recognized");h.setBlock(center.offset(-1,0,-1),net.minecraft.world.level.block.Blocks.AIR);h.assertTrue(!Structures.matches(h.getLevel(),absolute,b),"Damaged blueprint still accepted");h.succeed();
 }

 /** Embedded network channels and real ServerPlayer objects; not human clients. */
 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=200)
 public void simulatedServerPlayerSeason(GameTestHelper h){
  Season prior=IncursionMod.season;Season.Config priorSetup=IncursionMod.setup;List<net.minecraft.server.level.ServerPlayer> players=new ArrayList<>();
  try{
   IncursionMod.season=new Season();var cfg=new Season.Config();cfg.totalCap=3;cfg.earthCap=1;cfg.techProgression=false;cfg.countdownSeconds=120;IncursionMod.setup=cfg;
   for(int i=0;i<3;i++)players.add(h.makeMockServerPlayerInLevel());
   Map<String,String> roster=new LinkedHashMap<>();for(var p:players)roster.put(IncursionMod.id(p),p.getGameProfile().getName()+roster.size());
   IncursionMod.season.begin(roster,cfg,new Random(44),IncursionMod.now());
   for(var p:players){var c=IncursionMod.citizen(p);IncursionMod.assign(p,c,true);h.assertTrue(p.serverLevel().dimension().equals(IncursionMod.key("earth_"+c.earth)),"Citizen not placed in assigned Earth");}
   var state=IncursionMod.season;var thor=players.stream().filter(p->IncursionMod.id(p).equals(state.thor)).findFirst().orElseThrow();var titan=players.stream().filter(p->IncursionMod.id(p).equals(state.titan)).findFirst().orElseThrow();
   h.assertTrue(IncursionMod.hasGauntlet(titan),"Titan did not receive authentic gauntlet");h.assertTrue(thor.getMaxHealth()>=99,"Thor role health not applied");
   thor.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(IncursionMod.MJOLNIR));IncursionMod.applyStats(thor,IncursionMod.citizen(thor),false);h.assertTrue(thor.getAbilities().mayfly,"Thor weapon flight unavailable");
   thor.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);IncursionMod.applyStats(thor,IncursionMod.citizen(thor),false);h.assertTrue(!thor.getAbilities().mayfly,"Thor flight persisted without weapon");
   long now=IncursionMod.now();state.startIncursion(now,120);state.pause(now+1000);IncursionMod.store.save(state);Season recovered=IncursionMod.store.load();h.assertTrue(recovered.paused&&recovered.remaining(now+99999)==119000,"Paused countdown did not round-trip");IncursionMod.season=recovered;recovered.resume(now+2000);h.assertTrue(recovered.advanceMidpoint(now+62000)&&!recovered.advanceMidpoint(now+62001),"Midpoint not exactly once");for(var e:recovered.earths)e.anchor=true;h.assertTrue(recovered.resolve()==Season.Ending.HARMONY,"Harmony not reached");IncursionMod.store.save(recovered);h.assertTrue(IncursionMod.store.load().ending==Season.Ending.HARMONY,"Ending not saved");h.succeed();
  }finally{for(var p:players)try{h.getLevel().getServer().getPlayerList().remove(p);}catch(Exception ignored){}IncursionMod.season=prior;IncursionMod.setup=priorSetup;IncursionMod.save();}
 }

 /** Loads an actual generated spawn chunk from each Earth; not a concurrent-player benchmark. */
 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=300)
 public void fifteenEarthChunkSmoke(GameTestHelper h){long start=System.nanoTime();for(int n=1;n<=15;n++){var world=h.getLevel().getServer().getLevel(IncursionMod.key("earth_"+n));h.assertTrue(world!=null,"Missing Earth "+n);var chunk=world.getChunk(0,0);h.assertTrue(chunk!=null,"Chunk not generated on Earth "+n);}IncursionMod.LOG.info("15-Earth spawn chunk smoke completed in {} ms",(System.nanoTime()-start)/1000000);h.succeed();}

 @GameTest(template=FabricGameTest.EMPTY_STRUCTURE,timeoutTicks=100)
 public void crossplayDataPackSmoke(GameTestHelper h){
  if(!"1".equals(System.getenv("INCX_DATAPACK_TEST"))){h.succeed();return;}
  var server=h.getLevel().getServer();
  long count=0;for(var id:server.getFunctions().getFunctionNames())if(id.getNamespace().equals("incx"))count++;
  h.assertTrue(count>=924,"Crossplay function parsing incomplete: "+count);
  var source=server.createCommandSourceStack().withSuppressedOutput();
  var commands=server.getCommands();
  commands.performPrefixedCommand(source,"function incx:load");
  var board=server.getScoreboard();var obj=board.getObjective("incx_g");
  h.assertTrue(obj!=null,"Missing crossplay state objective");
  java.util.function.Function<String,net.minecraft.world.scores.ScoreAccess> score=n->board.getOrCreatePlayerScore(net.minecraft.world.scores.ScoreHolder.forNameOnly(n),obj);
  commands.performPrefixedCommand(source,"function incx:host/reset_state");
  commands.performPrefixedCommand(source,"function incx:host/setup_15");
  h.assertTrue(score.apply("#earths").get()==15,"Host setup failed");
  commands.performPrefixedCommand(source,"function incx:host/test_timer");
  h.assertTrue(score.apply("#duration").get()==300,"Test timer not set");
  score.apply("#phase").set(1);
  commands.performPrefixedCommand(source,"function incx:host/incursion");
  h.assertTrue(score.apply("#phase").get()==2&&score.apply("#left").get()==300,"Countdown did not start");
  commands.performPrefixedCommand(source,"function incx:host/midpoint");
  h.assertTrue(score.apply("#phase").get()==3&&score.apply("#left").get()==150,"Midpoint transition failed");
  commands.performPrefixedCommand(source,"function incx:host/resolve");
  h.assertTrue(score.apply("#phase").get()==4,"Resolution did not finish");
  commands.performPrefixedCommand(source,"function incx:host/reset_state");
  h.assertTrue(score.apply("#phase").get()==0,"Reset failed");
  h.succeed();
 }
}
