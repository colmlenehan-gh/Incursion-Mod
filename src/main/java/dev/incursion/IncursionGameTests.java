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
}
