package com.xeli.createmetalogistics.integration.jei

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.recipe.FakeDeployingRecipe
import mezz.jei.api.recipe.RecipeType

object ModRecipeTypes {
    val CUSTOM_DEPLOYING: RecipeType<FakeDeployingRecipe> =
        RecipeType.create(LogisticsMod.MODID, "custom_data", FakeDeployingRecipe::class.java)
}