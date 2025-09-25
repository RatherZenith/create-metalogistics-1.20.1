package com.xeli.createmetalogistics

import com.mojang.logging.LogUtils
import com.xeli.createmetalogistics.component.ModDataComponents
import com.xeli.createmetalogistics.content.compiler.CompilerExpansionModuleBlockEntity
import com.xeli.createmetalogistics.content.compiler.StockManifestCompilerBlockEntity
import com.xeli.createmetalogistics.content.reader.StockManifestReaderBlockEntity
import com.xeli.createmetalogistics.content.ticketcrate.TicketCrateBlockEntity
import com.xeli.createmetalogistics.item.ModCreativeModeTabs
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.item.attribute.ModItemAttributeTypes
import com.xeli.createmetalogistics.network.ModPackets
import com.xeli.createmetalogistics.recipe.FakeDeployingRecipe
import com.xeli.createmetalogistics.screen.ModMenuTypes
import com.xeli.createmetalogistics.screen.custom.CompilerScreen
import com.xeli.createmetalogistics.screen.custom.ExpansionModuleScreen
import com.xeli.createmetalogistics.screen.custom.ReaderScreen
import com.xeli.createmetalogistics.screen.custom.TicketCrateScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.Registry
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.common.Mod
import net.neoforged.fml.config.ModConfig
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.client.gui.ConfigurationScreen
import net.neoforged.neoforge.client.gui.IConfigScreenFactory
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.server.ServerStartingEvent
import net.neoforged.neoforge.registries.NewRegistryEvent
import org.slf4j.Logger

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(LogisticsMod.MODID)
class LogisticsMod {
    companion object {
        // Define mod id in a common place for everything to reference
        const val MODID = "createmetalogistics"

        // Directly reference a slf4j logger
        val LOGGER: Logger = LogUtils.getLogger()

        // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
        @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = [Dist.CLIENT])
        object ClientModEvents {
            @SubscribeEvent
            fun onClientSetup(event: FMLClientSetupEvent) {

            }

            @SubscribeEvent
            fun registerScreens(event: RegisterMenuScreensEvent) {
                event.register(ModMenuTypes.COMPILER_MENU.get(), ::CompilerScreen)
                event.register(ModMenuTypes.EXPANSION_MODULE_MENU.get(), ::ExpansionModuleScreen)
                event.register(ModMenuTypes.READER_MENU.get(), ::ReaderScreen)
                event.register(ModMenuTypes.TICKET_CRATE_MENU.get(), ::TicketCrateScreen)
            }
        }

        public val FAKE_DEPLOYING_RECIPE_REGISTRY_KEY: ResourceKey<Registry<FakeDeployingRecipe>> =
            ResourceKey.createRegistryKey(
                ResourceLocation.fromNamespaceAndPath(MODID, "fake_deploying")
            )
        public val FAKE_DEPLOYING_RECIPE_REGISTRY: Registry<FakeDeployingRecipe> =
            net.neoforged.neoforge.registries.RegistryBuilder(FAKE_DEPLOYING_RECIPE_REGISTRY_KEY)
                .sync(false)
                .create()

        fun registerRegistries(event: NewRegistryEvent) {
            event.register(FAKE_DEPLOYING_RECIPE_REGISTRY)
        }

        fun translation(suffix: String): MutableComponent = Component.translatable("$MODID.$suffix")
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
        ModMenuTypes.register(modEventBus)
        FakeDeployingRecipe.register(modEventBus)

        ModItemAttributeTypes.register(modEventBus)

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this)

        modEventBus.addListener(ModPackets::register)
        modEventBus.addListener(StockManifestReaderBlockEntity.Companion::registerCapabilities)
        modEventBus.addListener(StockManifestCompilerBlockEntity.Companion::registerCapabilities)
        modEventBus.addListener(CompilerExpansionModuleBlockEntity.Companion::registerCapabilities)
        modEventBus.addListener(TicketCrateBlockEntity.Companion::registerCapabilities)
        modEventBus.addListener(Companion::registerRegistries)

        modContainer.registerConfig(ModConfig.Type.SERVER, MyConfig.SPEC)
    }

    private fun commonSetup(event: FMLCommonSetupEvent) {

    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    fun onServerStarting(event: ServerStartingEvent) {

    }
}

@Mod(LogisticsMod.MODID, dist = [Dist.CLIENT])
class LogisticsModClient {
    constructor(modEventBus: IEventBus, modContainer: ModContainer) {
        modContainer.registerExtensionPoint(
            IConfigScreenFactory::class.java,
            IConfigScreenFactory { mod: ModContainer, parent: Screen -> ConfigurationScreen(mod, parent) })
    }
}