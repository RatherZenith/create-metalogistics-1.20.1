package com.xeli.createmetalogistics.recipe

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.crafting.RecipeType
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModRecipeTypes {
    val RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, LogisticsMod.MODID)
    val RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, LogisticsMod.MODID)

    val DEPLOYING_WITH_DATA = RECIPE_TYPES.register("preset_custom_deployer", Supplier {
        RecipeType.simple<PresetCustomDeployerRecipe>(
            ResourceLocation.fromNamespaceAndPath(
                LogisticsMod.MODID,
                "preset_custom_deployer"
            )
        )
    })

    val PRESET_CUSTOM_DEPLOYER_SERIALIZER = RECIPE_SERIALIZERS.register("preset_custom_deployer", ::PresetCustomDeployerRecipeSerializer)

    fun register(bus: IEventBus) {
        RECIPE_TYPES.register(bus)
        RECIPE_SERIALIZERS.register(bus)
    }
}