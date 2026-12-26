package dev.incursion;

import java.util.*;

/** Persistent, authoritative state for crewed in-game spacecraft. No client input is trusted. */
public final class FleetState {
 public enum Stage { DOCKED, IN_ORBIT, TRANSIT, LANDED, LOST }
 public static final class Ship {
  public String id,captain;
  public int home,orbit,target,capacity,fuel,oxygen,hull,supplies,x,y,z;
  public long arrival, lastTick, supplyClock;
  public boolean ark,distress;
  public Stage stage=Stage.DOCKED;
  public Set<String> crew=new LinkedHashSet<>(), invitations=new HashSet<>();
  public Map<Integer,Boolean> landingPermits=new HashMap<>();
  public Ship(){}
 }
 public final Map<String,Ship> ships=new LinkedHashMap<>();
 public Ship get(String id){Ship s=ships.get(id);if(s==null)throw new IllegalArgumentException("Unknown ship");return s;}
 public Ship of(String citizen){return ships.values().stream().filter(s->s.crew.contains(citizen)&&s.stage!=Stage.LOST&&s.stage!=Stage.LANDED).findFirst().orElseThrow(()->new IllegalArgumentException("Not a member of an active ship"));}
 private static void available(Season.Citizen c){if(!c.alive||c.cuffed)throw new IllegalArgumentException("Living free citizens only");}
 private Ship captain(Season s,String actor,String id){Season.Citizen c=s.citizen(actor);available(c);Ship ship=get(id);if(!actor.equals(ship.captain)||!ship.crew.contains(actor)||ship.stage==Stage.LOST||ship.stage==Stage.LANDED)throw new IllegalArgumentException("Only the ship captain can do this");return ship;}
 public Ship build(Season s,String actor,boolean ark,int x,int y,int z,long now){
  Season.Citizen c=s.citizen(actor);available(c);
  if(s.phase==Season.Phase.LOBBY||c.location<1||c.inSpace||c.location!=c.earth||!s.usableEarth(c.earth)||s.paused)throw new IllegalArgumentException("Build on your home Earth after season start");
  if(ark&&!s.earth(c.earth).arkReady)throw new IllegalArgumentException("Complete the Earth Ark project first");
  if(ships.values().stream().filter(existing->existing.stage!=Stage.LOST&&existing.stage!=Stage.LANDED).count()>=s.config.maxShips||ships.values().stream().anyMatch(ship->ship.crew.contains(actor)&&ship.stage!=Stage.LOST&&ship.stage!=Stage.LANDED))throw new IllegalArgumentException("Active fleet capacity or existing ship");
  Ship ship=new Ship();ship.id=UUID.randomUUID().toString().substring(0,8);ship.captain=actor;ship.home=ship.orbit=c.earth;ship.capacity=ark?s.config.arkSeats:s.config.shipSeats;ship.ark=ark;ship.x=x;ship.y=y;ship.z=z;ship.hull=100;ship.lastTick=now;ship.crew.add(actor);ships.put(ship.id,ship);s.note("Ship "+ship.id+" commissioned on Earth "+ship.home);return ship;
 }
 public void invite(Season s,String actor,String id,String target){Ship ship=captain(s,actor,id);Season.Citizen c=s.citizen(target);available(c);if(ship.stage!=Stage.DOCKED||c.location!=ship.home||c.inSpace||ship.crew.size()>=ship.capacity)throw new IllegalArgumentException("Invite a nearby citizen before launch");ship.invitations.add(target);}
 public void board(Season s,String actor,String id){Season.Citizen c=s.citizen(actor);available(c);Ship ship=get(id);if(ship.stage!=Stage.DOCKED||!ship.invitations.contains(actor)||c.location!=ship.home||c.inSpace||ship.crew.size()>=ship.capacity||ships.values().stream().anyMatch(x->x.crew.contains(actor)&&x.stage!=Stage.LOST&&x.stage!=Stage.LANDED))throw new IllegalArgumentException("Boarding not available");ship.invitations.remove(actor);ship.crew.add(actor);}
 public void leave(Season s,String actor,String id){Ship ship=get(id);if(ship.stage!=Stage.DOCKED||!ship.crew.contains(actor)||actor.equals(ship.captain))throw new IllegalArgumentException("Only docked crew can leave");ship.crew.remove(actor);}
 public void supply(Season s,String actor,String id,String kind,int amount){Season.Citizen c=s.citizen(actor);available(c);Ship ship=get(id);if(!ship.crew.contains(actor)||ship.stage==Stage.LOST||ship.stage==Stage.LANDED||amount<1||amount>64)throw new IllegalArgumentException("Supply unavailable");switch(kind){case "fuel"->{if(ship.fuel+amount*4>1000)throw new IllegalArgumentException("Fuel tank full");ship.fuel+=amount*4;}case "oxygen"->{if(ship.oxygen+amount*60>36000)throw new IllegalArgumentException("Oxygen tank full");ship.oxygen+=amount*60;}case "food"->{if(ship.supplies+amount>1000)throw new IllegalArgumentException("Supply storage full");ship.supplies+=amount;}case "repair"->{if(ship.hull>=100)throw new IllegalArgumentException("Hull already repaired");ship.hull=Math.min(100,ship.hull+amount*10);}default->throw new IllegalArgumentException("Choose fuel, oxygen, food or repair");}}
 public void launch(Season s,String actor,String id,long now){Ship ship=captain(s,actor,id);if(ship.stage!=Stage.DOCKED||s.paused||!s.usableEarth(ship.home)||ship.fuel<4||ship.oxygen<ship.crew.size()*10)throw new IllegalArgumentException("Ship needs fuel, oxygen and an intact launch site");if(s.phase==Season.Phase.GRIND_ERA||s.phase==Season.Phase.LOBBY)throw new IllegalArgumentException("Space travel unlocks at first contact");Season.Earth e=s.earth(ship.home);int max=s.config.escapeSeats+(e.arkReady?s.config.arkSeats:0);if(s.active()&&e.seatsUsed+ship.crew.size()>max)throw new IllegalArgumentException("Earth escape capacity exhausted");for(String member:ship.crew){Season.Citizen c=s.citizen(member);available(c);if(c.location!=ship.home||c.inSpace)throw new IllegalArgumentException("All crew must be on the launch Earth");}if(s.active())e.seatsUsed+=ship.crew.size();ship.fuel-=4;ship.stage=Stage.IN_ORBIT;ship.lastTick=now;for(String member:ship.crew){Season.Citizen c=s.citizen(member);c.location=0;c.inSpace=true;c.shipId=id;c.oxygen=180;}s.note("Ship "+id+" launched from Earth "+ship.home);}
 public void plot(Season s,String actor,String id,int target,long now){Ship ship=captain(s,actor,id);if(ship.stage!=Stage.IN_ORBIT||s.paused||!s.usableEarth(target)||target==ship.orbit||ship.fuel<4)throw new IllegalArgumentException("No valid destination or fuel");ship.fuel-=4;ship.target=target;ship.stage=Stage.TRANSIT;ship.arrival=now+s.config.shipTravelSeconds*1000L;ship.lastTick=now;s.note("Ship "+id+" departed orbit "+ship.orbit);}
 public void permit(Season s,String actor,String id){Season.Citizen c=s.citizen(actor);available(c);Ship ship=get(id);if(c.location!=c.earth||!actor.equals(s.earth(c.earth).leader))throw new IllegalArgumentException("Only a local Earth leader may grant landing");ship.landingPermits.put(c.earth,true);}
 public void land(Season s,String actor,String id,boolean force,long now){Ship ship=captain(s,actor,id);int n=ship.orbit;if(ship.stage!=Stage.IN_ORBIT||!s.usableEarth(n)||s.paused)throw new IllegalArgumentException("Ship must be in a viable orbit");boolean permit=n==ship.home||s.treaty("trade",ship.home,n)||s.treaty("defence",ship.home,n)||Boolean.TRUE.equals(ship.landingPermits.get(n));if(!permit&&!force)throw new IllegalArgumentException("Landing requires permission");if(!permit){if(ship.fuel<2||ship.hull<20)throw new IllegalArgumentException("Emergency landing needs fuel and hull");ship.fuel-=2;ship.hull-=15;s.note("Unapproved landing: Earth "+n);}for(String member:ship.crew){Season.Citizen c=s.citizen(member);if(c.alive){c.inSpace=false;c.location=n;c.shipId=null;c.refugee=c.earth!=n;}}ship.stage=Stage.LANDED;s.note("Ship "+id+" landed Earth "+n);}
 public List<Ship> tick(Season s,long now){
  List<Ship> changed=new ArrayList<>();if(s.paused)return changed;
  for(Ship ship:ships.values()){
   if(ship.stage!=Stage.IN_ORBIT&&ship.stage!=Stage.TRANSIT)continue;
   long elapsed=Math.min(3600,Math.max(0,(now-ship.lastTick)/1000));if(elapsed==0)continue;ship.lastTick+=elapsed*1000;
   int living=(int)ship.crew.stream().filter(id->s.citizen(id).alive).count();if(living==0){ship.stage=Stage.LOST;changed.add(ship);continue;}
   ship.oxygen=(int)Math.max(0,ship.oxygen-elapsed*living);ship.supplyClock+=elapsed;while(ship.supplyClock>=60){ship.supplyClock-=60;ship.supplies=Math.max(0,ship.supplies-living);if(ship.supplies==0)ship.hull=Math.max(0,ship.hull-1);}
   if(ship.oxygen==0)ship.hull=(int)Math.max(0,ship.hull-elapsed*5);
   if(ship.stage==Stage.TRANSIT&&now>=ship.arrival){ship.orbit=ship.target;ship.stage=Stage.IN_ORBIT;changed.add(ship);}
   if(ship.hull==0){ship.stage=Stage.LOST;for(String id:ship.crew){Season.Citizen c=s.citizen(id);c.shipId=null;if(s.hardcore)s.kill(id);else{c.inSpace=false;c.location=c.earth;}}changed.add(ship);s.note("Ship "+ship.id+" lost");}
  }return changed;
 }
 public void shiftPause(long millis){for(Ship ship:ships.values()){ship.lastTick+=millis;if(ship.stage==Stage.TRANSIT)ship.arrival+=millis;}}
 public void distress(Season s,String actor,String id){Ship ship=of(actor);if(!ship.id.equals(id)||ship.stage==Stage.DOCKED)throw new IllegalArgumentException("Distress available in space");ship.distress=true;s.note("Distress signal: "+id);}
}
