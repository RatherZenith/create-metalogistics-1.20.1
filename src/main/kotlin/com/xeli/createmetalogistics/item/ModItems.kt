package com.xeli.createmetalogistics.item

import com.xeli.createmetalogistics.util.altDown
import com.xeli.createmetalogistics.util.shiftDown
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem
import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.ModBlocks
import com.xeli.createmetalogistics.content.compiler.ExpansionModuleBlockItem
import com.xeli.createmetalogistics.content.stations.StationChunkLoaderBlockItem
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlockItem
import net.minecraft.network.chat.Component
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject

object ModItems {
    val ITEMS: DeferredRegister<Item> = DeferredRegister.create(ForgeRegistries.ITEMS, LogisticsMod.MODID)

    val manifestItem: RegistryObject<ManifestItem> = ITEMS.register("manifest") {
        ManifestItem(Item.Properties().stacksTo(1))
    }
    val ticketItem: RegistryObject<TicketItem> = ITEMS.register("ticket") {
        TicketItem(Item.Properties().stacksTo(1))
    }

    // Blocks
    val stockManifestCompilerBlockItem: RegistryObject<LogisticallyLinkedBlockItem> =
        ITEMS.register("stock_manifest_compiler") {
            LogisticallyLinkedBlockItem(ModBlocks.stockManifestCompilerBlock.get(), Item.Properties())
        }
    val compilerExpansionModuleBlockItem: RegistryObject<BlockItem> = ITEMS.register("expansion_module") {
        ExpansionModuleBlockItem(ModBlocks.compilerExpansionModuleBlock.get(), Item.Properties())
    }
    val stockManifestReaderBlockItem: RegistryObject<LogisticallyLinkedBlockItem> =
        ITEMS.register("stock_manifest_reader") {
            LogisticallyLinkedBlockItem(ModBlocks.stockManifestReaderBlock.get(), Item.Properties())
        }
    val stationChunkLoaderBlockItem: RegistryObject<StationChunkLoaderBlockItem> =
        ITEMS.register("station_chunk_loader") {
            StationChunkLoaderBlockItem(ModBlocks.stationChunkLoaderBlock.get(), Item.Properties())
        }
    val ticketCrateBlockItem: RegistryObject<LogisticallyLinkedBlockItem> = ITEMS.register("ticket_crate") {
        TicketCrateBlockItem(ModBlocks.ticketCrateBlock.get(), Item.Properties())
    }
    val filterRequesterBlockItem: RegistryObject<LogisticallyLinkedBlockItem> = ITEMS.register("filter_requester") {
        object: LogisticallyLinkedBlockItem(ModBlocks.filterRequesterBlock.get(), Item.Properties()) {
            override fun appendHoverText(
                stack: ItemStack,
                level: Level?,
                tooltipComponents: MutableList<Component>,
                tooltipFlag: TooltipFlag
            ) {
                if (shiftDown()) {
                    tooltipComponents.add(Component.translatable("block.createmetalogistics.filter_requester.tooltip1"))
                    tooltipComponents.add(Component.translatable("block.createmetalogistics.filter_requester.tooltip2"))
                }
                super.appendHoverText(stack, level, tooltipComponents, tooltipFlag)
            }
        }
    }

    fun register(eventBus: IEventBus) {
        ITEMS.register(eventBus)
    }
}
