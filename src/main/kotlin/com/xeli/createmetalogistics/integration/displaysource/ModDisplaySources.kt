package com.xeli.createmetalogistics.integration.displaysource

import com.simibubi.create.AllBlocks
import com.simibubi.create.api.behaviour.display.DisplaySource
import com.simibubi.create.api.registry.CreateBuiltInRegistries
import com.simibubi.create.api.registry.CreateRegistries
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock
import com.xeli.createmetalogistics.LogisticsMod
import net.minecraft.world.level.block.Block
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModDisplaySources {
    val DISPLAY_SOURCES: DeferredRegister<DisplaySource> =
        DeferredRegister.create(CreateBuiltInRegistries.DISPLAY_SOURCE, LogisticsMod.MODID)

    val TICKET_ADDRESS: DeferredHolder<DisplaySource, TicketAddressDisplaySource> =
        DISPLAY_SOURCES.register("read_ticket_address", ::TicketAddressDisplaySource)
        .also {
            registerToSmartObserver(it)
        }
    val TICKET_COUNT_ITEMS: DeferredHolder<DisplaySource, TicketCountItemsDisplaySource> =
        DISPLAY_SOURCES.register("count_items_in_tickets", ::TicketCountItemsDisplaySource)
        .also {
            registerToSmartObserver(it)
        }
    val TICKET_LIST_ITEMS: DeferredHolder<DisplaySource, TicketListItemsDisplaySource> =
        DISPLAY_SOURCES.register("list_items_in_tickets", ::TicketListItemsDisplaySource)
            .also {
                registerToSmartObserver(it)
            }

    private fun registerToSmartObserver(source: DeferredHolder<DisplaySource, out DisplaySource>) {
        // probably doing it completely wrong
        DisplaySource.BY_BLOCK.addProvider {
            if(it is SmartObserverBlock) {
                return@addProvider source.get()
            }
            return@addProvider null
        }
    }

    fun register(eventBus: IEventBus) {
        DISPLAY_SOURCES.register(eventBus)
    }
}