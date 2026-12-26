package dev.incursion.mixin;
import dev.incursion.IncursionMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
@Mixin(LivingEntity.class)
public abstract class LivingDamageMixin {
 @ModifyVariable(method="hurt",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private float incursion$hiddenTitanHealth(float amount){Object self=this;return self instanceof ServerPlayer p?IncursionMod.adjustIncomingDamage(p,amount):amount;}
}
