package com.xeli.createmetalogistics.integration.jei

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.integration.CustomDeployerRecipeCanBeDisplayed
import mezz.jei.api.recipe.RecipeType

object ModRecipeTypes {
    val CUSTOM_DEPLOYING: RecipeType<CustomDeployerRecipeCanBeDisplayed> =
        RecipeType.create(
            LogisticsMod.MODID,
            "custom_data",
            CustomDeployerRecipeCanBeDisplayed::class.java
        )
}