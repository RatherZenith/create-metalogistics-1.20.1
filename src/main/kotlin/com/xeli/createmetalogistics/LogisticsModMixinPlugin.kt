package com.xeli.createmetalogistics

import com.google.common.collect.ImmutableMap
import net.neoforged.fml.ModList
import net.neoforged.fml.loading.LoadingModList
import org.objectweb.asm.tree.ClassNode
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import org.spongepowered.asm.mixin.extensibility.IMixinInfo
import java.util.function.Supplier

class LogisticsModMixinPlugin: IMixinConfigPlugin {
    private val TRUE = Supplier {true}
    private inline fun isModLoaded(modId: String) = Supplier {
        LoadingModList.get().getModFileById(modId) != null
    }
    private inline fun isModUnloaded(modId: String) = Supplier {
        LoadingModList.get().getModFileById(modId) == null
    }

    private val CONDITIONS: Map<String, Supplier<Boolean>>
    = ImmutableMap.of(
        // Disable PackagerBlockEntityMixin when CFL is loaded, otherwise
        // pretend BuiltInPackagerAttachedHandler will not be used when CFL is not loaded
        // (although we can still try to use the mixin for BuiltInPackagerAttachedHandler)
        "com.xeli.createmetalogistics.mixin.PackagerBlockEntityMixin", isModUnloaded("create_factory_logistics"),
        "com.xeli.createmetalogistics.mixin.compat.ProductionOrderManagerMixin", isModLoaded("createfactorycontroller")
    )

    override fun onLoad(mixinPackage: String?) {

    }

    override fun getRefMapperConfig(): String? {
        return null
    }

    override fun shouldApplyMixin(targetClassName: String?, mixinClassName: String?): Boolean {
        return CONDITIONS.getOrDefault(mixinClassName, TRUE).get()
    }

    override fun acceptTargets(myTargets: MutableSet<String>?, otherTargets: MutableSet<String>?) {

    }

    override fun getMixins(): MutableList<String>? = null

    override fun preApply(
        targetClassName: String?,
        targetClass: ClassNode?,
        mixinClassName: String?,
        mixinInfo: IMixinInfo?
    ) {

    }

    override fun postApply(
        targetClassName: String?,
        targetClass: ClassNode?,
        mixinClassName: String?,
        mixinInfo: IMixinInfo?
    ) {

    }

}