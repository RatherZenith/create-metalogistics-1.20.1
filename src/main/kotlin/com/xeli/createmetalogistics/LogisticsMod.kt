package com.xeli.createmetalogistics

import com.mojang.logging.LogUtils
import com.xeli.createmetalogistics.integration.displaysource.ModDisplaySources
import com.xeli.createmetalogistics.item.ModCreativeModeTabs
import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.item.attribute.ModItemAttributeTypes
import com.xeli.createmetalogistics.network.ModPackets
import com.xeli.createmetalogistics.recipe.ModRecipeTypes
import com.xeli.createmetalogistics.screen.ModMenuTypes
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.fml.ModLoadingContext
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.config.ModConfig
import org.slf4j.Logger
import thedarkcolour.kotlinforforge.KotlinModLoadingContext

// The value here should match an entry in the META-INF/mods.toml file
@Mod(LogisticsMod.MODID)
class LogisticsMod {
    companion object {
        // Define mod id in a common place for everything to reference
        const val MODID = "createmetalogistics"

        // Directly reference a slf4j logger
        val LOGGER: Logger = LogUtils.getLogger()

        fun translation(suffix: String): MutableComponent = Component.translatable("$MODID.$suffix")
    }

    init {
        // Kotlin for Forge provides its own loading context; FMLJavaModLoadingContext is not usable here.
        val modEventBus = KotlinModLoadingContext.get().getKEventBus()

        // Register the Deferred Registers to the mod event bus so entries get registered
        ModBlocks.register(modEventBus)
        ModItems.register(modEventBus)
        ModCreativeModeTabs.register(modEventBus)
        ModBlockEntities.register(modEventBus)
        ModMenuTypes.register(modEventBus)
        ModRecipeTypes.register(modEventBus)

        ModItemAttributeTypes.register(modEventBus)
        ModDisplaySources.register(modEventBus)

        // Event listeners living in Kotlin objects have to be registered manually,
        // because Forge cannot instantiate a Kotlin object through reflection.
        MinecraftForge.EVENT_BUS.register(ChunkLoader)
        MinecraftForge.EVENT_BUS.register(com.xeli.createmetalogistics.recipe.CustomDeployerRecipeEventListener)
        modEventBus.register(MyConfig)
        modEventBus.register(com.xeli.createmetalogistics.datagen.DataGenerators)

        ModPackets.register()

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
            Runnable { modEventBus.register(LogisticsModClient) }
        }

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, MyConfig.SPEC)
    }
}
