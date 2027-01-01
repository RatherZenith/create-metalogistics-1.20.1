package com.xeli.createmetalogistics.mixin;

import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.xeli.createmetalogistics.LogisticsMod;
import com.xeli.createmetalogistics.content.reader.StockManifestReaderBlockEntity;
import net.createmod.catnip.data.Pair;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LogisticallyLinkedBehaviour.class)
public abstract class LogisticallyLinkedBehaviourMixin {
    // Allow inventory summaries to see manifests inside the stock manifest reader
    @Inject(method = "getSummary", at = @At(value="TAIL"), cancellable = true)
    public void getSummary(@Nullable IdentifiedInventory ignoredHandler, CallbackInfoReturnable<InventorySummary> CIR) {
        @SuppressWarnings("DataFlowIssue")
        LogisticallyLinkedBehaviour behaviour = (LogisticallyLinkedBehaviour) (Object) this;
        if(behaviour.blockEntity instanceof StockManifestReaderBlockEntity be) {
            CIR.setReturnValue(be.getManifestSummary());
        }
    }

    // Create a fake packager from StockManifestReaderBlockEntities on the network and use it to accept item requests
    // (this is also an ACTUAL placeholder for a packager that can "pull" items from the stock manifest reader.)
    @Inject(method = "processRequest", at = @At(value="TAIL"), cancellable = true)
    public void processRequest(ItemStack stack, int amount, String address,
                               int linkIndex, MutableBoolean finalLink, int orderId, @javax.annotation.Nullable PackageOrderWithCrafts context,
                               @javax.annotation.Nullable IdentifiedInventory ignoredHandler,
                               CallbackInfoReturnable<Pair<PackagerBlockEntity, PackagingRequest>> CIR) {
        // @SuppressWarnings("DataFlowIssue")
        LogisticallyLinkedBehaviour behaviour = (LogisticallyLinkedBehaviour) (Object) this;
        // LogisticsMod.Companion.getLOGGER().info("Processing a request on network for {}", stack.toString());
        if(behaviour.blockEntity instanceof StockManifestReaderBlockEntity be) {
            // LogisticsMod.Companion.getLOGGER().info("Sending request to block entity {}", be.toString());
            CIR.setReturnValue(be.processRequest(stack, amount, address, linkIndex, finalLink, orderId, context, ignoredHandler));
        }
    }
}
