package dev.incursion;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
/** Resource generation is handled by scripts/generate_resources.py for reproducible dimension JSON and art. */
public final class IncursionDataGen implements DataGeneratorEntrypoint {
 @Override public void onInitializeDataGenerator(FabricDataGenerator generator){generator.createPack();}
}
