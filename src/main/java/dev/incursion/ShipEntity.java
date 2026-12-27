package dev.incursion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A physical, persistent, boardable spacecraft. Navigation is an authoritative orbit transition. */
public final class ShipEntity extends Entity {
 public String shipId="";
 public ShipEntity(EntityType<? extends ShipEntity> type,Level world){super(type,world);setNoGravity(true);}
 @Override protected void defineSynchedData(SynchedEntityData.Builder builder){}
 @Override protected void readAdditionalSaveData(CompoundTag tag){shipId=tag.getString("IncursionShip");}
 @Override protected void addAdditionalSaveData(CompoundTag tag){tag.putString("IncursionShip",shipId);}
 @Override public boolean isPickable(){return true;}
 @Override public boolean isPushable(){return false;}
 @Override public InteractionResult interact(Player player,InteractionHand hand){
  if(level().isClientSide)return InteractionResult.SUCCESS;
  if(player instanceof ServerPlayer p&&IncursionMod.season!=null){try{FleetState.Ship s=IncursionMod.season.fleet.get(shipId);if(!s.crew.contains(IncursionMod.id(p))){if(s.invitations.contains(IncursionMod.id(p))){FleetRuntime.board(p,shipId);IncursionMod.save();return InteractionResult.CONSUME;}throw new IllegalArgumentException("Only invited crew may board");}if(!p.startRiding(this,true))throw new IllegalArgumentException("Cannot board");IncursionMod.tell(p,"Boarded ship "+s.id);FleetRuntime.menu(p);}catch(IllegalArgumentException ex){IncursionMod.tell(p,ex.getMessage());}return InteractionResult.CONSUME;}
  return InteractionResult.PASS;
 }
 @Override protected boolean canAddPassenger(Entity passenger){if(level().isClientSide)return super.canAddPassenger(passenger);if(IncursionMod.season==null)return false;FleetState.Ship s=IncursionMod.season.fleet.ships.get(shipId);return s!=null&&s.crew.contains(passenger.getUUID().toString())&&getPassengers().size()<s.capacity;}
 @Override protected void positionRider(Entity passenger,Entity.MoveFunction move){int i=getPassengers().indexOf(passenger);double x=((i%4)-1.5)*.75,z=(i/4)*.85-.4;move.accept(passenger,getX()+x,getY()+.65,getZ()+z);}
 @Override public void tick(){super.tick();setDeltaMovement(Vec3.ZERO);if(!level().isClientSide&&IncursionMod.season!=null){FleetState.Ship ship=IncursionMod.season.fleet.ships.get(shipId);if(ship==null||ship.stage==FleetState.Stage.LOST||ship.stage==FleetState.Stage.LANDED)discard();}}
 @Override public boolean hurt(DamageSource source,float amount){if(!level().isClientSide&&IncursionMod.season!=null&&source.getEntity() instanceof ServerPlayer attacker){FleetState.Ship ship=IncursionMod.season.fleet.ships.get(shipId);Season.Citizen c=IncursionMod.citizen(attacker);if(ship!=null&&c!=null&&c.alive&&!ship.crew.contains(c.id)&&IncursionMod.season.config.pvp&&IncursionMod.season.atWar(c.earth,ship.home)){ship.hull=Math.max(0,ship.hull-Math.min(10,Math.max(1,(int)amount)));IncursionMod.save();return true;}}return false;}
}
