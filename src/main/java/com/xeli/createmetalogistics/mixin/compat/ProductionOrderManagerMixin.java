package com.xeli.createmetalogistics.mixin.compat;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.logistics.BigItemStack;
import com.xeli.createmetalogistics.content.reader.StockManifestReaderBlockEntity;
import io.github.nbcss.createfactorycontroller.content.production.ProductionOrderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Mixin(ProductionOrderManager.class)
public class ProductionOrderManagerMixin {
    @Definition(id = "isPattern", method = "Lio/github/nbcss/createfactorycontroller/content/item/ProductionPatternItem;isPattern(Lnet/minecraft/world/item/ItemStack;)Z")
    @Definition(id = "b", local = @Local(type = BigItemStack.class))
    @Definition(id = "stack", field = "Lcom/simibubi/create/content/logistics/BigItemStack;stack:Lnet/minecraft/world/item/ItemStack;")
    @Expression("isPattern(b.stack)")
    @ModifyExpressionValue(
            method = "interceptProductionOrder",
            at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private static boolean myHandler(
            boolean original,
            @Local(name = "b") BigItemStack b,
            @Local(argsOnly = true) UUID network
    ) {
        return original && !StockManifestReaderBlockEntity.Companion.patternIsInManifestReader(b, network);
        // See: Issue https://gitlab.com/xeli-cloud/create-meta-logistics/-/work_items/5
        // Fix:

        // When CreateFactoryController is installed and an order is handled through ProductionOrderManager,

        // Treat patterns (Production Orders) as normal items rather than patterns to be used in a production order
        // if they exist in a manifest. The intent of this "compat behaviour" is to send any Pattern that is not Actually available
        // in the current network (provided by a Factory Controller) but is available in a remote network (provided by meta
        //  logistics reader block) into a ticket (which will later be processed
        //  as a production order, provided that there's a working Create Factory Controller downstream in the
        //  compiler's network)
        // (If they exist in a manifest, they will also typically be infinite because the source
        //  (a production order in a stock network downstream) tends to be infinite already;
        //  and if they are infinite then you can send the entirety of the order to a single stock manifest
        //  safely (?).)
    }
}
