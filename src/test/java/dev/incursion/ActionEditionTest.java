package dev.incursion;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
final class ActionEditionTest {
 @Test void defaultsAreFastAndValid(){var c=Season.Config.actionDefaults();c.validate();assertEquals(1800,c.countdownSeconds);assertEquals(90,c.firstContactSeconds);assertEquals(20,c.voteSeconds);assertFalse(c.techProgression);}
 @Test void honourCannotBeFarmedByRapidVotes(){var c=Season.Config.actionDefaults();Season s=new Season();s.begin(Map.of("a","A","b","B","c","C"),c,new Random(4),1000000);var p=s.citizens.values().iterator().next();int original=p.honour;s.rewardHonour(p.id,5,"test",1000000);s.rewardHonour(p.id,5,"test",1001000);assertEquals(original+5,p.honour);s.rewardHonour(p.id,5,"test",1120000);assertEquals(original+10,p.honour);}
 @Test void fastVoteClosesAfter20Seconds(){var c=Season.Config.actionDefaults();Season s=new Season();s.begin(Map.of("a","A","b","B","c","C"),c,new Random(4),1000000);var p=s.citizens.values().iterator().next();var v=s.propose(p.id,"concord",0,1000000);s.closeVotes(1019999);assertFalse(v.closed);s.closeVotes(1020000);assertTrue(v.passed);}
}
