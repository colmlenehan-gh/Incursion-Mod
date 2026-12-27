package dev.incursion;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.GameType;

/** Server-controlled finite thunder glide; permits no stationary flight or client trust. */
final class FlightRuntime {
 private static final Map<UUID,Integer> glides=new HashMap<>();
 private static final Set<UUID> airborneUsed=new HashSet<>();
 static void clear(){glides.clear();airborneUsed.clear();}
 static boolean eligible(ServerPlayer p){
  Season.Citizen c=IncursionMod.citizen(p);
  if(c==null||!c.alive||c.cuffed||c.inSpace||p.isPassenger()||p.isSpectator()||p.gameMode.getGameModeForPlayer()==GameType.CREATIVE||!IncursionMod.season.config.actionMode||!p.serverLevel().dimension().location().getPath().startsWith("earth_"))return false;
  boolean hammer=(p.getMainHandItem().is(IncursionMod.MJOLNIR)||p.getOffhandItem().is(IncursionMod.MJOLNIR))&&IncursionMod.season.worthy(c);
  boolean axe=c.role==Season.Role.THOR&&(p.getMainHandItem().is(IncursionMod.STORMAXE)||p.getOffhandItem().is(IncursionMod.STORMAXE));
  return hammer||axe;
 }
 static void launch(ServerPlayer p){
  UUID id=p.getUUID();
  if(!eligible(p)||p.onGround()||p.isInWater()||airborneUsed.contains(id))throw new IllegalArgumentException("Thunder glide unavailable");
  airborneUsed.add(id);glides.put(id,120);Vec3 facing=p.getLookAngle();
  p.setDeltaMovement(facing.x*.7,.72,facing.z*.7);p.hurtMarked=true;p.fallDistance=0;
  p.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER,.4f,1.3f);
 }
 static void tick(MinecraftServer server){Set<UUID> online=new HashSet<>();for(ServerPlayer p:server.getPlayerList().getPlayers()){
  UUID id=p.getUUID();online.add(id);
  if(p.onGround()){airborneUsed.remove(id);glides.remove(id);continue;}
  Integer left=glides.get(id);if(left==null)continue;if(left<=0||!eligible(p)||p.isInWater()){glides.remove(id);continue;}
  glides.put(id,left-1);if(left>108)continue;
  if(left%3==0){Vec3 look=p.getLookAngle();double h=Math.max(.15,Math.sqrt(look.x*look.x+look.z*look.z));double speed=.85+Math.max(0,-look.y)*.45;double descent=-.12-.30*Math.max(0,-look.y);p.setDeltaMovement(look.x/h*speed,descent,look.z/h*speed);p.hurtMarked=true;p.fallDistance=0;
   p.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,p.getX(),p.getY()+.5,p.getZ(),2,.15,.15,.15,.02);}
 }
 glides.keySet().retainAll(online);airborneUsed.retainAll(online);}
}
