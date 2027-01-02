package com.xeli.createmetalogistics.screen

import com.xeli.createmetalogistics.LogisticsMod
import com.xeli.createmetalogistics.screen.custom.*
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraftforge.common.extensions.IForgeMenuType
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.network.IContainerFactory
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import java.util.function.Supplier

object ModMenuTypes {
    val MENUS: DeferredRegister<MenuType<*>> = DeferredRegister.create(ForgeRegistries.MENU_TYPES, LogisticsMod.MODID)

    val COMPILER_MENU = registerMenuType("compiler_menu", ::CompilerMenu)
    val EXPANSION_MODULE_MENU = registerMenuType("expansion_module_menu", ::ExpansionModuleMenu)
    val READER_MENU = registerMenuType("reader_menu", ::ReaderMenu)
    val TICKET_CRATE_MENU = registerMenuType("ticket_crate_menu", ::TicketCrateMenu)
    val FILTER_REQUESTER_MENU = registerMenuType("filter_requester_menu", ::FilterRequesterMenu)

    private fun <T : AbstractContainerMenu> registerMenuType(
        name: String,
        factory: IContainerFactory<T>
    ): RegistryObject<MenuType<T>> {
        return MENUS.register(name, Supplier { IForgeMenuType.create(factory) })
    }

    fun register(eventBus: IEventBus) {
        MENUS.register(eventBus)
    }
}
