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
// currently unused (see InventoryHasCustomAvailableItems and GenericInventorySummaryProvider)

@Mixin(value = BuiltInPackagerAttachedHandler.class)
public class BuiltInPackagerAttachedHandlerMixin {
    @Shadow @Final private PackagerBlockEntity packagerBE;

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

