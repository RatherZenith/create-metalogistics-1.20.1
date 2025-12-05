package com.xeli.createmetalogistics.integration.jei

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.recipe.DeployingRecipeWithData
import mezz.jei.api.recipe.RecipeType

object ModRecipeTypes {
    val CUSTOM_DEPLOYING: RecipeType<DeployingRecipeWithData> =
        RecipeType.create(LogisticsMod.MODID, "custom_data", DeployingRecipeWithData::class.java)
}