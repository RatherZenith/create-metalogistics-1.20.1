package com.xeli.createmetalogistics.integration

// Package editor/regex code adapted from Create: Additional Logistics
/*
MIT License

Copyright (c) 2025 Khloe Leclair

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
 */

import com.simibubi.create.AllDataComponents
import com.simibubi.create.content.equipment.clipboard.ClipboardBlockEntity
import com.xeli.createmetalogistics.LogisticsMod
import dev.khloeleclair.create.additionallogistics.common.Config as CALConfig
import dev.khloeleclair.create.additionallogistics.common.PatternReplacement
import net.createmod.catnip.data.Iterate
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.SignBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.AttachFace
import java.util.*
import java.util.regex.PatternSyntaxException


class CreateAdditionalLogisticsRegex {
    class ReplacementSettings {
        val maxStarHeight = CALConfig.Common.maxStarHeight.get()
        val maxRepetitions = CALConfig.Common.maxRepetitions.get()
        val allowBackrefs = CALConfig.Common.allowBackrefs.get()
    }
    // Based on logic in
    // dev.khloeleclair.create.additionallogistics.common.content.logistics.packageEditor

    // Dependent on state of signs and clipboards around the given block
    // If a regex cannot be parsed, replace String with [INVALID PATTERN]
    fun BlockEntity.replaceString(string: String): String {
        val replacements = Direction.entries.map {
            this@replaceString.getSignOrClipboard(it)
        }
        if(replacements.all {it.first.isEmpty && it.second.isEmpty}) return string
        val firstReplacement = replacements.firstOrNull {
            it.first.isPresent && it.second.isEmpty
        } ?: return "[INVALID PATTERN]"

        val replacementList = firstReplacement.first.get()
        var address = string
        for(replacement in replacementList) {
            val pair = replacement.replace(address)
            val nextAddress = pair.first
            val shouldStop = pair.second

            address = nextAddress
            if(replacement.stop && shouldStop) {
                break
            }
        }
        return address
    }

    fun SignBlockEntity.getPatternReplacements(): Pair<Optional<List<PatternReplacement>>, Optional<PatternSyntaxException>> {
        val list = mutableListOf<PatternReplacement>()
        for (front in Iterate.trueAndFalse) {
            val text = getText(front)
            var address = ""

            val messagesAsRegex = text.getMessages(false)
                .toList()
                .chunked(2)
            for(chunk in messagesAsRegex) {
                val regex = chunk[0].string
                val replacement = chunk.getOrNull(1)?.string ?: ""
                if(regex.isNotEmpty()) {
                    val pattern = try {
                        PatternReplacement.of(regex, replacement)
                    } catch (e: PatternSyntaxException) {
                        return Pair(Optional.empty(), Optional.of(e))
                    }

                    list.add(pattern)
                }
            }
        }
        return Pair(Optional.of(list), Optional.empty())
    }
    fun ClipboardBlockEntity.getPatternReplacements(): Pair<Optional<List<PatternReplacement>>, Optional<PatternSyntaxException>> {
        val data = components().get(AllDataComponents.CLIPBOARD_CONTENT)
        val pages = data?.pages
        val list: MutableList<PatternReplacement> = ArrayList()
        if (pages != null) {
            for (page in pages) {
                if (page != null && page.isNotEmpty()) {
                    val entriesPaired = page
                        .chunked(2)
                    for(entries in entriesPaired) {
                        val regexEntry = entries.getOrNull(0) ?: continue
                        val replacementEntry = entries.getOrNull(1)

                        val regex = regexEntry.text.string
                        val replacement = replacementEntry?.text?.string ?: ""
                        val insensitive = regexEntry.checked
                        val stop = replacementEntry?.checked ?: false

                        if(regex.isNotEmpty()) {
                            val pattern = try {
                                PatternReplacement.of(regex, replacement, stop, insensitive)
                            } catch (e: PatternSyntaxException) {
                                return Pair(Optional.empty(), Optional.of(e))
                            }
                            list.add(pattern)
                        }
                    }
                }
            }
        }

        return Pair(Optional.of(list), Optional.empty())
    }

    fun BlockEntity.getSignOrClipboard(direction: Direction): Pair<Optional<List<PatternReplacement>>, Optional<PatternSyntaxException>> {
        val pos = blockPos.relative(direction)
        val blockEntity = level!!.getBlockEntity(pos)
        when {
            blockEntity is SignBlockEntity -> {
                return blockEntity.getPatternReplacements()
            }
            blockEntity is ClipboardBlockEntity && isSignOrClipboardAttached(blockEntity.blockState, pos) -> {
                return blockEntity.getPatternReplacements()
            }
            else -> return Optional.empty<List<PatternReplacement>>() to Optional.empty<PatternSyntaxException>()
        }
    }

    fun BlockEntity.isSignOrClipboardAttached(state: BlockState, pos: BlockPos): Boolean {
        if (state.hasProperty(FaceAttachedHorizontalDirectionalBlock.FACE)) {
            val face = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE)
            if (face == AttachFace.CEILING) return pos.relative(Direction.UP) == blockPos
            if (face == AttachFace.FLOOR) return pos.relative(Direction.DOWN) == blockPos
        }

        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            val opposite = state.getValue(HorizontalDirectionalBlock.FACING).opposite
            return pos.relative(opposite) == blockPos
        }

        // shrug
        return true
    }

}