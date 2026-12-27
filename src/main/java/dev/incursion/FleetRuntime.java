package dev.incursion;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;
import java.util.*;

final class FleetRuntime {
 private static Season state(){return IncursionMod.season;}
 private static long now(){return IncursionMod.now();}
 private static String id(ServerPlayer p){return IncursionMod.id(p);}
 private static ServerPlayer online(String id){return IncursionMod.server.getPlayerList().getPlayer(UUID.fromString(id));}
 private static int run(CommandSourceStack src,java.util.function.Consumer<ServerPlayer> action){return IncursionMod.execute(src,()->action.accept(IncursionMod.player(src)));}
 static void register(CommandDispatcher<CommandSourceStack> d){
  var root=Commands.literal("incursion");var ship=Commands.literal("ship");
  ship.executes(c->run(c.getSource(),FleetRuntime::menu));
  ship.then(Commands.literal("build").then(Commands.argument("ark",BoolArgumentType.bool()).executes(c->run(c.getSource(),p->build(p,BoolArgumentType.getBool(c,"ark"))))));
  ship.then(Commands.literal("invite").then(Commands.argument("player",StringArgumentType.word()).executes(c->run(c.getSource(),p->invite(p,StringArgumentType.getString(c,"player"))))));
  ship.then(Commands.literal("board").then(Commands.argument("id",StringArgumentType.word()).executes(c->run(c.getSource(),p->board(p,StringArgumentType.getString(c,"id"))))));
  ship.then(Commands.literal("leave").executes(c->run(c.getSource(),p->{var s=state().fleet.of(id(p));state().fleet.leave(state(),id(p),s.id);p.stopRiding();})));
  ship.then(Commands.literal("supply").then(Commands.argument("kind",StringArgumentType.word()).then(Commands.argument("amount",IntegerArgumentType.integer(1,64)).executes(c->run(c.getSource(),p->supply(p,StringArgumentType.getString(c,"kind"),IntegerArgumentType.getInteger(c,"amount")))))));
  ship.then(Commands.literal("launch").executes(c->run(c.getSource(),FleetRuntime::launch)));
  ship.then(Commands.literal("plot").then(Commands.argument("earth",IntegerArgumentType.integer(1,15)).executes(c->run(c.getSource(),p->plot(p,IntegerArgumentType.getInteger(c,"earth"))))));
  ship.then(Commands.literal("permit").then(Commands.argument("id",StringArgumentType.word()).executes(c->run(c.getSource(),p->{state().fleet.permit(state(),id(p),StringArgumentType.getString(c,"id"));IncursionMod.tell(p,"Landing request approved.");}))));
  ship.then(Commands.literal("land").then(Commands.argument("emergency",BoolArgumentType.bool()).executes(c->run(c.getSource(),p->land(p,BoolArgumentType.getBool(c,"emergency"))))));
  ship.then(Commands.literal("distress").executes(c->run(c.getSource(),p->{var s=state().fleet.of(id(p));state().fleet.distress(state(),id(p),s.id);IncursionMod.announce("Distress signal from ship "+s.id+" in orbit "+s.orbit);})));
  ship.then(Commands.literal("list").executes(c->run(c.getSource(),p->{for(var s:state().fleet.ships.values())IncursionMod.tell(p,s.id+" "+s.stage+" orbit "+s.orbit+(s.distress?" DISTRESS":""));})));
  d.register(root.then(ship));
 }
 private static void build(ServerPlayer p,boolean ark){
  var citizen=IncursionMod.requireCitizen(p);IncursionMod.requireTech(citizen,ark?4:3);if(!p.serverLevel().dimension().equals(IncursionMod.key("earth_"+citizen.earth))||!p.getInventory().contains(new ItemStack(IncursionMod.SHIP_DRIVE)))throw new IllegalArgumentException("Build at a home Earth Ship Dock with an Orbit Drive");
  BlockPos center;if(state().config.actionMode){center=null;BlockPos at=p.blockPosition();for(BlockPos pos:BlockPos.betweenClosed(at.offset(-4,-3,-4),at.offset(4,3,4)))if(p.serverLevel().getBlockState(pos).is(IncursionMod.SHIP_DOCK)){center=pos.immutable();break;}if(center==null)throw new IllegalArgumentException("Place a Spacecraft Hull and stand within four blocks.");}else center=Structures.nearby(p,"ship");
  var s=state().fleet.build(state(),id(p),ark,center.getX(),center.getY()+1,center.getZ(),now());IncursionMod.consume(p,IncursionMod.SHIP_DRIVE,1);IncursionMod.tell(p,"Commissioned ship "+s.id+". Invite crew, supply fuel and oxygen, then launch.");physical(s);
 }
 private static boolean near(ServerPlayer p,FleetState.Ship s){
  ServerLevel world=s.stage==FleetState.Stage.DOCKED?IncursionMod.earthWorld(s.home):IncursionMod.server.getLevel(IncursionMod.key("space"));int[] pos=coords(s);return p.serverLevel()==world&&p.position().distanceTo(new net.minecraft.world.phys.Vec3(pos[0]+.5,pos[1],pos[2]+.5))<12;
 }
 private static void invite(ServerPlayer p,String target){
  var s=state().fleet.of(id(p));ServerPlayer q=IncursionMod.server.getPlayerList().getPlayerByName(target);if(q==null||!near(p,s)||!near(q,s))throw new IllegalArgumentException("Invite a nearby online citizen at your dock");state().fleet.invite(state(),id(p),s.id,id(q));IncursionMod.tell(q,"Ship invitation from "+p.getName().getString()+". /incursion ship board "+s.id);
 }
 static void board(ServerPlayer p,String shipId){
  FleetState.Ship s=state().fleet.get(shipId);if(!near(p,s))throw new IllegalArgumentException("Stand near the docked spacecraft");state().fleet.board(state(),id(p),shipId);ShipEntity e=physical(s);if(e!=null)p.startRiding(e,true);IncursionMod.tell(p,"Joined ship "+shipId);
 }
 private static Item supplyItem(String kind){return switch(kind){case "fuel"->IncursionMod.FUEL_CELL;case "oxygen"->IncursionMod.OXYGEN_CANISTER;case "food"->Items.BREAD;case "repair"->Items.IRON_INGOT;default->throw new IllegalArgumentException("Choose fuel, oxygen, food or repair");};}
 private static void supply(ServerPlayer p,String kind,int amount){
  var s=state().fleet.of(id(p));if(!near(p,s))throw new IllegalArgumentException("Stand near your ship");Item item=supplyItem(kind);int count=0;for(int i=0;i<p.getInventory().getContainerSize();i++){ItemStack st=p.getInventory().getItem(i);if(st.is(item))count+=st.getCount();}if(count<amount)throw new IllegalArgumentException("Not enough supplies");
  state().fleet.supply(state(),id(p),s.id,kind,amount);IncursionMod.consume(p,item,amount);IncursionMod.tell(p,"Supplies loaded: "+kind+" "+amount);
 }
 private static void launch(ServerPlayer p){
  var s=state().fleet.of(id(p));for(String member:s.crew){ServerPlayer q=online(member);if(q==null||!near(q,s))throw new IllegalArgumentException("All crew must be online and at the ship before launch");}
  ShipEntity docked=physical(s);state().fleet.launch(state(),id(p),s.id,now());if(docked!=null){docked.ejectPassengers();docked.discard();}relocate(s);IncursionMod.announce("Ship "+s.id+" launched from Earth "+s.home);
 }
 private static void plot(ServerPlayer p,int target){var s=state().fleet.of(id(p));if(!near(p,s))throw new IllegalArgumentException("Return to your spacecraft");state().fleet.plot(state(),id(p),s.id,target,now());IncursionMod.tell(p,"Transit underway to Earth "+target);}
 private static void land(ServerPlayer p,boolean emergency){var s=state().fleet.of(id(p));if(!near(p,s))throw new IllegalArgumentException("Return to your spacecraft");int target=s.orbit;state().fleet.land(state(),id(p),s.id,emergency,now());removePhysical(s);for(String member:s.crew){ServerPlayer q=online(member);if(q!=null&&state().citizen(member).alive){q.stopRiding();IncursionMod.warp(q,IncursionMod.earthWorld(target));}}IncursionMod.announce("Ship "+s.id+" landed on Earth "+target);}
 private static int[] coords(FleetState.Ship s){if(s.stage==FleetState.Stage.DOCKED)return new int[]{s.x,s.y,s.z};int index=0;for(String id:state().fleet.ships.keySet()){if(id.equals(s.id))break;index++;}return new int[]{s.orbit*160+(index%8)*8,80,(index/8)*10};}
 private static ShipEntity findPhysical(FleetState.Ship s,ServerLevel world,int[] pos){if(world==null)return null;world.getChunk(new BlockPos(pos[0],pos[1],pos[2]));return world.getEntitiesOfClass(ShipEntity.class,new AABB(pos[0]-7,pos[1]-7,pos[2]-7,pos[0]+8,pos[1]+8,pos[2]+8),e->s.id.equals(e.shipId)).stream().findFirst().orElse(null);}
 private static ShipEntity physical(FleetState.Ship s){if(s.stage==FleetState.Stage.LOST||s.stage==FleetState.Stage.LANDED)return null;ServerLevel world=s.stage==FleetState.Stage.DOCKED?IncursionMod.earthWorld(s.home):IncursionMod.server.getLevel(IncursionMod.key("space"));if(world==null)throw new IllegalArgumentException("Ship dimension unavailable");int[] p=coords(s);ShipEntity found=findPhysical(s,world,p);if(found!=null)return found;ShipEntity e=IncursionMod.SHIP_TYPE.create(world);if(e==null)throw new IllegalArgumentException("Ship entity unavailable");e.shipId=s.id;e.setPos(p[0]+.5,p[1],p[2]+.5);e.setCustomName(Component.literal("Spacecraft "+s.id));world.addFreshEntity(e);return e;}
 private static void removePhysical(FleetState.Ship s){ServerLevel world=s.stage==FleetState.Stage.DOCKED?IncursionMod.earthWorld(s.home):IncursionMod.server.getLevel(IncursionMod.key("space"));ShipEntity e=findPhysical(s,world,coords(s));if(e!=null){e.ejectPassengers();e.discard();}}
 private static void relocate(FleetState.Ship s){ShipEntity e=physical(s);if(e==null)return;ServerLevel world=(ServerLevel)e.level();for(String member:s.crew){ServerPlayer p=online(member);if(p==null||!state().citizen(member).alive)continue;p.stopRiding();p.teleportTo(world,e.getX(),e.getY()+.8,e.getZ(),p.getYRot(),p.getXRot());p.startRiding(e,true);}}
 static void rejoin(ServerPlayer p){var c=IncursionMod.citizen(p);if(c==null||c.shipId==null)return;FleetState.Ship s=state().fleet.ships.get(c.shipId);if(s==null||s.stage==FleetState.Stage.LOST||s.stage==FleetState.Stage.LANDED){c.shipId=null;return;}ShipEntity e=physical(s);if(e!=null){p.stopRiding();p.teleportTo((ServerLevel)e.level(),e.getX(),e.getY()+.8,e.getZ(),p.getYRot(),p.getXRot());p.startRiding(e,true);}}
 static void tick(long now){
  if(state()==null)return;Map<String,Integer> prior=new HashMap<>();for(var s:state().fleet.ships.values())prior.put(s.id,s.orbit);
  for(var s:state().fleet.tick(state(),now)){
   if(s.stage==FleetState.Stage.IN_ORBIT){int old=prior.get(s.id);int actual=s.orbit;s.orbit=old;removePhysical(s);s.orbit=actual;relocate(s);IncursionMod.announce("Ship "+s.id+" reached orbit "+s.orbit);}
   else if(s.stage==FleetState.Stage.LOST){removePhysical(s);for(String member:s.crew){ServerPlayer p=online(member);if(p==null)continue;p.stopRiding();var citizen=state().citizen(member);if(citizen.alive)IncursionMod.warp(p,IncursionMod.earthWorld(citizen.earth));else p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);}IncursionMod.announce("Ship "+s.id+" was lost.");}
   IncursionMod.save();
  }
 }
 static void menu(ServerPlayer p){
  var c=IncursionMod.requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable> buttons=new HashMap<>();
  IncursionMod.put(inv,buttons,0,IncursionMod.SHIP_DRIVE,"Build spacecraft",()->build(p,false));
  IncursionMod.put(inv,buttons,1,IncursionMod.ARK_KIT,"Build ark",()->build(p,true));IncursionMod.put(inv,buttons,2,Items.PLAYER_HEAD,"Crew / boarding",()->crewMenu(p));IncursionMod.put(inv,buttons,3,Items.GREEN_BANNER,"Grant landing",()->permitMenu(p));
  try{var s=state().fleet.of(c.id);IncursionMod.put(inv,buttons,10,Items.PAPER,"Ship "+s.id+" | "+s.stage,()->IncursionMod.tell(p,"Crew "+s.crew.size()+"/"+s.capacity+" Fuel "+s.fuel+" Oxygen "+s.oxygen+" Hull "+s.hull+" Food "+s.supplies));IncursionMod.put(inv,buttons,11,IncursionMod.FUEL_CELL,"Load fuel",()->supply(p,"fuel",1));IncursionMod.put(inv,buttons,12,IncursionMod.OXYGEN_CANISTER,"Load oxygen",()->supply(p,"oxygen",1));IncursionMod.put(inv,buttons,13,Items.IRON_INGOT,"Repair hull",()->supply(p,"repair",1));IncursionMod.put(inv,buttons,14,Items.BREAD,"Load food",()->supply(p,"food",1));IncursionMod.put(inv,buttons,18,Items.FIREWORK_ROCKET,"Launch",()->launch(p));IncursionMod.put(inv,buttons,19,Items.ENDER_EYE,"Select orbit",()->orbitMenu(p));IncursionMod.put(inv,buttons,20,Items.GRASS_BLOCK,"Land",()->land(p,false));IncursionMod.put(inv,buttons,22,Items.RED_BANNER,"Emergency landing",()->land(p,true));IncursionMod.put(inv,buttons,23,IncursionMod.FUEL_CELL,"Load 2 fuel cells",()->supply(p,"fuel",2));IncursionMod.put(inv,buttons,21,Items.REDSTONE_TORCH,"Distress",()->{state().fleet.distress(state(),c.id,s.id);IncursionMod.announce("Distress signal from ship "+s.id);});}catch(IllegalArgumentException ignored){}
  IncursionMod.put(inv,buttons,26,Items.ARROW,"Back to actions",()->IncursionMod.menu(p,"Incursion Mod",false));IncursionMod.open(p,"Incursion Fleet",inv,buttons);
 }
 static void crewMenu(ServerPlayer p){SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable> a=new HashMap<>();int i=0;
  try{var s=state().fleet.of(id(p));for(ServerPlayer q:IncursionMod.server.getPlayerList().getPlayers())if(q!=p&&near(q,s)&&near(p,s)&&!s.crew.contains(id(q))&&i<24)IncursionMod.put(inv,a,i++,Items.PLAYER_HEAD,"Invite "+q.getName().getString(),()->invite(p,q.getGameProfile().getName()));}catch(IllegalArgumentException ignored){}
  for(var s:state().fleet.ships.values())if(s.invitations.contains(id(p))&&near(p,s)&&i<25)IncursionMod.put(inv,a,i++,Items.MINECART,"Board ship "+s.id,()->board(p,s.id));
  IncursionMod.put(inv,a,26,Items.ARROW,"Back to fleet",()->menu(p));IncursionMod.open(p,"Crew and boarding",inv,a);}
 static void permitMenu(ServerPlayer p){var c=IncursionMod.requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable>a=new HashMap<>();int i=0;for(var s:state().fleet.ships.values())if(s.stage==FleetState.Stage.IN_ORBIT&&s.orbit==c.earth&&i<25)IncursionMod.put(inv,a,i++,Items.PAPER,"Permit ship "+s.id,()->{state().fleet.permit(state(),id(p),s.id);IncursionMod.tell(p,"Landing request approved.");});IncursionMod.put(inv,a,26,Items.ARROW,"Back to fleet",()->menu(p));IncursionMod.open(p,"Landing permission",inv,a);}
 private static void orbitMenu(ServerPlayer p){SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable> buttons=new HashMap<>();for(var e:state().earths)if(state().usableEarth(e.number))IncursionMod.put(inv,buttons,e.number-1,Items.ENDER_EYE,"Earth-"+e.generatedName,()->plot(p,e.number));IncursionMod.open(p,"Select orbit",inv,buttons);}
}
