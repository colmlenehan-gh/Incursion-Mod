package dev.incursion;
import java.util.*;
import java.util.function.Predicate;

/** Server-thread-owned, serializable season model. No client objects or Minecraft dependencies. */
public final class Season {
 public enum Phase { LOBBY, GRIND_ERA, FIRST_CONTACT, INCURSION_FIRST_HALF, MIDPOINT_EVENT, INCURSION_SECOND_HALF, RESOLUTION, POST_INCURSION }
 public enum Role { CITIZEN, TYRANT, TITAN, THOR }
 public enum Ending { NONE, HARMONY, VICTORS_PEACE, EXODUS, COUNCIL_MERGER, TYRANT_PROVINCE, THRONEWORLD, SHATTERED_WORLDS }
 public enum EarthStatus { INTACT, DAMAGED, DESTROYED, ANCHORED, EXILED }
 public static final String[] THEMES={"Green Frontier","Red Wasteland","Tidal World","Ancient Grove","Frozen Bastion","Highland Forge"};
 public static final class Config {
  public int earths=3, totalCap=60, earthCap=20, countdownSeconds=604800, prayerSeconds=300, escapeSeats=4, maxDamageBlocksPerTick=32;
  public boolean lateJoin=true,pvp=true,noComms=false,oneDamaged=false,doubleIncursion=false;
  public int worthiness=30, highHonour=50, lowHonour=-20, unworthy=-50;
  public double thorHealth=5,thorDamage=5,titanDamage=3,titanDamageReduction=2.0/3.0;
  public void validate(){if(earths<3||earths>15||totalCap<3||totalCap>300||earthCap<1||earthCap>100||totalCap>earths*earthCap||countdownSeconds<10||countdownSeconds>31536000||prayerSeconds<10||prayerSeconds>3600||escapeSeats<1||escapeSeats>100||maxDamageBlocksPerTick<1||maxDamageBlocksPerTick>128||!(thorHealth>=1&&thorHealth<=10)||!(thorDamage>=1&&thorDamage<=10)||!(titanDamage>=1&&titanDamage<=10)||!(titanDamageReduction>=0&&titanDamageReduction<.95)||unworthy>=lowHonour||lowHonour>=worthiness||worthiness>highHonour)throw new IllegalArgumentException("Invalid season config");}
 }
 public static final class Citizen {
  public String id,name; public int earth, location, honour; public Role role=Role.CITIZEN; public boolean alive=true,prayed,allfather,refugee,inSpace,cuffed; public int oxygen=180; public int lastX;
  public Citizen(){}
  Citizen(String id,String name,int earth){this.id=id;this.name=name;this.earth=earth;this.location=earth;}
 }
 public static final class Earth {
  public int number, generatedName, seatsUsed, treasury; public String theme; public EarthStatus status=EarthStatus.INTACT; public boolean coreArmed,coreResolved,anchor,concord;
  public long coreDeadline; public int scarCursor=-1; public int coreY=Integer.MIN_VALUE;
  public Earth(){}
  Earth(int i,int name){number=i;generatedName=name;theme=THEMES[(i-1)%THEMES.length];}
 }
 public static final class Vote {
  public String id,kind; public int earth,target; public long until; public Map<String,Boolean> ballots=new HashMap<>(); public boolean closed,passed;
  public Vote(){}
 }
 public int schema=1,incursionNumber,earthCount; public long createdAt,deadline,duration,pausedRemaining,midpointAt;
 public boolean paused,midpointDone,hardcore,titanRevealed,snapUsed,ritual,forceResolution,stormaxeCrafted; public long prayerUntil;
 public Phase phase=Phase.LOBBY; public Ending ending=Ending.NONE; public String tyrant,titan,thor;
 public Config config=new Config();
 public Map<String,Citizen> citizens=new LinkedHashMap<>();
 public List<Earth> earths=new ArrayList<>();
 public List<Vote> votes=new ArrayList<>(); public Map<String,Long> aidCooldown=new HashMap<>(); public List<String> archive=new ArrayList<>();
 public Set<String> treaties=new HashSet<>();
 public void note(String event){if(archive.size()>=512)archive.removeFirst();archive.add(event);}
 public Citizen citizen(String id){Citizen c=citizens.get(id);if(c==null)throw new IllegalArgumentException("Not a season citizen");return c;}
 public Earth earth(int n){if(n<1||n>earthCount)throw new IllegalArgumentException("Inactive Earth");return earths.get(n-1);}
 public boolean active(){return phase==Phase.INCURSION_FIRST_HALF||phase==Phase.MIDPOINT_EVENT||phase==Phase.INCURSION_SECOND_HALF;}
 public void begin(Map<String,String> players,Config requested,Random rng,long now){
  if(phase!=Phase.LOBBY)throw new IllegalArgumentException("Season already started");requested.validate();
  if(players.size()<3||players.size()>requested.totalCap||players.size()>requested.earths*requested.earthCap)throw new IllegalArgumentException("Need 3 players within configured caps");
  config=requested;earthCount=config.earths;createdAt=now;earths.clear();citizens.clear();
  Set<Integer> names=new HashSet<>();for(int i=1;i<=earthCount;i++){int n;do{n=1000+rng.nextInt(9000);}while(!names.add(n));earths.add(new Earth(i,n));}
  ArrayList<String> order=new ArrayList<>(players.keySet());Collections.shuffle(order,rng);
  for(int i=0;i<order.size();i++){String id=order.get(i);citizens.put(id,new Citizen(id,players.get(id),i%earthCount+1));}
  Collections.shuffle(order,rng);tyrant=order.get(0);titan=order.get(1);thor=order.get(2);
  citizen(tyrant).role=Role.TYRANT;citizen(titan).role=Role.TITAN;citizen(thor).role=Role.THOR;citizen(thor).honour=config.worthiness;
  if(config.oneDamaged)earths.get(rng.nextInt(earthCount)).status=EarthStatus.DAMAGED;
  phase=Phase.GRIND_ERA;note("Season started; Thor: "+citizen(thor).name);
 }
 public Citizen join(String id,String name){
  if(citizens.containsKey(id))return citizen(id);
  if(!config.lateJoin||phase==Phase.LOBBY||citizens.size()>=config.totalCap)throw new IllegalArgumentException("Late joining unavailable");
  int best=-1,count=Integer.MAX_VALUE;for(Earth e:earths){int n=0;for(Citizen c:citizens.values())if(c.earth==e.number)n++;if(e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED&&n<count&&n<config.earthCap){best=e.number;count=n;}}
  if(best<0)throw new IllegalArgumentException("No available Earth");
  Citizen c=new Citizen(id,name,best);c.refugee=hardcore;citizens.put(id,c);note(name+" joined Earth "+best);return c;
 }
 public void contact(){if(phase!=Phase.GRIND_ERA)throw new IllegalArgumentException("Contact not available");phase=Phase.FIRST_CONTACT;note("First contact");}
 public void startIncursion(long now,long seconds){
  if(phase!=Phase.GRIND_ERA&&phase!=Phase.FIRST_CONTACT&&phase!=Phase.POST_INCURSION)throw new IllegalArgumentException("Cannot start incursion now");
  if(seconds<10||seconds>31536000)throw new IllegalArgumentException("Duration out of bounds");
  incursionNumber++;duration=seconds*1000;deadline=now+duration;paused=false;midpointDone=false;snapUsed=false;titanRevealed=false;ritual=false;ending=Ending.NONE;midpointAt=0;prayerUntil=0;
  for(Citizen c:citizens.values()){c.prayed=false;c.allfather=false;}
  for(Earth e:earths){e.coreArmed=false;e.coreResolved=false;e.concord=false;e.anchor=false;e.seatsUsed=0;}
  phase=Phase.INCURSION_FIRST_HALF;note("Incursion "+incursionNumber+" started");
 }
 public long remaining(long now){return active()?Math.max(0,paused?pausedRemaining:deadline-now):0;}
 public double fraction(long now){return duration>0?Math.max(0,Math.min(1,1-remaining(now)/(double)duration)):0;}
 public void pause(long now){if(!active()||paused)throw new IllegalArgumentException("Not running");pausedRemaining=remaining(now);paused=true;note("Incursion paused");}
 public void resume(long now){if(!active()||!paused)throw new IllegalArgumentException("Not paused");deadline=now+pausedRemaining;paused=false;note("Incursion resumed");}
 public void extend(long now,long seconds){if(!active()||seconds==0||Math.abs(seconds)>31536000)throw new IllegalArgumentException("Invalid extension");long n=Math.max(1000,Math.min(31536000000L,remaining(now)+seconds*1000));if(paused)pausedRemaining=n;else deadline=now+n;duration=Math.max(duration,n);note("Countdown adjusted");}
 public boolean advanceMidpoint(long now){if(!active()||midpointDone)return false;midpointDone=true;hardcore=true;midpointAt=now;prayerUntil=now+config.prayerSeconds*1000L;phase=Phase.INCURSION_SECOND_HALF;note("MIDPOINT: Tyrant revealed");return true;}
 public boolean dueMidpoint(long now){return active()&&!midpointDone&&!paused&&remaining(now)<=duration/2;}
 public boolean dueImpact(long now){return active()&&!paused&&remaining(now)==0;}
 public void forceMidpoint(long now){if(!active()||midpointDone)throw new IllegalArgumentException("Midpoint unavailable");if(paused)pausedRemaining=Math.min(pausedRemaining,duration/2);else deadline=Math.min(deadline,now+duration/2);}
 public boolean kill(String id){Citizen c=citizen(id);if(!hardcore||!c.alive)return false;c.alive=false;note("Lost: "+c.name);return true;}
 public List<String> snap(String actor,int target,Random rng){
  Citizen t=citizen(actor);earth(target);if(!active()||!midpointDone||snapUsed||t.role!=Role.TITAN||!t.alive)throw new IllegalArgumentException("Snap unavailable");
  int population=0;List<String> candidates=new ArrayList<>();for(Citizen c:citizens.values())if(c.alive&&c.earth==target){population++;if(!c.id.equals(actor)&&c.role!=Role.THOR)candidates.add(c.id);}
  if(population<2||candidates.isEmpty())throw new IllegalArgumentException("No eligible target population");Collections.shuffle(candidates,rng);
  List<String> dusted=new ArrayList<>(candidates.subList(0,Math.min(candidates.size(),population/2)));for(String id:dusted)kill(id);
  snapUsed=true;titanRevealed=true;note("Snap: Earth "+target+"; "+dusted.size()+" lost.");return dusted;
 }
 public String pray(String id,long now){Citizen c=citizen(id);if(c.role!=Role.THOR||!c.alive||!midpointDone||!active()||now>prayerUntil||c.prayed)throw new IllegalArgumentException("Prayer is not available");c.prayed=true;if(c.honour>=config.highHonour){c.allfather=true;return "GRANTED";}if(c.honour<=config.unworthy)return "UNWORTHY";if(c.honour<=config.lowHonour)return "SHAMED";return "DENIED";}
 public boolean worthy(Citizen c){return c.alive&&c.honour>=config.worthiness;}
 public void honour(String id,int delta,String reason){Citizen c=citizen(id);c.honour=Math.max(-1000,Math.min(1000,c.honour+delta));note("Honour event "+c.name+": "+reason);}
 public void armCore(String id,int target,long now){Citizen c=citizen(id);Earth e=earth(target);if(!active()||!midpointDone||!c.alive||c.inSpace||c.location!=target||e.status==EarthStatus.DESTROYED||e.coreArmed||c.earth==target)throw new IllegalArgumentException("Core plan unavailable");e.coreArmed=true;e.coreDeadline=now+30000;note("Core armed on Earth "+target);}
 public boolean disarmCore(String id,int target){Citizen c=citizen(id);Earth e=earth(target);if(!c.alive||c.location!=target||c.inSpace||c.earth!=target||!e.coreArmed||e.coreResolved)return false;e.coreArmed=false;note("Core disarmed on Earth "+target);return true;}
 public void escape(String id){Citizen c=citizen(id);Earth e=earth(c.location);if(!active()||!c.alive||c.inSpace||e.seatsUsed>=config.escapeSeats)throw new IllegalArgumentException("No available escape seat");e.seatsUsed++;c.inSpace=true;c.location=0;c.oxygen=180;note(c.name+" evacuated");}
 public void land(String id,int n){Citizen c=citizen(id);Earth e=earth(n);if(!c.alive||!c.inSpace||e.status==EarthStatus.DESTROYED||e.status==EarthStatus.EXILED)throw new IllegalArgumentException("Cannot land here");c.inSpace=false;c.location=n;c.refugee=c.earth!=n;note(c.name+" landed on Earth "+n);}
 public List<String> destroyEarth(int n){Earth e=earth(n);if(e.status==EarthStatus.DESTROYED)return List.of();e.status=EarthStatus.DESTROYED;e.scarCursor=0;e.coreResolved=true;e.coreArmed=false;List<String> lost=new ArrayList<>();for(Citizen c:citizens.values())if(c.alive&&!c.inSpace&&c.location==n){if(!hardcore)hardcore=true;if(kill(c.id))lost.add(c.id);}note("Earth "+n+" destroyed");return lost;}
 public boolean allConcord(){int n=0;for(Earth e:earths)if(e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED){n++;if(!e.concord)return false;}return n>=2;}
 public boolean allAnchors(){int n=0;for(Earth e:earths)if(e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED){n++;if(!e.anchor)return false;}return n>=2;}
 public Ending resolve(){if(!active())throw new IllegalArgumentException("Not in incursion");phase=Phase.RESOLUTION;
  long intact=earths.stream().filter(e->e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED).count();if(allConcord()||allAnchors()){ending=Ending.HARMONY;for(Earth e:earths)if(e.status==EarthStatus.INTACT)e.status=EarthStatus.ANCHORED;}else if(intact==1)ending=Ending.VICTORS_PEACE;else if(intact==0&&citizens.values().stream().anyMatch(c->c.alive&&c.inSpace))ending=Ending.EXODUS;else if(citizens.containsKey(tyrant)&&citizen(tyrant).alive&&!citizen(tyrant).cuffed&&ritual)ending=Ending.THRONEWORLD;else ending=Ending.SHATTERED_WORLDS;
  if(ending==Ending.SHATTERED_WORLDS)for(Earth e:earths)if(e.status==EarthStatus.INTACT){e.status=EarthStatus.DAMAGED;e.scarCursor=0;}
  phase=Phase.POST_INCURSION;paused=false;note("Ending: "+ending);return ending;
 }
 public Vote propose(String actor,String kind,int target,long now){Citizen c=citizen(actor);if(!c.alive||c.inSpace||phase==Phase.LOBBY||config.noComms)throw new IllegalArgumentException("Voting unavailable");if(!Set.of("concord","anchor","war","ceasefire").contains(kind))throw new IllegalArgumentException("Unknown vote type");if(kind.equals("war")||kind.equals("ceasefire")){earth(target);if(target==c.earth)throw new IllegalArgumentException("Choose another Earth");}if(votes.stream().anyMatch(v->!v.closed&&v.earth==c.earth))throw new IllegalArgumentException("Existing vote");Vote v=new Vote();v.id=UUID.randomUUID().toString().substring(0,8);v.kind=kind;v.earth=c.earth;v.target=target;v.until=now+60000;v.ballots.put(actor,true);votes.add(v);if(votes.size()>256)votes.removeIf(x->x.closed);return v;}
 public void ballot(String actor,String vote,boolean yes,long now){Citizen c=citizen(actor);Vote v=votes.stream().filter(x->x.id.equals(vote)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown vote"));if(!c.alive||c.earth!=v.earth||v.closed||now>=v.until)throw new IllegalArgumentException("Vote unavailable");v.ballots.put(actor,yes);}
 public void closeVotes(long now){for(Vote v:votes)if(!v.closed&&now>=v.until){v.closed=true;long eligible=citizens.values().stream().filter(c->c.alive&&c.earth==v.earth).count();long yes=v.ballots.entrySet().stream().filter(e->Boolean.TRUE.equals(e.getValue())&&citizens.containsKey(e.getKey())&&citizen(e.getKey()).alive&&citizen(e.getKey()).earth==v.earth).count();v.passed=eligible>0&&yes>eligible/2;note("Vote "+v.id+" "+(v.passed?"passed":"failed"));if(v.passed){if(v.kind.equals("war"))treaties.add("war:"+Math.min(v.earth,v.target)+":"+Math.max(v.earth,v.target));if(v.kind.equals("ceasefire"))treaties.remove("war:"+Math.min(v.earth,v.target)+":"+Math.max(v.earth,v.target));}}}
 public boolean approved(int earth,String type){for(int i=votes.size()-1;i>=0;i--){Vote v=votes.get(i);if(v.earth==earth&&v.kind.equals(type)&&v.closed)return v.passed;}return false;}
}
