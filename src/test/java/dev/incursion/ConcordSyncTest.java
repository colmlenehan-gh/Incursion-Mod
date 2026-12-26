package dev.incursion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
class ConcordSyncTest {
 @Test void alignmentTiming(){Season s=new Season();var cfg=new Season.Config();cfg.totalCap=3;cfg.earthCap=1;cfg.concordWindowSeconds=10;s.begin(Map.of("a","A","b","B","c","C"),cfg,new Random(1),1000);s.startIncursion(1000,180);List<Season.Citizen> p=new ArrayList<>(s.citizens.values());for(var c:p)s.propose(c.id,"concord",0,2000);s.closeVotes(62000);for(var c:p)s.chargeConcord(c.id,62000);assertFalse(s.alignConcord(p.get(0).id,70000));assertFalse(s.alignConcord(p.get(1).id,71000));assertFalse(s.alignConcord(p.get(2).id,81000));assertFalse(s.allConcord());assertFalse(s.alignConcord(p.get(0).id,82000));assertTrue(s.alignConcord(p.get(1).id,83000));assertTrue(s.allConcord());s.breakConcord(p.get(2).earth);assertFalse(s.allConcord());}

 @Test void lateConcordGlance(){Season s=new Season();var cfg=new Season.Config();cfg.totalCap=3;cfg.earthCap=1;s.begin(Map.of("a","A","b","B","c","C"),cfg,new Random(1),1000);s.startIncursion(1000,180);s.advanceMidpoint(91000);List<Season.Citizen> p=new ArrayList<>(s.citizens.values());for(var c:p)s.propose(c.id,"concord",0,2000);s.closeVotes(62000);for(var c:p)s.chargeConcord(c.id,62000);s.alignConcord(p.get(0).id,70000);s.alignConcord(p.get(1).id,90000);s.alignConcord(p.get(2).id,110000);assertFalse(s.allConcord());s.ritual=true;assertEquals(Season.Ending.HARMONY,s.resolve());assertTrue(s.glancing);assertTrue(s.earths.stream().allMatch(e->e.status==Season.EarthStatus.DAMAGED));}
}
