package dev.incursion;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import static dev.incursion.IncursionMod.*;

/** All clicks invoke the same validated server actions as the command interface. */
final class ActionMenus {
 static void back(ServerPlayer p,SimpleContainer inv,Map<Integer,Runnable> actions){put(inv,actions,26,Items.ARROW,"Back to actions",()->menu(p,"Incursion Mod",false));}
 static void votes(ServerPlayer p){Season.Citizen c=requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable> a=new HashMap<>();
  Optional<Season.Vote> active=season.votes.stream().filter(v->!v.closed&&v.earth==c.earth).findFirst();
  if(active.isPresent()){Season.Vote v=active.get();put(inv,a,4,Items.PAPER,v.kind+" • target "+v.target+" • "+Math.max(0,(v.until-now())/1000)+"s",()->votes(p));
   put(inv,a,11,Items.LIME_WOOL,"Vote YES",()->{season.ballot(c.id,v.id,true,now());tell(p,"Vote recorded.");});
   put(inv,a,15,Items.RED_WOOL,"Vote NO",()->{season.ballot(c.id,v.id,false,now());tell(p,"Vote recorded.");});
  }else{
   String[] kinds={"war","missile","core","concord","anchor","ark","merger","banishment","bargain","shield","disarmament","nonaggression","trade","defence","ceasefire","execute","jail"};
   for(int i=0;i<kinds.length;i++){String k=kinds[i];put(inv,a,i,Items.PAPER,"Propose "+k,()->{if(Set.of("war","missile","core","merger","nonaggression","trade","defence","ceasefire").contains(k))targets(p,k);else propose(p,k,0);});}
  }
  back(p,inv,a);open(p,"Earth votes",inv,a);
 }
 static void propose(ServerPlayer p,String k,int n){Season.Vote v=season.propose(id(p),k,n,now());earthMessage(v.earth,"Vote: "+k+" • open Incursion actions (I), Votes and diplomacy.");votes(p);}
 static void targets(ServerPlayer p,String k){Season.Citizen c=requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable> a=new HashMap<>();for(Season.Earth e:season.earths)if(e.number!=c.earth&&season.usableEarth(e.number))put(inv,a,e.number-1,Items.ENDER_EYE,"Earth-"+e.generatedName,()->propose(p,k,e.number));back(p,inv,a);open(p,"Select vote target",inv,a);}
 static void travel(ServerPlayer p){Season.Citizen c=requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable> a=new HashMap<>();for(Season.Earth e:season.earths)if(season.usableEarth(e.number))put(inv,a,e.number-1,Items.ENDER_PEARL,"Earth-"+e.generatedName,()->{if(c.inSpace)IncursionMod.land(p,e.number);else IncursionMod.travel(p,e.number);});
  put(inv,a,18,Items.FIREWORK_ROCKET,"Fleet / spacecraft",()->FleetRuntime.menu(p));put(inv,a,19,Items.BELL,"Summit Station",()->{if(season.phase==Season.Phase.GRIND_ERA||season.phase==Season.Phase.LOBBY||season.config.noComms||c.inSpace||c.cuffed)throw new IllegalArgumentException("Summit locked");warp(p,server.getLevel(key("summit")));});back(p,inv,a);open(p,"Travel destinations",inv,a);}
 static void powers(ServerPlayer p){Season.Citizen c=requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable>a=new HashMap<>();
  put(inv,a,4,Items.BOOK,"Your role",()->privateRole(p));if(c.role==Season.Role.THOR){put(inv,a,9,Items.TRIDENT,"Thunder • right click a relic",()->{ItemStack st=p.getMainHandItem();if(!st.is(MJOLNIR)&&!st.is(STORMAXE))throw new IllegalArgumentException("Hold a relic");thunder(p,st);});
  put(inv,a,10,Items.LIGHTNING_ROD,"Summon storm",()->storm(p,true));put(inv,a,11,Items.SUNFLOWER,"Clear storm",()->storm(p,false));put(inv,a,12,Items.SHIELD,"Protect allies",()->protect(p));put(inv,a,13,Items.WHEAT,"Bless crops",()->bless(p));put(inv,a,14,Items.NETHER_STAR,"Pray to Allfather",()->pray(p));put(inv,a,15,MJOLNIR,"Recall Mjolnir",()->recall(p));}
  if(c.role==Season.Role.TITAN&&season.midpointDone&&!season.snapUsed)put(inv,a,10,GAUNTLET,"Choose snap target",()->snapMenu(p));
  if(c.role==Season.Role.TYRANT&&season.midpointDone){put(inv,a,10,Items.SHIELD,"Ashen ward",()->ward(p));put(inv,a,11,CONCORD,"Seize Concord",()->seize(p,"concord"));put(inv,a,12,ANCHOR,"Seize anchor",()->seize(p,"anchor"));put(inv,a,13,Items.NETHER_STAR,"Throneworld ritual",()->{if(c.cuffed||!season.active()||countItem(p,Items.NETHER_STAR)<1)throw new IllegalArgumentException("Ritual requires Nether Star and active incursion");consume(p,Items.NETHER_STAR,1);season.ritual=true;announce("The Ashen Tyrant begins the ritual.");});}
  back(p,inv,a);open(p,"Role abilities (private)",inv,a);
 }
 static void aid(ServerPlayer p){requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable>a=new HashMap<>();int i=0;for(ServerPlayer q:server.getPlayerList().getPlayers())if(q!=p&&citizen(q)!=null&&q.serverLevel()==p.serverLevel()&&q.distanceTo(p)<=6&&i<26)put(inv,a,i++,Items.BREAD,"Feed "+q.getName().getString(),()->IncursionMod.aid(p,q.getGameProfile().getName()));back(p,inv,a);open(p,"Aid nearby citizens",inv,a);}
 static void blueprints(ServerPlayer p){requireCitizen(p);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable>a=new HashMap<>();int i=0;for(String n:List.of("ship","concord","anchor","missile","ark","merger","banishment","bargain","shield"))put(inv,a,i++,Structures.get(n).center().asItem(),n+" blueprint",()->blueprint(p,n));back(p,inv,a);open(p,"Build instructions",inv,a);}
 static void blueprint(ServerPlayer p,String n){var b=Structures.get(n);SimpleContainer inv=new SimpleContainer(27);Map<Integer,Runnable>a=new HashMap<>();inv.setItem(13,new ItemStack(b.center()));for(var c:b.cells())inv.setItem(13+c.x()+9*c.z(),new ItemStack(c.block()));back(p,inv,a);open(p,"3 x 3 pattern: "+n,inv,a);}
}
