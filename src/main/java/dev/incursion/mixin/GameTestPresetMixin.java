package dev.incursion.mixin;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
/** The official headless harness hard-codes FLAT and discards datapack dimensions. Only in GameTest mode select Incursion's own preset. */
@Mixin(GameTestServer.class)
public abstract class GameTestPresetMixin {
 @Redirect(method="method_40377",remap=false,at=@At(value="FIELD",target="Lnet/minecraft/world/level/levelgen/presets/WorldPresets;FLAT:Lnet/minecraft/resources/ResourceKey;",remap=true),require=0)
 private static ResourceKey<WorldPreset> incursion$selectTestPreset(){
  return System.getProperty("fabric-api.gametest")!=null ? ResourceKey.create(Registries.WORLD_PRESET,ResourceLocation.fromNamespaceAndPath("incursion_mod","incursion")) : WorldPresets.FLAT;
 }
}
