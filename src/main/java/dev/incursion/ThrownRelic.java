package dev.incursion;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;

/** The real item is carried by this entity; landing returns the same stack. */
public final class ThrownRelic extends ThrowableItemProjectile {
 public ThrownRelic(EntityType<? extends ThrownRelic> type,Level world){super(type,world);}
 @Override protected Item getDefaultItem(){return IncursionMod.MJOLNIR;}
 @Override protected void onHitEntity(EntityHitResult hit){
  super.onHitEntity(hit);
  if(!level().isClientSide&&getOwner() instanceof ServerPlayer p&&hit.getEntity() instanceof LivingEntity entity&&IncursionMod.season!=null){
   Season.Citizen c=IncursionMod.citizen(p);
   if(c!=null&&c.alive&&!c.cuffed&&(!getItem().is(IncursionMod.MJOLNIR)||IncursionMod.season.worthy(c))){boolean pvp=!(entity instanceof ServerPlayer v)||IncursionMod.season.config.pvp&&(IncursionMod.citizen(v)==null||!IncursionMod.season.treaty("nonaggression",c.earth,IncursionMod.citizen(v).earth));if(pvp&&!p.serverLevel().dimension().equals(IncursionMod.key("summit"))&&!p.serverLevel().dimension().equals(IncursionMod.key("prison")))entity.hurt(p.damageSources().playerAttack(p),c.allfather?12f:6f);}
  }
 }
 @Override protected void onHit(HitResult hit){super.onHit(hit);if(!level().isClientSide)land();}
 @Override public void tick(){super.tick();if(!level().isClientSide&&tickCount>100)land();}
 public void land(){if(isRemoved())return;ItemStack stack=getItem().copy();if(!stack.isEmpty())spawnAtLocation(stack);if(level() instanceof ServerLevel w)w.sendParticles(ParticleTypes.ELECTRIC_SPARK,getX(),getY(),getZ(),12,.2,.3,.2,.03);discard();}
}
