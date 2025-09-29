package com.xeli.createmetalogistics.screen

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.screen.custom.CompilerMenu
import com.xeli.createmetalogistics.screen.custom.ExpansionModuleMenu
import com.xeli.createmetalogistics.screen.custom.ReaderMenu
import com.xeli.createmetalogistics.screen.custom.TicketCrateMenu
import net.minecraft.core.registries.Registries
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension
import net.neoforged.neoforge.network.IContainerFactory
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModMenuTypes {
    val MENUS: DeferredRegister<MenuType<*>> = DeferredRegister.create(Registries.MENU, LogisticsMod.MODID)

    val COMPILER_MENU = registerMenuType("compiler_menu", ::CompilerMenu)
    val EXPANSION_MODULE_MENU = registerMenuType("expansion_module_menu", ::ExpansionModuleMenu)
    val READER_MENU = registerMenuType("reader_menu", ::ReaderMenu)
    val TICKET_CRATE_MENU = registerMenuType("ticket_crate_menu", ::TicketCrateMenu)

    private fun <T : AbstractContainerMenu> registerMenuType(
        name: String,
        factory: IContainerFactory<T>
    ): DeferredHolder<MenuType<*>, MenuType<T>> {
        return MENUS.register(name, Supplier { IMenuTypeExtension.create(factory) })
    }

    fun register(eventBus: IEventBus) {
        MENUS.register(eventBus)
    }
}