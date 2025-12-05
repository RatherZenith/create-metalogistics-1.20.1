package com.xeli.createmetalogistics.recipe

import net.minecraft.core.HolderLookup.Provider
import net.minecraft.world.item.ItemStack

enum class DeployingWithDataPresetTransformation {
    FILTER_HAS_IN_NETWORK {
        override fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack {

        }

        override fun secondaryOutput(
            inputs: DeployingRecipeWithData.MyRecipeInput,
            provider: Provider
        ): List<ItemStack> {
            TODO("Not yet implemented")
        }
    },
    FILTER {
        override fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack {
            TODO("Not yet implemented")
        }

        override fun secondaryOutput(
            inputs: DeployingRecipeWithData.MyRecipeInput,
            provider: Provider
        ): List<ItemStack> {
            TODO("Not yet implemented")
        }
    },
    TAKE_ONE_ITEM {
        override fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack {
            TODO("Not yet implemented")
        }

        override fun secondaryOutput(
            inputs: DeployingRecipeWithData.MyRecipeInput,
            provider: Provider
        ): List<ItemStack> {
            TODO("Not yet implemented")
        }
    },
    TAKE_ONE_ITEM_STACK {
        override fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack {
            TODO("Not yet implemented")
        }

        override fun secondaryOutput(
            inputs: DeployingRecipeWithData.MyRecipeInput,
            provider: Provider
        ): List<ItemStack> {
            TODO("Not yet implemented")
        }
    },
    TAKE_ONE_ITEM_TYPE {
        override fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack {
            TODO("Not yet implemented")
        }

        override fun secondaryOutput(
            inputs: DeployingRecipeWithData.MyRecipeInput,
            provider: Provider
        ): List<ItemStack> {
            TODO("Not yet implemented")
        }
    },

    RENAME_PACKAGE {
        override fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack {
            TODO("Not yet implemented")
        }

        override fun secondaryOutput(
            inputs: DeployingRecipeWithData.MyRecipeInput,
            provider: Provider
        ): List<ItemStack> {
            TODO("Not yet implemented")
        }
    },
    TRANSFER_CLIPBOARD_CONTENTS {
        override fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack {
            TODO("Not yet implemented")
        }

        override fun secondaryOutput(
            inputs: DeployingRecipeWithData.MyRecipeInput,
            provider: Provider
        ): List<ItemStack> {
            TODO("Not yet implemented")
        }
    }
    ;

    abstract fun mainOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): ItemStack
    abstract fun secondaryOutput(inputs: DeployingRecipeWithData.MyRecipeInput, provider: Provider): List<ItemStack>
}