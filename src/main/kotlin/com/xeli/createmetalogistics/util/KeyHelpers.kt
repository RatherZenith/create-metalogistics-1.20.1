package com.xeli.createmetalogistics.util

import net.minecraft.client.gui.screens.Screen

/**
 * 1.20.1's TooltipFlag has no hasShiftDown()/hasAltDown() (those were added in 1.21),
 * so fall back to the client-side Screen helpers.
 */
fun shiftDown(): Boolean = Screen.hasShiftDown()

fun altDown(): Boolean = Screen.hasAltDown()
