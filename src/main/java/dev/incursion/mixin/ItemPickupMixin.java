package dev.incursion.mixin;
import dev.incursion.IncursionMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ItemEntity.class)
public abstract class ItemPickupMixin {
 @Inject(method="playerTouch",at=@At("HEAD"),cancellable=true)
 private void incursion$worthy(Player p,CallbackInfo ci){if(p instanceof ServerPlayer sp&&(IncursionMod.unworthy(sp,((ItemEntity)(Object)this).getItem())||IncursionMod.denyGauntletPickup(sp,((ItemEntity)(Object)this).getItem())))ci.cancel();}
}
