package dev.incursion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
/** Small original built-in administrative spaces; no copied terrain or external art. */
final class WorldSites {
 static void prison(ServerLevel w,BlockPos center){
  for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){w.setBlockAndUpdate(center.offset(x,-1,z),Blocks.POLISHED_DEEPSLATE.defaultBlockState());w.setBlockAndUpdate(center.offset(x,4,z),Blocks.DEEPSLATE_TILES.defaultBlockState());if(Math.abs(x)==4||Math.abs(z)==4)for(int y=0;y<4;y++)w.setBlockAndUpdate(center.offset(x,y,z),Blocks.IRON_BARS.defaultBlockState());}
  w.setBlockAndUpdate(center.offset(0,0,-3),Blocks.SEA_LANTERN.defaultBlockState());
 }
 static void throne(ServerLevel w,BlockPos center){
  for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){w.setBlockAndUpdate(center.offset(x,-1,z),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());if(Math.abs(x)==5||Math.abs(z)==5)for(int y=0;y<3;y++)w.setBlockAndUpdate(center.offset(x,y,z),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());}
  for(int y=0;y<4;y++)w.setBlockAndUpdate(center.offset(0,y,-3),Blocks.GOLD_BLOCK.defaultBlockState());
  for(int x=-1;x<=1;x++){w.setBlockAndUpdate(center.offset(x,0,-2),Blocks.GOLD_BLOCK.defaultBlockState());w.setBlockAndUpdate(center.offset(x,1,-2),Blocks.RED_CARPET.defaultBlockState());}
  w.setBlockAndUpdate(center.offset(0,0,5),Blocks.AIR.defaultBlockState());w.setBlockAndUpdate(center.offset(0,1,5),Blocks.AIR.defaultBlockState());w.setBlockAndUpdate(center.offset(0,2,5),Blocks.AIR.defaultBlockState());
 }
}
