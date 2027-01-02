package com.xeli.createmetalogistics.mixin;

import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;
import com.xeli.createmetalogistics.content.ticketcrate.InventoryHasCustomAvailableItems;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(PackagerBlockEntity.class)
public class PackagerBlockEntityMixin {
    @Shadow(remap = false) private InventorySummary availableItems;

    @Shadow(remap = false) public InvManipulationBehaviour targetInventory;

    // Let Packager link treat all entries of a ticket crate like a bottomless item handler (see creative crate)
    @Inject(
        method = "getAvailableItems(Z)Lcom/simibubi/create/content/logistics/packager/InventorySummary;",
        at = @At(
            value="INVOKE",
            target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/inventory/InvManipulationBehaviour;getInventory()Ljava/lang/Object;",
            ordinal = 1,
            remap = false
        ),
        locals = LocalCapture.CAPTURE_FAILSOFT,
        cancellable = true,
        remap = false
    )
    public void getAvailableItems(
        boolean scanInputSlots,
        CallbackInfoReturnable<InventorySummary> CIR,
        InventorySummary myAvailableItems
    ) {
        IItemHandler targetInv = targetInventory.getInventory();
        if (targetInv instanceof InventoryHasCustomAvailableItems iInv) {
            iInv.transferAvailableItems(myAvailableItems);
            availableItems = myAvailableItems;
            CIR.setReturnValue(myAvailableItems);
        }
    }
}
