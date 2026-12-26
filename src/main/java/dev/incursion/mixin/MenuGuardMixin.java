package dev.incursion.mixin;
import dev.incursion.IncursionMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(AbstractContainerMenu.class)
public abstract class MenuGuardMixin {
 @Inject(method="clicked",at=@At("HEAD"),cancellable=true)
 private void incursion$guardSlot(int slot,int button,ClickType type,Player p,CallbackInfo ci){
  if(!(p instanceof ServerPlayer sp))return;
  AbstractContainerMenu menu=(AbstractContainerMenu)(Object)this;
  ItemStack st=slot>=0&&slot<menu.slots.size()?menu.slots.get(slot).getItem():ItemStack.EMPTY;
  ItemStack carried=menu.getCarried();
  boolean soul=IncursionMod.soulbound(sp,st)||IncursionMod.soulbound(sp,carried);boolean swappedUnworthy=type==ClickType.SWAP&&button>=0&&button<sp.getInventory().getContainerSize()&&IncursionMod.unworthy(sp,sp.getInventory().getItem(button));
  if(type==ClickType.SWAP&&button>=0&&button<sp.getInventory().getContainerSize())soul|=IncursionMod.soulbound(sp,sp.getInventory().getItem(button));
  if((slot>=0&&slot<menu.slots.size()&&menu.slots.get(slot) instanceof ResultSlot&&!IncursionMod.canCraftStormaxe(sp,st))||(soul&&(!(menu instanceof InventoryMenu)||type==ClickType.THROW||slot<0))||swappedUnworthy||IncursionMod.unworthy(sp,st)||IncursionMod.unworthy(sp,carried)){ci.cancel();menu.broadcastFullState();}
 }
}
