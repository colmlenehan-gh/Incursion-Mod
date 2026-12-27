package dev.incursion;
import java.util.*;
import java.util.function.Predicate;

/** Server-thread-owned, serializable season model. No client objects or Minecraft dependencies. */
public final class Season {
 public enum Phase { LOBBY, GRIND_ERA, FIRST_CONTACT, INCURSION_FIRST_HALF, MIDPOINT_EVENT, INCURSION_SECOND_HALF, RESOLUTION, POST_INCURSION }
 public enum Role { CITIZEN, TYRANT, TITAN, THOR }
 public enum Ending { NONE, HARMONY, VICTORS_PEACE, EXODUS, COUNCIL_MERGER, TYRANT_PROVINCE, THRONEWORLD, SHATTERED_WORLDS }
 public enum EarthStatus { INTACT, DAMAGED, DESTROYED, ANCHORED, EXILED }
 public enum Project { MISSILE, ARK, MERGER, BANISHMENT, BARGAIN }
 public static final class Operation {
  public String id, actor; public Project project; public int source,target,blockX,blockY,blockZ; public long until; public boolean positionKnown;
  public boolean completed,failed;
  public Operation(){}
 }
 public static final String[] THEMES={"Green Frontier","Red Wasteland","Woodland Frontier","Ancient Grove","Frozen Bastion","Highland Forge"};
 public static final class Config {
  public int earths=3, totalCap=60, earthCap=20, countdownSeconds=604800, prayerSeconds=300, escapeSeats=4, maxDamageBlocksPerTick=32;
  public boolean lateJoin=true,pvp=true,noComms=false,oneDamaged=false,doubleIncursion=false,techProgression=true,actionMode=false;
  public int voteSeconds=60;
  public static Config actionDefaults(){Config c=new Config();c.actionMode=true;c.countdownSeconds=1800;c.firstContactSeconds=90;c.voteSeconds=20;c.projectSeconds=20;c.shipTravelSeconds=8;c.prayerSeconds=180;c.techProgression=false;c.escapeSeats=8;c.totalCap=15;c.earthCap=5;return c;}
  public int concordWindowSeconds=10,scarRadius=32,rebellionCost=20,anchorMaintenanceSeconds=86400; public int shipSeats=4,maxShips=120,shipTravelSeconds=20; public int projectSeconds=60, arkSeats=12, shieldSeconds=90, firstContactSeconds=86400, secondIncursionDelaySeconds=300; public String difficulty="NORMAL"; public int worthiness=30, highHonour=50, lowHonour=-20, unworthy=-50;
  public double thorHealth=5,thorDamage=5,titanDamage=3,titanDamageReduction=2.0/3.0;
  public void validate(){if(voteSeconds<5||voteSeconds>300||earths<3||earths>15||totalCap<3||totalCap>300||earthCap<1||earthCap>100||totalCap>earths*earthCap||countdownSeconds<10||countdownSeconds>31536000||prayerSeconds<10||prayerSeconds>3600||escapeSeats<1||escapeSeats>100||maxDamageBlocksPerTick<1||maxDamageBlocksPerTick>128||anchorMaintenanceSeconds<60||anchorMaintenanceSeconds>31536000||scarRadius<8||scarRadius>64||rebellionCost<3||rebellionCost>1000||concordWindowSeconds<3||concordWindowSeconds>120||shipSeats<1||shipSeats>20||maxShips<1||maxShips>300||shipTravelSeconds<5||shipTravelSeconds>3600||projectSeconds<10||projectSeconds>3600||arkSeats<1||arkSeats>100||shieldSeconds<10||shieldSeconds>3600||firstContactSeconds<0||firstContactSeconds>31536000||secondIncursionDelaySeconds<10||secondIncursionDelaySeconds>604800||!Set.of("PEACEFUL","EASY","NORMAL","HARD").contains(difficulty)||!(thorHealth>=1&&thorHealth<=10)||!(thorDamage>=1&&thorDamage<=10)||!(titanDamage>=1&&titanDamage<=10)||!(titanDamageReduction>=0&&titanDamageReduction<.95)||unworthy>=lowHonour||lowHonour>=worthiness||worthiness>highHonour)throw new IllegalArgumentException("Invalid season config");}
 }
 public static final class Citizen {
  public String id,name,shipId; public int earth, location, honour; public Role role=Role.CITIZEN; public boolean alive=true,prayed,allfather,refugee,inSpace,cuffed; public int oxygen=180; public int lastX; public long prayerStarted; public long lastAid,stormReady,blessReady,shieldReady,tyrantReady;
  public Citizen(){}
  Citizen(String id,String name,int earth){this.id=id;this.name=name;this.earth=earth;this.location=earth;}
 }
 public static final class Earth {
  public int number, generatedName, seatsUsed, treasury,techTier=1; public String theme,leader; public EarthStatus status=EarthStatus.INTACT; public boolean coreArmed,coreResolved,anchor,concord,concordCharged,anchorPositionKnown,concordPositionKnown; public int anchorX,anchorY,anchorZ,concordX,concordY,concordZ; public long concordReadyAt,anchorUntil; public boolean bargainSigned;
  public long coreDeadline, shieldUntil; public boolean arkReady, mergerReady, province, districtBuilt; public int missileHits; public int scarCursor=-1; public int coreY=Integer.MIN_VALUE;
  public Earth(){}
  Earth(int i,int name){number=i;generatedName=name;theme=THEMES[(i-1)%THEMES.length];}
 }
 public static final class Vote {
  public String id,kind,candidate; public int earth,target; public long until; public Map<String,Boolean> ballots=new HashMap<>(); public boolean closed,passed;
  public Vote(){}
 }
 public int schema=1,incursionNumber,earthCount; public long createdAt,deadline,duration,pausedRemaining,midpointAt;
 public boolean paused,midpointDone,hardcore,titanRevealed,snapUsed,ritual,forceResolution,stormaxeCrafted; public long prayerUntil,pauseStarted,secondIncursionAt;
 public Phase phase=Phase.LOBBY; public Ending ending=Ending.NONE; public String tyrant,titan,thor,gauntletSerial,throneRuler,decree=""; public int throneTax=0,resistance=0; public boolean throneBuilt,prisonBuilt,lateWarning,impactWarning,glancing;
 public Config config=new Config();
 public Map<String,Citizen> citizens=new LinkedHashMap<>();
 public List<Earth> earths=new ArrayList<>();
 public List<Vote> votes=new ArrayList<>(); public Map<String,Long> aidCooldown=new HashMap<>(); public List<String> archive=new ArrayList<>();
 public FleetState fleet=new FleetState(); public Set<String> treaties=new HashSet<>(); public List<Operation> operations=new ArrayList<>();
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
  citizen(tyrant).role=Role.TYRANT;citizen(titan).role=Role.TITAN;gauntletSerial=UUID.randomUUID().toString();citizen(thor).role=Role.THOR;citizen(thor).honour=config.worthiness;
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
  incursionNumber++;secondIncursionAt=0;lateWarning=false;impactWarning=false;glancing=false;duration=seconds*1000;deadline=now+duration;paused=false;hardcore=false;midpointDone=false;snapUsed=false;titanRevealed=false;ritual=false;ending=Ending.NONE;midpointAt=0;prayerUntil=0;
  for(Citizen c:citizens.values()){c.prayed=false;c.allfather=false;c.prayerStarted=0;c.stormReady=0;c.blessReady=0;c.shieldReady=0;c.tyrantReady=0;}
  for(Earth e:earths){e.coreArmed=false;e.coreResolved=false;e.concord=false;e.concordCharged=false;e.concordReadyAt=0;e.concordPositionKnown=false;e.anchor=false;e.anchorPositionKnown=false;e.anchorUntil=0;e.bargainSigned=false;e.seatsUsed=0;e.arkReady=false;e.mergerReady=false;e.province=false;e.shieldUntil=0;e.missileHits=0;}
  operations.clear();votes.clear();phase=Phase.INCURSION_FIRST_HALF;note("Incursion "+incursionNumber+" started");
 }
 public long remaining(long now){return active()?Math.max(0,paused?pausedRemaining:deadline-now):0;}
 public double fraction(long now){return duration>0?Math.max(0,Math.min(1,1-remaining(now)/(double)duration)):0;}
 public void pause(long now){if(!active()||paused)throw new IllegalArgumentException("Not running");pausedRemaining=remaining(now);pauseStarted=now;paused=true;note("Incursion paused");}
 public void resume(long now){if(!active()||!paused)throw new IllegalArgumentException("Not paused");long shift=Math.max(0,now-pauseStarted);fleet.shiftPause(shift);deadline=now+pausedRemaining;for(Earth e:earths){if(e.coreArmed)e.coreDeadline+=shift;if(e.concordReadyAt>0)e.concordReadyAt+=shift;if(e.anchorUntil>0)e.anchorUntil+=shift;if(e.shieldUntil>pauseStarted)e.shieldUntil+=shift;}for(Operation o:operations)if(!o.completed&&!o.failed)o.until+=shift;if(prayerUntil>pauseStarted)prayerUntil+=shift;paused=false;note("Incursion resumed");}
 public void extend(long now,long seconds){if(!active()||seconds==0||Math.abs(seconds)>31536000)throw new IllegalArgumentException("Invalid extension");long n=Math.max(1000,Math.min(31536000000L,remaining(now)+seconds*1000));if(paused)pausedRemaining=n;else deadline=now+n;duration=Math.max(duration,n);note("Countdown adjusted");}
 public boolean advanceMidpoint(long now){if(!active()||midpointDone)return false;midpointDone=true;hardcore=true;midpointAt=now;prayerUntil=now+config.prayerSeconds*1000L;phase=Phase.INCURSION_SECOND_HALF;note("MIDPOINT: Tyrant revealed");return true;}
 public boolean dueMidpoint(long now){return active()&&!midpointDone&&!paused&&remaining(now)<=duration/2;}
 public boolean dueImpact(long now){return active()&&!paused&&remaining(now)==0;}
 public void forceMidpoint(long now){if(!active()||midpointDone)throw new IllegalArgumentException("Midpoint unavailable");if(paused)pausedRemaining=Math.min(pausedRemaining,duration/2);else deadline=Math.min(deadline,now+duration/2);}
 public boolean kill(String id){Citizen c=citizen(id);if(!hardcore||!c.alive)return false;c.alive=false;note("Lost: "+c.name);return true;}
 public List<String> snap(String actor,int target,Random rng){
  Citizen t=citizen(actor);earth(target);if(!active()||paused||!midpointDone||snapUsed||t.role!=Role.TITAN||!t.alive||t.cuffed)throw new IllegalArgumentException("Snap unavailable");
  int population=0;List<String> candidates=new ArrayList<>();for(Citizen c:citizens.values())if(c.alive&&c.earth==target){population++;if(!c.id.equals(actor)&&c.role!=Role.THOR)candidates.add(c.id);}
  if(population<2||candidates.isEmpty())throw new IllegalArgumentException("No eligible target population");Collections.shuffle(candidates,rng);
  List<String> dusted=new ArrayList<>(candidates.subList(0,Math.min(candidates.size(),population/2)));for(String id:dusted)kill(id);
  snapUsed=true;titanRevealed=true;note("Snap: Earth "+target+"; "+dusted.size()+" lost.");return dusted;
 }
 public String pray(String id,long now){Citizen c=citizen(id);if(c.role!=Role.THOR||!c.alive||!midpointDone||!active()||paused||now>prayerUntil||c.prayed)throw new IllegalArgumentException("Prayer is not available");c.prayed=true;if(c.honour>=config.highHonour){c.allfather=true;return "GRANTED";}if(c.honour<=config.unworthy)return "UNWORTHY";if(c.honour<=config.lowHonour)return "SHAMED";return "DENIED";}
 public void rewardHonour(String id,int points,String reason,long now){if(!config.actionMode)return;String k="honour:"+reason+":"+id;if(now-aidCooldown.getOrDefault(k,-3600000L)<120000)return;aidCooldown.put(k,now);honour(id,points,reason);}
 public boolean worthy(Citizen c){return c.alive&&c.honour>=config.worthiness;}
 public void honour(String id,int delta,String reason){Citizen c=citizen(id);c.honour=Math.max(-1000,Math.min(1000,c.honour+delta));note("Honour event "+c.name+": "+reason);}
 public void armCore(String id,int target,long now){Citizen c=citizen(id);Earth e=earth(target);if((!active()&&phase!=Phase.POST_INCURSION)||paused||!midpointDone||!c.alive||c.cuffed||c.inSpace||c.location!=target||e.status==EarthStatus.DESTROYED||e.coreArmed||c.earth==target||!approvedTarget(c.earth,"core",target)||phase==Phase.POST_INCURSION&&(!atWar(c.earth,target)||treaties.contains("disarmed:"+c.earth)))throw new IllegalArgumentException("Core plan unavailable");e.coreArmed=true;e.coreDeadline=now+30000;note("Core armed on Earth "+target);}
 public boolean disarmCore(String id,int target){Citizen c=citizen(id);Earth e=earth(target);if(!c.alive||c.location!=target||c.inSpace||c.earth!=target||!e.coreArmed||e.coreResolved)return false;e.coreArmed=false;note("Core disarmed on Earth "+target);return true;}
 public void escape(String id){Citizen c=citizen(id);Earth e=earth(c.location);if(!active()||paused||!c.alive||c.inSpace||e.seatsUsed>=config.escapeSeats+(e.arkReady?config.arkSeats:0))throw new IllegalArgumentException("No available escape seat");e.seatsUsed++;c.inSpace=true;c.location=0;c.oxygen=180;note(c.name+" evacuated");}
 public void land(String id,int n){Citizen c=citizen(id);Earth e=earth(n);if(!c.alive||!c.inSpace||c.shipId!=null||e.status==EarthStatus.DESTROYED||e.status==EarthStatus.EXILED)throw new IllegalArgumentException("Cannot land here");c.inSpace=false;c.location=n;c.refugee=c.earth!=n;note(c.name+" landed on Earth "+n);}
 public List<String> destroyEarth(int n){Earth e=earth(n);if(e.status==EarthStatus.DESTROYED)return List.of();e.status=EarthStatus.DESTROYED;e.scarCursor=0;e.coreResolved=true;e.coreArmed=false;List<String> lost=new ArrayList<>();for(Citizen c:citizens.values())if(c.alive&&!c.inSpace&&c.location==n){if(!hardcore)hardcore=true;if(kill(c.id))lost.add(c.id);}note("Earth "+n+" destroyed");return lost;}
 public boolean allConcord(){int n=0;for(Earth e:earths)if(e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED){n++;if(!e.concord)return false;}return n>=2;}
 public boolean allAnchors(){int n=0;for(Earth e:earths)if(e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED){n++;if(!e.anchor)return false;}return n>=2;}
 public Ending resolve(){if(!active())throw new IllegalArgumentException("Not in incursion");phase=Phase.RESOLUTION;
  long intact=earths.stream().filter(e->e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED).count();if(allConcord()||allAnchors()){ending=Ending.HARMONY;if(allConcord())for(Earth e:earths)treaties.add("disarmed:"+e.number);for(Earth e:earths)if(e.status==EarthStatus.INTACT)e.status=EarthStatus.ANCHORED;}else if(earths.stream().filter(e->usableEarth(e.number)).count()>=2&&earths.stream().filter(e->usableEarth(e.number)).allMatch(e->e.concordCharged&&e.concordReadyAt>0)){ending=Ending.HARMONY;glancing=true;for(Earth e:earths)if(usableEarth(e.number)){e.status=EarthStatus.DAMAGED;e.scarCursor=0;}note("Late Concord pulses caused a glancing collision");}else if(earths.stream().filter(e->e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED).count()>=2&&earths.stream().filter(e->e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED).allMatch(e->e.mergerReady))ending=Ending.COUNCIL_MERGER;
  else if(earths.stream().anyMatch(e->e.province)&&citizen(tyrant).alive&&!citizen(tyrant).cuffed)ending=Ending.TYRANT_PROVINCE;
  else if(earths.stream().anyMatch(e->e.status==EarthStatus.EXILED))ending=Ending.EXODUS;
  else if(intact==1)ending=Ending.VICTORS_PEACE;else if(citizens.values().stream().anyMatch(c->c.alive&&c.inSpace)&&earths.stream().anyMatch(e->e.arkReady))ending=Ending.EXODUS;else if(citizens.containsKey(tyrant)&&citizen(tyrant).alive&&!citizen(tyrant).cuffed&&ritual)ending=Ending.THRONEWORLD;else ending=Ending.SHATTERED_WORLDS;
  if(ending==Ending.THRONEWORLD){throneRuler=tyrant;throneTax=0;resistance=0;decree="";}if(ending==Ending.SHATTERED_WORLDS)for(Earth e:earths)if(e.status==EarthStatus.INTACT){e.status=EarthStatus.DAMAGED;e.scarCursor=0;}
  for(Earth e:earths)e.coreArmed=false;for(Operation o:operations)if(!o.completed)o.failed=true;phase=Phase.POST_INCURSION;paused=false;note("Ending: "+ending);return ending;
 }
 public Vote propose(String actor,String kind,int target,long now){Citizen c=citizen(actor);if(!c.alive||c.inSpace||c.cuffed||phase==Phase.LOBBY||config.noComms)throw new IllegalArgumentException("Voting unavailable");if(!Set.of("concord","anchor","war","ceasefire","missile","core","ark","merger","banishment","bargain","shield","disarmament","execute","jail","nonaggression","trade","defence","rebellion","succession").contains(kind))throw new IllegalArgumentException("Unknown vote type");if(Set.of("war","ceasefire","missile","core","merger","nonaggression","trade","defence").contains(kind)){earth(target);if(target==c.earth)throw new IllegalArgumentException("Choose another Earth");}if(Set.of("rebellion","succession").contains(kind)&&ending!=Ending.THRONEWORLD)throw new IllegalArgumentException("Only in Throneworld");if(Set.of("execute","jail").contains(kind)&&(!midpointDone||!citizen(tyrant).cuffed))throw new IllegalArgumentException("No captured Tyrant");if(votes.stream().anyMatch(v->!v.closed&&v.earth==c.earth))throw new IllegalArgumentException("Existing vote");Vote v=new Vote();v.id=UUID.randomUUID().toString().substring(0,8);v.kind=kind;v.earth=c.earth;v.target=target;v.until=now+config.voteSeconds*1000L;v.ballots.put(actor,true);votes.add(v);rewardHonour(actor,2,"civic participation",now);if(votes.size()>256)votes.removeIf(x->x.closed);return v;}
 public void ballot(String actor,String vote,boolean yes,long now){Citizen c=citizen(actor);Vote v=votes.stream().filter(x->x.id.equals(vote)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown vote"));if(!c.alive||c.cuffed||c.earth!=v.earth||v.closed||now>=v.until)throw new IllegalArgumentException("Vote unavailable");boolean first=!v.ballots.containsKey(actor);v.ballots.put(actor,yes);if(first)rewardHonour(actor,2,"civic participation",now);}
 public void closeVotes(long now){for(Vote v:votes)if(!v.closed&&now>=v.until){v.closed=true;long eligible=citizens.values().stream().filter(c->c.alive&&!c.cuffed&&c.earth==v.earth).count();long yes=v.ballots.entrySet().stream().filter(e->Boolean.TRUE.equals(e.getValue())&&citizens.containsKey(e.getKey())&&citizen(e.getKey()).alive&&!citizen(e.getKey()).cuffed&&citizen(e.getKey()).earth==v.earth).count();v.passed=eligible>0&&yes>eligible/2;note("Vote "+v.id+" "+(v.passed?"passed":"failed"));if(v.passed){if(v.kind.equals("election")&&v.candidate!=null){Citizen candidate=citizens.get(v.candidate);if(candidate!=null&&candidate.alive&&candidate.earth==v.earth)earth(v.earth).leader=v.candidate;}if(Set.of("nonaggression","trade","defence").contains(v.kind)&&approvedTarget(v.target,v.kind,v.earth)){treaties.add(v.kind+":"+Math.min(v.earth,v.target)+":"+Math.max(v.earth,v.target));if(v.kind.equals("nonaggression"))treaties.remove("war:"+Math.min(v.earth,v.target)+":"+Math.max(v.earth,v.target));}if(v.kind.equals("war")){String pair=Math.min(v.earth,v.target)+":"+Math.max(v.earth,v.target);treaties.remove("nonaggression:"+pair);treaties.add("war:"+pair);}if(v.kind.equals("disarmament"))treaties.add("disarmed:"+v.earth);if(v.kind.equals("ceasefire"))treaties.remove("war:"+Math.min(v.earth,v.target)+":"+Math.max(v.earth,v.target));}}}
 public boolean approved(int earth,String type){for(int i=votes.size()-1;i>=0;i--){Vote v=votes.get(i);if(v.earth==earth&&v.kind.equals(type)&&v.closed)return v.passed;}return false;}

 public boolean approvedTarget(int earth,String type,int target){for(int i=votes.size()-1;i>=0;i--){Vote v=votes.get(i);if(v.earth==earth&&v.kind.equals(type)&&v.target==target&&v.closed)return v.passed;}return false;}
 public boolean atWar(int a,int b){return treaties.contains("war:"+Math.min(a,b)+":"+Math.max(a,b));}
 public boolean usableEarth(int n){Earth e=earth(n);return e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED;}
 public Operation startProject(String actor,Project project,int target,long now){
  Citizen c=citizen(actor);Earth home=earth(c.earth);
  if((!active()&&(phase!=Phase.POST_INCURSION||project!=Project.MISSILE))||paused||!c.alive||c.cuffed||c.inSpace||c.location!=c.earth||!usableEarth(c.earth))throw new IllegalArgumentException("Project requires a living citizen on their own active Earth");
  String kind=project.name().toLowerCase(Locale.ROOT);
  if(project==Project.MISSILE||project==Project.MERGER){
   if(target==c.earth||!usableEarth(target)||!approvedTarget(c.earth,kind,target))throw new IllegalArgumentException("Matching Earth vote and valid target required");
  }else if(!approved(c.earth,kind))throw new IllegalArgumentException("Earth vote required");
  if(project==Project.MISSILE&&(!midpointDone||!atWar(c.earth,target)||treaties.contains("disarmed:"+c.earth)))throw new IllegalArgumentException("War declaration and midpoint required; disarmament prevents launch");
  if(project==Project.MERGER&&!approvedTarget(target,kind,c.earth))throw new IllegalArgumentException("Both Earths must approve each other");
  if(project==Project.BARGAIN&&(!midpointDone||!citizen(tyrant).alive||citizen(tyrant).cuffed||!home.bargainSigned))throw new IllegalArgumentException("Tyrant must be revealed, alive and free");
  if(project==Project.ARK&&home.arkReady||project==Project.MERGER&&home.mergerReady||project==Project.BARGAIN&&home.province)throw new IllegalArgumentException("Project already completed");
  if(operations.stream().anyMatch(o->!o.completed&&!o.failed&&o.project==project&&o.source==c.earth))throw new IllegalArgumentException("Project already pending");
  Operation o=new Operation();o.id=UUID.randomUUID().toString().substring(0,8);o.actor=actor;o.project=project;o.source=c.earth;o.target=target;o.until=now+config.projectSeconds*1000L;operations.add(o);note("Project "+kind+" "+o.id+" prepared on Earth "+o.source);return o;
 }
 public void cancelProject(String actor,String operation){Citizen c=citizen(actor);Operation o=operations.stream().filter(x->x.id.equals(operation)&&!x.completed&&!x.failed).findFirst().orElseThrow(()->new IllegalArgumentException("No pending project"));if(!c.alive||c.inSpace||c.earth!=o.source||c.location!=o.source)throw new IllegalArgumentException("Only local citizens may cancel");o.failed=true;note("Project "+o.id+" cancelled");}
 public void shield(String actor,long now){Citizen c=citizen(actor);if(!active()||paused||!c.alive||c.cuffed||c.inSpace||c.location!=c.earth||!approved(c.earth,"shield"))throw new IllegalArgumentException("Shield requires a vote and home Earth");earth(c.earth).shieldUntil=now+config.shieldSeconds*1000L;}
 public List<Operation> resolveProjects(long now){if((!active()&&phase!=Phase.POST_INCURSION)||paused)return List.of();
  List<Operation> changes=new ArrayList<>();for(Operation o:operations){if(o.completed||o.failed||o.until>(active()?Math.min(now,deadline):now))continue;changes.add(o);Earth home=earth(o.source);
   if(!usableEarth(o.source)){o.failed=true;continue;}
   switch(o.project){
    case MISSILE->{Earth target=earth(o.target);if(!usableEarth(o.target)||!atWar(o.source,o.target)||treaties.contains("disarmed:"+o.source)||target.shieldUntil>=now){o.failed=true;break;}target.missileHits++;if(target.missileHits>=3)destroyEarth(o.target);else{target.status=EarthStatus.DAMAGED;target.scarCursor=0;}}
    case ARK->home.arkReady=true;
    case MERGER->{if(!usableEarth(o.target)||!approvedTarget(o.target,"merger",o.source)){o.failed=true;break;}home.mergerReady=true;earth(o.target).mergerReady=true;}
    case BANISHMENT->{home.status=EarthStatus.EXILED;note("Earth "+o.source+" exiled");}
    case BARGAIN->{if(!citizen(tyrant).alive||citizen(tyrant).cuffed||!home.bargainSigned){o.failed=true;break;}home.province=true;}
   }
   if(!o.failed)o.completed=true;note("Project "+o.id+(o.failed?" failed":" completed"));
  }return changes;
 }

 public Citizen replaceRole(Role role,String next){if(phase==Phase.LOBBY||role==Role.CITIZEN)throw new IllegalArgumentException("No such special role");Citizen replacement=citizen(next);if(!replacement.alive||replacement.role!=Role.CITIZEN)throw new IllegalArgumentException("Replacement must be a living citizen");String oldId=switch(role){case TYRANT->tyrant;case TITAN->titan;case THOR->thor;default->throw new IllegalArgumentException("Invalid role");};Citizen old=citizen(oldId);old.role=Role.CITIZEN;old.allfather=false;old.prayed=false;replacement.role=role;switch(role){case TYRANT->tyrant=next;case TITAN->{titan=next;gauntletSerial=UUID.randomUUID().toString();}case THOR->{thor=next;replacement.honour=Math.max(replacement.honour,config.worthiness);}default->throw new IllegalArgumentException("Invalid role");}note(role+" replaced");return old;}
 public String reputation(){if(thor==null)return "Unknown";int h=citizen(thor).honour;return h>=config.highHonour?"Beloved Protector":h>=config.worthiness?"Respected":h>config.lowHonour?"Questioned":h>config.unworthy?"Feared":"Unworthy";}
 public void capture(String captor){Citizen c=citizen(captor),t=citizen(tyrant);if(!midpointDone||!c.alive||!t.alive||c.id.equals(t.id)||t.cuffed)throw new IllegalArgumentException("Capture unavailable");t.cuffed=true;t.location=-1;t.inSpace=false;note("Tyrant captured");}
 public void trial(String verdict){Citizen t=citizen(tyrant);if(!t.cuffed||!t.alive||!Set.of("execute","jail").contains(verdict))throw new IllegalArgumentException("Invalid verdict");long eligible=earths.stream().filter(e->e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED).count();long approvals=earths.stream().filter(e->e.status!=EarthStatus.DESTROYED&&e.status!=EarthStatus.EXILED&&approved(e.number,verdict)).count();if(approvals<=eligible/2)throw new IllegalArgumentException("Requires majority of surviving Earths");if(verdict.equals("execute")){hardcore=true;kill(t.id);}note("Trial: "+verdict);}

 public Vote elect(String actor,String candidate,long now){Citizen c=citizen(actor),nominee=citizen(candidate);if(!c.alive||c.cuffed||c.inSpace||!nominee.alive||nominee.earth!=c.earth||phase==Phase.LOBBY||config.noComms||votes.stream().anyMatch(v->!v.closed&&v.earth==c.earth))throw new IllegalArgumentException("Election requires an available local citizen");Vote v=new Vote();v.id=UUID.randomUUID().toString().substring(0,8);v.kind="election";v.earth=c.earth;v.candidate=candidate;v.until=now+config.voteSeconds*1000L;v.ballots.put(actor,true);votes.add(v);rewardHonour(actor,2,"civic participation",now);return v;}
 public void deposit(String actor,int count){Citizen c=citizen(actor);Earth e=earth(c.earth);if(!c.alive||c.cuffed||c.inSpace||c.location!=c.earth||count<1||count>64||e.treasury>100000-count)throw new IllegalArgumentException("Deposit unavailable");e.treasury+=count;note(c.name+" deposited "+count);}
 public void withdraw(String actor,int count){Citizen c=citizen(actor);Earth e=earth(c.earth);if(!c.alive||c.cuffed||c.inSpace||c.location!=c.earth||!c.id.equals(e.leader)||count<1||count>64||e.treasury<count)throw new IllegalArgumentException("Only local Earth leader may withdraw available funds");e.treasury-=count;note(c.name+" withdrew "+count);}
 public boolean treaty(String kind,int a,int b){return treaties.contains(kind+":"+Math.min(a,b)+":"+Math.max(a,b));}

 public void chargeConcord(String actor,long now){Citizen c=citizen(actor);Earth e=earth(c.earth);if(!active()||paused||!c.alive||c.cuffed||c.inSpace||c.location!=c.earth||!approved(e.number,"concord")||e.concordCharged)throw new IllegalArgumentException("Concord charge unavailable");e.concordCharged=true;e.concord=false;e.concordReadyAt=0;note("Concord charged on Earth "+e.number);}
 public boolean alignConcord(String actor,long now){Citizen c=citizen(actor);Earth e=earth(c.earth);if(!active()||paused||!c.alive||c.cuffed||c.inSpace||c.location!=c.earth||!e.concordCharged||remaining(now)==0)throw new IllegalArgumentException("Concord alignment unavailable");e.concordReadyAt=now;List<Earth> survivors=earths.stream().filter(x->usableEarth(x.number)).toList();if(survivors.size()<2||survivors.stream().anyMatch(x->!x.concordCharged||x.concordReadyAt==0))return false;long first=survivors.stream().mapToLong(x->x.concordReadyAt).min().orElse(now);if(now-first>config.concordWindowSeconds*1000L)return false;for(Earth earth:survivors)earth.concord=true;note("All Concord alignments synchronised");return true;}
 public void breakConcord(int n){Earth e=earth(n);e.concordCharged=false;e.concord=false;e.concordReadyAt=0;for(Earth x:earths)x.concord=false;note("Concord interrupted on Earth "+n);}

 public void decree(String actor,String text,int tax){Citizen c=citizen(actor);if(ending!=Ending.THRONEWORLD||!c.alive||!actor.equals(throneRuler)||tax<0||tax>8||text.length()>160)throw new IllegalArgumentException("Only living Throneworld ruler may issue a decree");decree=text;throneTax=tax;note("Throneworld decree issued");}
 public void contributeResistance(String actor,int count){Citizen c=citizen(actor);if(ending!=Ending.THRONEWORLD||!c.alive||c.cuffed||actor.equals(throneRuler)||count<1||count>64||resistance>10000-count)throw new IllegalArgumentException("Resistance contribution unavailable");resistance+=count;note("Resistance supplied by "+c.name);}
 public boolean rebel(String actor){Citizen c=citizen(actor);if(ending!=Ending.THRONEWORLD||!c.alive||!approved(c.earth,"rebellion")||resistance<config.rebellionCost)throw new IllegalArgumentException("Requires Earth rebellion vote and shared resources");resistance-=config.rebellionCost;throneRuler=null;throneTax=0;decree="";note("Throneworld rebellion succeeded; succession open");return true;}
 public void claimThrone(String actor){Citizen c=citizen(actor);if(ending!=Ending.THRONEWORLD||!c.alive||c.cuffed||throneRuler!=null&&citizen(throneRuler).alive||!approved(c.earth,"succession")||!actor.equals(earth(c.earth).leader))throw new IllegalArgumentException("Vacant throne, elected leader and succession vote required");throneRuler=actor;note("Throneworld succession: "+c.name);}
 public void releaseTyrant(String actor){Citizen c=citizen(actor),t=citizen(tyrant);if(!c.alive||c.cuffed||!t.alive||!t.cuffed||!atWar(c.earth,t.earth)&&c.earth!=t.earth)throw new IllegalArgumentException("Breakout unavailable");t.cuffed=false;t.location=c.location;note("Tyrant escaped prison");}

 public int upgradeTech(String actor){Citizen c=citizen(actor);Earth e=earth(c.earth);if(!c.alive||c.cuffed||c.inSpace||c.location!=c.earth||e.techTier>=4)throw new IllegalArgumentException("Research unavailable");return ++e.techTier;}
 public boolean hasTech(int earth,int tier){return !config.techProgression||earth(earth).techTier>=tier;}

 public void signBargain(String actor,int earth){Citizen c=citizen(actor);Earth e=earth(earth);if(c.role!=Role.TYRANT||!c.alive||c.cuffed||!midpointDone||!active()||!approved(earth,"bargain"))throw new IllegalArgumentException("Only a revealed Tyrant may sign an approved bargain");e.bargainSigned=true;note("Tyrant signed bargain for Earth "+earth);}
}
