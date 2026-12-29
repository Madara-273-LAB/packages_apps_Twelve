/*
 * SPDX-FileCopyrightText: Project Matrixx
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.twelve.ui.coil

import android.graphics.Bitmap
import androidx.core.graphics.scale
import coil3.size.Size
import coil3.transform.Transformation

/**
 * Shrinks a cover and blurs it once. Stretched over the screen it makes a soft backdrop that costs
 * no more to draw than any other image.
 */
object BackdropTransformation : Transformation() {
    private const val EDGE_PX = 64
    private const val RADIUS_PX = 5
    private const val PASSES = 3

    override val cacheKey = "backdrop-$EDGE_PX-$RADIUS_PX-$PASSES"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val readable = when (input.config) {
            Bitmap.Config.ARGB_8888 -> input
            else -> input.copy(Bitmap.Config.ARGB_8888, false)
        }
        val small = readable.scale(EDGE_PX, EDGE_PX)

        var source = IntArray(EDGE_PX * EDGE_PX)
        var target = IntArray(EDGE_PX * EDGE_PX)
        small.getPixels(source, 0, EDGE_PX, 0, 0, EDGE_PX, EDGE_PX)

        // Every call blurs the rows and swaps rows with columns, so two calls cover both axes
        repeat(PASSES * 2) {
            blurRowsAndTranspose(source, target)
            source = target.also { target = source }
        }

        return Bitmap.createBitmap(source, EDGE_PX, EDGE_PX, Bitmap.Config.ARGB_8888)
    }

    private fun blurRowsAndTranspose(source: IntArray, target: IntArray) {
        val count = RADIUS_PX * 2 + 1
        for (y in 0 until EDGE_PX) {
            for (x in 0 until EDGE_PX) {
                var red = 0
                var green = 0
                var blue = 0
                for (offset in -RADIUS_PX..RADIUS_PX) {
                    val pixel = source[y * EDGE_PX + (x + offset).coerceIn(0, EDGE_PX - 1)]
                    red += pixel shr 16 and 0xff
                    green += pixel shr 8 and 0xff
                    blue += pixel and 0xff
                }
                target[x * EDGE_PX + y] = (0xff shl 24) or
                        (red / count shl 16) or (green / count shl 8) or (blue / count)
            }
        }
    }
}
