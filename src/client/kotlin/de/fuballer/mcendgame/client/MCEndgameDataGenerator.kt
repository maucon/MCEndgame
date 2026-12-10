package de.fuballer.mcendgame.client

import de.fuballer.mcendgame.client.component.datagen.*
import de.fuballer.mcendgame.main.component.biome.CustomBiomes
import de.fuballer.mcendgame.main.component.dimension.CustomDimensions
import de.fuballer.mcendgame.main.component.sound.CustomInstruments
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries

object MCEndgameDataGenerator : DataGeneratorEntrypoint {
    override fun onInitializeDataGenerator(fabricDataGenerator: FabricDataGenerator) {
        val pack = fabricDataGenerator.createPack()

        pack.addProvider(::CustomBlockTagProvider)
        pack.addProvider(::CustomItemTagProvider)
        pack.addProvider(::CustomEntityTagProvider)
        pack.addProvider(::CustomLootTableProvider)
        pack.addProvider(::CustomModelProvider)
        pack.addProvider(::CustomDamageTypeProvider)
        pack.addProvider(::CustomRecipeProvider)
        pack.addProvider(::CustomDamageTypeTagProvider)
        pack.addProvider(::CustomWorldGeneratorProvider)
        pack.addProvider(::CustomRegistryProvider)
        pack.addProvider(::CustomAdvancementProvider)
    }

    override fun buildRegistry(registryBuilder: RegistrySetBuilder) {
        registryBuilder
            .add(Registries.BIOME, CustomBiomes::bootstrap)
            .add(Registries.DIMENSION_TYPE, CustomDimensions::bootstrap)
            .add(Registries.INSTRUMENT, CustomInstruments::bootstrap)
    }
}
