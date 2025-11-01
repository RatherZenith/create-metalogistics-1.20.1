package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModCreativeModeTabs {
    val CREATIVE_MODE_TABS: DeferredRegister<CreativeModeTab> =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LogisticsMod.MODID)

    val MY_TAB: DeferredHolder<CreativeModeTab, CreativeModeTab> = CREATIVE_MODE_TABS.register("item_group", Supplier {
        CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.${LogisticsMod.MODID}"))
            .icon { ItemStack(ModItems.manifestItem.get()) }
            .displayItems { parameters: ItemDisplayParameters, output: CreativeModeTab.Output ->
                output.accept(ModBlocks.filterRequesterBlock)
                output.accept(ModBlocks.stockManifestCompilerBlock)
                output.accept(ModBlocks.stockManifestReaderBlock)
                output.accept(ModBlocks.stationChunkLoaderBlock)
                output.accept(ModBlocks.compilerExpansionModuleBlock)
                output.accept(ModBlocks.ticketCrateBlock)
            }
            .build()
    })

    fun register(eventBus: IEventBus) {
        CREATIVE_MODE_TABS.register(eventBus)
    }

}