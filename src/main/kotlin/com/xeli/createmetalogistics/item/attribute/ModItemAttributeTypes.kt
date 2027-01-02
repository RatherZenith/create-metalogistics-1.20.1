package com.xeli.createmetalogistics.item.attribute

import com.simibubi.create.api.registry.CreateRegistries
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType
import com.xeli.createmetalogistics.LogisticsMod
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier

// Adds support for filtering with these criteria through Create's attribute filters (etc.)
object ModItemAttributeTypes {
    val ITEM_ATTRIBUTE_TYPES: DeferredRegister<ItemAttributeType> =
        DeferredRegister.create(CreateRegistries.ITEM_ATTRIBUTE_TYPE, LogisticsMod.MODID)

    val ORIGIN_NETWORK: RegistryObject<ItemAttributeType> = register("origin_network", OriginNetworkAttribute.Type)
    val OWNER_ID: RegistryObject<ItemAttributeType> = register("network_owner_id", NetworkOwnerAttribute.Type)
    val FORWARDING_ADDRESS: RegistryObject<ItemAttributeType> = register("forwarding_address", ForwardingAddressAttribute.Type)

    private fun register(id: String, type: ItemAttributeType): RegistryObject<ItemAttributeType> {
        return ITEM_ATTRIBUTE_TYPES.register(
            id, Supplier {
                type
            }
        )
    }

    fun register(eventBus: IEventBus) {
        ITEM_ATTRIBUTE_TYPES.register(eventBus)
    }
}
