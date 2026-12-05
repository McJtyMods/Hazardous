package mcjty.hazardous.datagen;

import mcjty.lib.datagen.DataGen;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class FabricDataGen implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        generator.createPack().addProvider((output, lookup) -> {
            var data = new DataGen(output, lookup);
            DataGenerators.datagen(data, lookup.join());
            data.generate();
            return data;
        });
    }
}
