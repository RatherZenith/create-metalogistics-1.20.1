package com.xeli.createmetalogistics.content.filterrequester

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.network.chat.Component

enum class FilterPolicy {
    ANY_TYPE,
    ONE_TYPE;

    open fun getDescription(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.filter_requester.${this.name.lowercase()}.description")

    open fun getName(): Component =
        Component.translatable("menu.${LogisticsMod.MODID}.filter_requester.${this.name.lowercase()}")
}
