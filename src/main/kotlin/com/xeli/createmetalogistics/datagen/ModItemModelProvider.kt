package com.xeli.createmetalogistics.datagen

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.data.PackOutput
import net.minecraft.world.item.Item
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder
import net.neoforged.neoforge.client.model.generators.ItemModelProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.registries.DeferredItem

class ModItemModelProvider(output: PackOutput, existingFileHelper: ExistingFileHelper) :
    ItemModelProvider(output, LogisticsMod.MODID, existingFileHelper) {
    override fun registerModels() {

    }
    fun <T : Item> handheldItem(item: DeferredItem<T>): ItemModelBuilder {
        return withExistingParent(
            item.id.path,
            mcLoc("item/handheld")
        ).texture(
            "layer0",
            modLoc("item/" + item.id.path)
        )
    }
    fun <T : Item> simpleItem(item: DeferredItem<T>): ItemModelBuilder {
        return withExistingParent(
            item.id.path,
            mcLoc("item/generated")
        ).texture(
            "layer0",
            modLoc("item/" + item.id.path)
        )
    }
}