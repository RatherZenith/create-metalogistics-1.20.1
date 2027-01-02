package com.xeli.createmetalogistics.util

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.sounds.SoundEvent
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
fun playUiSound(sound: SoundEvent, volume: Float, pitch: Float) {
    Minecraft.getInstance().soundManager.play(
        SimpleSoundInstance.forUI(sound, pitch, volume * 0.25f)
    )
}