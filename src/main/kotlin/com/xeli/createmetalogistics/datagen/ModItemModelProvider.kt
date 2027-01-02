package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.item.ModItems
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Item
import net.minecraftforge.client.model.generators.ItemModelBuilder
import net.minecraftforge.client.model.generators.ItemModelProvider
import net.minecraftforge.common.data.ExistingFileHelper
import net.minecraftforge.registries.RegistryObject

class ModItemModelProvider(output: PackOutput, existingFileHelper: ExistingFileHelper) :
    ItemModelProvider(output, LogisticsMod.MODID, existingFileHelper) {
    override fun registerModels() {
        simpleItem(ModItems.ticketItem)
        simpleItem(ModItems.manifestItem)
    }

    fun <T : Item> handheldItem(item: RegistryObject<T>): ItemModelBuilder {
        return withExistingParent(
            item.id.path,
            mcLoc("item/handheld")
        ).texture(
            "layer0",
            modLoc("item/" + item.id.path)
        )
    }

    fun <T : Item> simpleItem(item: RegistryObject<T>): ItemModelBuilder {
        return withExistingParent(
            item.id.path,
            mcLoc("item/generated")
        ).texture(
            "layer0",
            modLoc("item/" + item.id.path)
        )
    }
}
