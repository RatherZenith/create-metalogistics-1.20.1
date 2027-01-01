package com.xeli.createmetalogistics.content.compiler

fun StockManifestCompilerBlockEntity.removeModule(be: CompilerExpansionModuleBlockEntity) {
    this.connectedModules.remove(be.blockPos)
}