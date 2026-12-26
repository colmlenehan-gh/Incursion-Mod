package dev.incursion;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import java.util.Random;

/** Adds dimension-specific original resource veins to newly generated Earth chunks. */
final class EarthResources {
 static void generate(ServerLevel world,LevelChunk chunk){
  var location=world.dimension().location();if(!location.getNamespace().equals(IncursionMod.MOD_ID)||!location.getPath().startsWith("earth_"))return;
  int earth;try{earth=Integer.parseInt(location.getPath().substring(6));}catch(NumberFormatException e){return;}if(earth<1||earth>15)return;
  int startX=chunk.getPos().getMinBlockX(),startZ=chunk.getPos().getMinBlockZ();
  Random r=new Random(world.getSeed()^((long)chunk.getPos().x*341873128712L)^((long)chunk.getPos().z*132897987541L)^((long)earth*9151));
  Block ore=IncursionMod.ESSENCE_ORES[(earth-1)%IncursionMod.ESSENCE_ORES.length];
  for(int vein=0;vein<2;vein++)grow(chunk,r,startX,startZ,ore,-32,25,5);
  if(r.nextInt(8)==0)grow(chunk,r,startX,startZ,IncursionMod.URU_ORE,-52,-20,3);
  if((earth-1)%6==3&&r.nextInt(12)==0){int x=startX+4+r.nextInt(8),z=startZ+4+r.nextInt(8);for(int y=120;y>=50;y--){BlockPos p=new BlockPos(x,y,z);if(chunk.getBlockState(p).is(Blocks.OAK_LOG)||chunk.getBlockState(p).is(Blocks.SPRUCE_LOG)){chunk.setBlockState(p,IncursionMod.WORLDWOOD_LOG.defaultBlockState(),false);break;}}}
 }
 private static void grow(LevelChunk chunk,Random r,int sx,int sz,Block ore,int minY,int maxY,int size){
  int x=2+r.nextInt(12),z=2+r.nextInt(12),y=minY+r.nextInt(maxY-minY+1);
  for(int n=0;n<size;n++){BlockPos p=new BlockPos(sx+x,y,sz+z);if(chunk.getBlockState(p).is(Blocks.STONE)||chunk.getBlockState(p).is(Blocks.DEEPSLATE)||chunk.getBlockState(p).is(Blocks.TUFF))chunk.setBlockState(p,ore.defaultBlockState(),false);x=Math.max(1,Math.min(14,x+r.nextInt(3)-1));z=Math.max(1,Math.min(14,z+r.nextInt(3)-1));y=Math.max(minY,Math.min(maxY,y+r.nextInt(3)-1));}
 }
}
