package com.xeli.createmetalogistics.recipe

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.crafting.RecipeSerializer
import net.minecraft.world.item.crafting.RecipeType
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier

object ModRecipeTypes {
    val RECIPE_TYPES: DeferredRegister<RecipeType<*>> =
        DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, LogisticsMod.MODID)
    val RECIPE_SERIALIZERS: DeferredRegister<RecipeSerializer<*>> =
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, LogisticsMod.MODID)

    val DEPLOYING_WITH_DATA: RegistryObject<RecipeType<PresetCustomDeployerRecipe>> =
        RECIPE_TYPES.register("preset_custom_deployer", Supplier {
            RecipeType.simple<PresetCustomDeployerRecipe>(
                ResourceLocation(LogisticsMod.MODID, "preset_custom_deployer")
            )
        })

    val PRESET_CUSTOM_DEPLOYER_SERIALIZER: RegistryObject<PresetCustomDeployerRecipeSerializer> =
        RECIPE_SERIALIZERS.register("preset_custom_deployer", ::PresetCustomDeployerRecipeSerializer)

    fun register(bus: IEventBus) {
        RECIPE_TYPES.register(bus)
        RECIPE_SERIALIZERS.register(bus)
    }
}
