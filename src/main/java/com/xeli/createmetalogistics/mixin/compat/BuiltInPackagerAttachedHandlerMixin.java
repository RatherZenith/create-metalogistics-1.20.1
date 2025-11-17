package com.xeli.createmetalogistics.mixin.compat;

import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.xeli.createmetalogistics.content.ticketcrate.InventoryHasCustomAvailableItems;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.zznty.create_factory_abstractions.generic.impl.BuiltInPackagerAttachedHandler;
import ru.zznty.create_factory_abstractions.generic.support.GenericInventorySummary;

// formerly PackagerBlockEntityMixin
// GenericPackagerBlockEntityMixin from CFL will be mixin with PackagerBlockEntity at priority 1000,
// we don't want to continue mixin into that, so we can use BuiltInPackagerAttachedHandler instead

// (also note that this is a mixin into an unstable api, which can cause severe issues later on, or if there
//  are any other mixins into the same method ...)
@Mixin(value = BuiltInPackagerAttachedHandler.class)
public class BuiltInPackagerAttachedHandlerMixin {
    @Shadow @Final private PackagerBlockEntity packagerBE;

    // WIP:
    // Let Packager link treat all entries of a ticket crate like a bottomless item handler (see creative crate)
    @Inject(
            method = "collectAvailable",
            at = @At(
                    value = "INVOKE_ASSIGN",
                    target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/inventory/InvManipulationBehaviour;getInventory()Ljava/lang/Object;",
                    ordinal = 1
            ),
            cancellable = true
    )
    public void collectAvailable(
            GenericInventorySummary summary, CallbackInfo CIR
    ) {
        IItemHandler targetInv = packagerBE.targetInventory.getInventory();
        if (targetInv instanceof InventoryHasCustomAvailableItems iInv) {
            iInv.transferAvailableItems(summary.asSummary());
            CIR.cancel();
        }
    }
}

