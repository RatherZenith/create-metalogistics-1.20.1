package com.xeli.createmetalogistics.content.compiler

import com.xeli.createmetalogistics.MyConfig

fun StockManifestCompilerBlockEntity.attachModule(be: CompilerExpansionModuleBlockEntity) {
    if (this.connectedModules.size < MyConfig.expansionModuleMaxCount && (be.blockPos !in this.connectedModules)) {
        this.connectedModules.add(be.blockPos)
    }
}