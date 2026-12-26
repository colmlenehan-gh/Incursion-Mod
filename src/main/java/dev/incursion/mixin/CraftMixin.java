package dev.incursion.mixin;
import dev.incursion.IncursionMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ResultSlot.class)
public abstract class CraftMixin {
 @Inject(method="onTake",at=@At("HEAD"))
 private void incursion$forged(Player p,ItemStack st,CallbackInfo ci){if(p instanceof ServerPlayer sp)IncursionMod.craftedStormaxe(sp,st);}
}
