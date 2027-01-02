package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters
import net.minecraft.world.item.ItemStack
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier

object ModCreativeModeTabs {
    val CREATIVE_MODE_TABS: DeferredRegister<CreativeModeTab> =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LogisticsMod.MODID)

    val MY_TAB: RegistryObject<CreativeModeTab> = CREATIVE_MODE_TABS.register("item_group", Supplier {
        CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.${LogisticsMod.MODID}"))
            .icon { ItemStack(ModItems.manifestItem.get()) }
            .displayItems { _: ItemDisplayParameters, output: CreativeModeTab.Output ->
                output.accept(ItemStack(ModBlocks.filterRequesterBlock.get()))
                output.accept(ItemStack(ModBlocks.stockManifestCompilerBlock.get()))
                output.accept(ItemStack(ModBlocks.stockManifestReaderBlock.get()))
                output.accept(ItemStack(ModBlocks.stationChunkLoaderBlock.get()))
                output.accept(ItemStack(ModBlocks.compilerExpansionModuleBlock.get()))
                output.accept(ItemStack(ModBlocks.ticketCrateBlock.get()))
            }
            .build()
    })

    fun register(eventBus: IEventBus) {
        CREATIVE_MODE_TABS.register(eventBus)
    }

}
