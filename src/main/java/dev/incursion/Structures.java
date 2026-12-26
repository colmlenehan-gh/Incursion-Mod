package dev.incursion;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import java.util.*;

/** Small original voxel structures. Patterns intentionally describe only Minecraft resource blocks. */
final class Structures {
 record Cell(int x,int y,int z,Block block){}
 record Blueprint(String name,Block center,List<Cell> cells){}
 private static List<Cell> ring(Block corner,Block side){return List.of(new Cell(-1,0,-1,corner),new Cell(1,0,-1,corner),new Cell(-1,0,1,corner),new Cell(1,0,1,corner),new Cell(-1,0,0,side),new Cell(1,0,0,side),new Cell(0,0,-1,side),new Cell(0,0,1,side));}
 static Blueprint get(String plan){return switch(plan){
  case "concord"->new Blueprint(plan,IncursionMod.CONCORD_TERMINAL,ring(Blocks.AMETHYST_BLOCK,Blocks.COPPER_BLOCK));
  case "anchor"->new Blueprint(plan,IncursionMod.ANCHOR_PYLON,ring(Blocks.OBSIDIAN,Blocks.AMETHYST_BLOCK));
  case "missile"->new Blueprint(plan,IncursionMod.METEOR_SILO,ring(Blocks.OBSIDIAN,Blocks.REDSTONE_BLOCK));
  case "ark"->new Blueprint(plan,IncursionMod.ARK_DOCK,ring(Blocks.IRON_BLOCK,Blocks.SMOOTH_QUARTZ));
  case "merger"->new Blueprint(plan,IncursionMod.MERGER_PYLON,ring(Blocks.AMETHYST_BLOCK,Blocks.PRISMARINE));
  case "banishment"->new Blueprint(plan,IncursionMod.EXILE_GATE,ring(Blocks.CRYING_OBSIDIAN,Blocks.OBSIDIAN));
  case "bargain"->new Blueprint(plan,IncursionMod.BARGAIN_ALTAR,ring(Blocks.GOLD_BLOCK,Blocks.BLACKSTONE));
  case "shield"->new Blueprint(plan,IncursionMod.SHIELD_TERMINAL,ring(Blocks.LAPIS_BLOCK,Blocks.IRON_BLOCK));
  case "ship"->new Blueprint(plan,IncursionMod.SHIP_DOCK,ring(Blocks.IRON_BLOCK,Blocks.COPPER_BLOCK));
  default->throw new IllegalArgumentException("Unknown blueprint");
 };}
 static boolean matches(ServerLevel world,BlockPos pos,Blueprint b){if(!world.hasChunkAt(pos)||!world.getBlockState(pos).is(b.center))return false;for(Cell c:b.cells){BlockPos at=pos.offset(c.x,c.y,c.z);if(!world.hasChunkAt(at)||!world.getBlockState(at).is(c.block))return false;}return true;}
 static BlockPos nearby(ServerPlayer p,String plan){Blueprint b=get(plan);BlockPos at=p.blockPosition();for(BlockPos pos:BlockPos.betweenClosed(at.offset(-4,-3,-4),at.offset(4,3,4)))if(matches(p.serverLevel(),pos,b))return pos.immutable();throw new IllegalArgumentException("Build the complete "+plan+" structure. /incursion blueprint "+plan);}
 static void guide(ServerPlayer p,String plan){Blueprint b=get(plan);IncursionMod.tell(p,"Blueprint "+plan+": place "+b.center.getName().getString()+" in the centre of a flat 3×3 square.");for(Cell c:b.cells)IncursionMod.tell(p,"("+c.x+","+c.y+","+c.z+") "+c.block.getName().getString());}
}
