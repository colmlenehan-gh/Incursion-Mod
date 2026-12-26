package dev.incursion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
class PostSeasonTest {
 static final long NOW=1000000;
 static Season game(){Season s=new Season();var cfg=new Season.Config();cfg.totalCap=9;cfg.earthCap=3;Map<String,String> p=new LinkedHashMap<>();for(int i=0;i<9;i++)p.put("p"+i,"Player"+i);s.begin(p,cfg,new Random(10),NOW);s.contact();s.startIncursion(NOW,300);s.advanceMidpoint(NOW+150000);return s;}
 static String actor(Season s,int n){return s.citizens.values().stream().filter(c->c.earth==n).findFirst().orElseThrow().id;}
 static void vote(Season s,int n,String kind,int target,long at){var v=s.propose(actor(s,n),kind,target,at);for(var c:s.citizens.values())if(c.earth==n&&c.alive&&!c.cuffed)s.ballot(c.id,v.id,true,at+1);s.closeVotes(at+60000);assertTrue(v.passed);}
 @Test void pureConcordDisarmsAndResearch(){Season s=game();String a=actor(s,1);assertFalse(s.hasTech(1,3));assertEquals(2,s.upgradeTech(a));assertEquals(3,s.upgradeTech(a));assertTrue(s.hasTech(1,3));assertEquals(4,s.upgradeTech(a));assertThrows(IllegalArgumentException.class,()->s.upgradeTech(a));for(var e:s.earths)e.concord=true;assertEquals(Season.Ending.HARMONY,s.resolve());assertTrue(s.treaties.contains("disarmed:1"));}
 @Test void postIncursionWarProject(){Season s=game();for(var e:s.earths)e.anchor=true;s.resolve();long t=NOW+400000;vote(s,1,"war",2,t);vote(s,1,"missile",2,t+60000);var o=s.startProject(actor(s,1),Season.Project.MISSILE,2,t+120000);s.resolveProjects(t+181000);assertTrue(o.completed);assertEquals(Season.EarthStatus.DAMAGED,s.earth(2).status);}
 @Test void rebellionAndSuccession(){Season s=game();s.ritual=true;assertEquals(Season.Ending.THRONEWORLD,s.resolve());assertEquals(s.tyrant,s.throneRuler);s.decree(s.tyrant,"No weapons in the throne hall",2);assertEquals(2,s.throneTax);var c=s.citizens.values().stream().filter(x->!x.id.equals(s.tyrant)).findFirst().orElseThrow();s.contributeResistance(c.id,20);vote(s,c.earth,"rebellion",0,NOW+400000);s.rebel(c.id);assertNull(s.throneRuler);s.earth(c.earth).leader=c.id;vote(s,c.earth,"succession",0,NOW+460000);s.claimThrone(c.id);assertEquals(c.id,s.throneRuler);}
}
