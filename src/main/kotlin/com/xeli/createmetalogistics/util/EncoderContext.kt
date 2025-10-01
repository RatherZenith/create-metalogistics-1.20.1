package com.xeli.createmetalogistics.util

import com.mojang.serialization.Codec
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.resources.RegistryOps

@JvmInline
value class EncoderContext(
    val encoder: RegistryOps<Tag>
) {
    inline fun <T> Tag?.runIfPresent(codec: Codec<T>, crossinline action: (T) -> Unit) {
        val result = codec.decode(encoder, this).result()
        if (result.isPresent) {
            action(result.get().first)
        }
    }

    fun <T> CompoundTag.store(key: String, codec: Codec<T>, encodable: T) {
        put(key, codec.encode(encodable, encoder, encoder.empty()).result().get())
    }

    @Suppress("UNUSED_EXPRESSION")
    inline operator fun invoke(crossinline action: EncoderContext.() -> Unit) = action()
    companion object {
        inline val HolderLookup.Provider.nbtCtx: EncoderContext
            get() = EncoderContext(createSerializationContext(NbtOps.INSTANCE))
    }
}


/*inline fun<T> Tag.runIfPresent(encoder: RegistryOps<Tag>, codec: Codec<T>, crossinline action: (T) -> Unit) {
    val result = codec.decode(encoder, this).result()
    if(result.isPresent) {
        action(result.get().first)
    }
}*/
