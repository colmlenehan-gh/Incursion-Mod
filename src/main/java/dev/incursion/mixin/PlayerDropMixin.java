package dev.incursion.mixin;
import dev.incursion.IncursionMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ServerPlayer.class)
public abstract class PlayerDropMixin {
 @Inject(method="drop(Z)Z",at=@At("HEAD"),cancellable=true)
 private void incursion$guardSelected(boolean all,CallbackInfoReturnable<Boolean> ci){ServerPlayer p=(ServerPlayer)(Object)this;if(IncursionMod.soulbound(p,p.getMainHandItem()))ci.setReturnValue(false);}
 @Inject(method="drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",at=@At("HEAD"),cancellable=true)
 private void incursion$guardDrop(ItemStack stack,boolean random,boolean retain,CallbackInfoReturnable<ItemEntity> ci){if((Object)this instanceof ServerPlayer p&&IncursionMod.soulbound(p,stack))ci.setReturnValue(null);}
}
