package com.xeli.createmetalogistics.component

import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier
import java.util.function.UnaryOperator


object ModDataComponents {
    val DATA_COMPONENT_TYPES: DeferredRegister.DataComponents = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, LogisticsMod.MODID)

    val MANIFEST = register("manifest") { builder ->
        builder.persistent(ManifestData.CODEC)
    }
    val TICKET = register("ticket") { builder ->
        builder.persistent(TicketData.CODEC)
    }

    val CONNECTED = register("connected") { builder ->
        builder.persistent(ConnectedData.CODEC)
    }


    private fun <T> register(
        name: String,
        builderOperator: UnaryOperator<DataComponentType.Builder<T>>
    ): DeferredHolder<DataComponentType<*>, DataComponentType<T>> {
        return DATA_COMPONENT_TYPES.register(
            name,
            Supplier { builderOperator.apply(DataComponentType.builder()).build() })
    }

    fun register(eventBus: IEventBus) {
        DATA_COMPONENT_TYPES.register(eventBus)
    }
}