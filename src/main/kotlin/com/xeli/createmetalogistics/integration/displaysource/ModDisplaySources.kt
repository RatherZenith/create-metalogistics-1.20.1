package com.xeli.createmetalogistics.integration.displaysource

import com.simibubi.create.api.behaviour.display.DisplaySource
import com.simibubi.create.api.registry.CreateRegistries
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock
import com.xeli.createmetalogistics.LogisticsMod
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.RegistryObject

object ModDisplaySources {
    val DISPLAY_SOURCES: DeferredRegister<DisplaySource> =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, LogisticsMod.MODID)

    val TICKET_ADDRESS: RegistryObject<TicketAddressDisplaySource> =
        DISPLAY_SOURCES.register("read_ticket_address", ::TicketAddressDisplaySource)
        .also {
            registerToSmartObserver(it)
        }
    val TICKET_COUNT_ITEMS: RegistryObject<TicketCountItemsDisplaySource> =
        DISPLAY_SOURCES.register("count_items_in_tickets", ::TicketCountItemsDisplaySource)
        .also {
            registerToSmartObserver(it)
        }
    val TICKET_LIST_ITEMS: RegistryObject<TicketListItemsDisplaySource> =
        DISPLAY_SOURCES.register("list_items_in_tickets", ::TicketListItemsDisplaySource)
            .also {
                registerToSmartObserver(it)
            }

    private fun registerToSmartObserver(source: RegistryObject<out DisplaySource>) {
        // probably doing it completely wrong
        DisplaySource.BY_BLOCK.addProvider {
            if (it is SmartObserverBlock) {
                return@addProvider source.get()
            }
            return@addProvider null
        }
    }

    fun register(eventBus: IEventBus) {
        DISPLAY_SOURCES.register(eventBus)
    }
}
