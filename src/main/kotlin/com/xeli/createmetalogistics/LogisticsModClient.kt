package com.xeli.createmetalogistics

import com.xeli.createmetalogistics.item.ModItems
import com.xeli.createmetalogistics.item.TicketItemDecorator
import com.xeli.createmetalogistics.screen.ModMenuTypes
import com.xeli.createmetalogistics.screen.custom.*
import net.minecraft.client.gui.screens.MenuScreens
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Inventory
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.client.event.RegisterItemDecorationsEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent

@OnlyIn(Dist.CLIENT)
object LogisticsModClient {
    @SubscribeEvent
    fun clientSetup(event: FMLClientSetupEvent) {
        event.enqueueWork {
            MenuScreens.register(ModMenuTypes.COMPILER_MENU.get()) { menu: CompilerMenu, inv: Inventory, title: Component ->
                CompilerScreen(menu, inv, title)
            }
            MenuScreens.register(ModMenuTypes.EXPANSION_MODULE_MENU.get()) { menu: ExpansionModuleMenu, inv: Inventory, title: Component ->
                ExpansionModuleScreen(menu, inv, title)
            }
            MenuScreens.register(ModMenuTypes.READER_MENU.get()) { menu: ReaderMenu, inv: Inventory, title: Component ->
                ReaderScreen(menu, inv, title)
            }
            MenuScreens.register(ModMenuTypes.TICKET_CRATE_MENU.get()) { menu: TicketCrateMenu, inv: Inventory, title: Component ->
                TicketCrateScreen(menu, inv, title)
            }
            MenuScreens.register(ModMenuTypes.FILTER_REQUESTER_MENU.get()) { menu: FilterRequesterMenu, inv: Inventory, title: Component ->
                FilterRequesterScreen(menu, inv, title)
            }
        }
    }

    @SubscribeEvent
    fun registerItemDecorations(event: RegisterItemDecorationsEvent) {
        event.register(ModItems.ticketItem.get(), TicketItemDecorator())
    }
}
