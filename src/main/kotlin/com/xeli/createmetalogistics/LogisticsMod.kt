package com.xeli.createmetalogistics

import com.mojang.logging.LogUtils
import com.xeli.createmetalogistics.block.ModBlocks
import com.xeli.createmetalogistics.block.StockManifestCompilerBlock
import com.xeli.createmetalogistics.blockentity.ModBlockEntities
import com.xeli.createmetalogistics.blockentity.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.blockentity.StockManifestReaderBlockEntity
import com.xeli.createmetalogistics.item.ModCreativeModeTabs
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.component.ModDataComponents
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.server.ServerStartingEvent

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(LogisticsMod.MODID)
class LogisticsMod {
    companion object {
        // Define mod id in a common place for everything to reference
        const val MODID = "createmetalogistics"

        // Directly reference a slf4j logger
        val LOGGER = LogUtils.getLogger();

        // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
        @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = [Dist.CLIENT])
        object ClientModEvents {
            @SubscribeEvent
            fun onClientSetup(event: FMLClientSetupEvent) {

            }
        }
    }

    constructor(modEventBus: IEventBus, modContainer: ModContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(::commonSetup)

        // Register the Deferred Register to the mod event bus so blocks get registered
        ModBlocks.register(modEventBus)
        // Register the Deferred Register to the mod event bus so items get registered
        ModItems.register(modEventBus)
        // Register the Deferred Register to the mod event bus so tabs get registered
        ModCreativeModeTabs.register(modEventBus)
        ModDataComponents.register(modEventBus)
        ModBlockEntities.register(modEventBus)

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this)
        /*modEventBus.addListener {
            event: RegisterCapabilitiesEvent ->
            event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.stockManifestCompilerBlockEntityType.get(),
                {
                    be, context -> TODO() // be.inventory
                }
            )
        }*/

        modEventBus.addListener(StockManifestReaderBlockEntity.Companion::registerCapabilities)
        modEventBus.addListener(StockManifestCompilerBlockEntity.Companion::registerCapabilities)
    }

    private fun commonSetup(event: FMLCommonSetupEvent) {

    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    fun onServerStarting(event: ServerStartingEvent) {

    }
}