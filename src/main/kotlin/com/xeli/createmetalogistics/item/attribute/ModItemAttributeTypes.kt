package com.xeli.createmetalogistics.item.attribute

import com.simibubi.create.api.registry.CreateBuiltInRegistries
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType
import com.xeli.createmetalogistics.LogisticsMod
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

// Adds support for filtering with these criteria through Create's attribute filters (etc.)
object ModItemAttributeTypes {
    val ITEM_ATTRIBUTE_TYPES: DeferredRegister<ItemAttributeType> =
        DeferredRegister.create(CreateBuiltInRegistries.ITEM_ATTRIBUTE_TYPE, LogisticsMod.MODID)

    val ORIGIN_NETWORK = register("origin_network", OriginNetworkAttribute.Type)
    val OWNER_ID = register("network_owner_id", NetworkOwnerAttribute.Type)
    val FORWARDING_ADDRESS = register("forwarding_address", ForwardingAddressAttribute.Type)

    private fun register(id: String, type: ItemAttributeType):
            DeferredHolder<ItemAttributeType, ItemAttributeType> {
        /*return Registry.register(
            CreateBuiltInRegistries.ITEM_ATTRIBUTE_TYPE,
            ResourceLocation.fromNamespaceAndPath(LogisticsMod.MODID, id),
            type
        )*/
        // LogisticsMod.LOGGER.debug("Registering item attribute type ${type::class.qualifiedName}")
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