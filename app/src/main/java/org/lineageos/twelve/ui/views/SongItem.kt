/*
 * SPDX-FileCopyrightText: Project Matrixx
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.twelve.ui.views

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.AttrRes
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import org.lineageos.twelve.R
import org.lineageos.twelve.ext.loadThumbnail
import org.lineageos.twelve.ext.toPx
import org.lineageos.twelve.models.Audio
import org.lineageos.twelve.utils.TimestampFormatter

/**
 * A song shown as a card with its cover, length and favorite button.
 */
class SongItem @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @AttrRes defStyleAttr: Int = com.google.android.material.R.attr.materialCardViewStyle,
) : MaterialCardView(context, attrs, defStyleAttr) {
    private val durationTextView by lazy { findViewById<TextView>(R.id.durationTextView) }
    private val favoriteMaterialButton by lazy { findViewById<MaterialButton>(R.id.favoriteMaterialButton) }
    private val subtitleTextView by lazy { findViewById<TextView>(R.id.subtitleTextView) }
    private val thumbnailImageView by lazy { findViewById<ImageView>(R.id.thumbnailImageView) }
    private val titleTextView by lazy { findViewById<TextView>(R.id.titleTextView) }

    init {
        layoutParams = MarginLayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply {
            bottomMargin = toPx(6)
        }

        cardElevation = 0f
        radius = toPx(20).toFloat()
        strokeWidth = 0

        inflate(context, R.layout.song_item, this)
    }

    fun setOnFavoriteClickListener(listener: OnClickListener?) =
        favoriteMaterialButton.setOnClickListener(listener)

    fun setItem(audio: Audio, isCurrent: Boolean) {
        titleTextView.text = audio.title ?: context.getString(R.string.audio_unknown)
        titleTextView.isActivated = isCurrent
        setCardBackgroundColor(
            context.getColorStateList(R.color.song_item_background).run {
                getColorForState(
                    when (isCurrent) {
                        true -> intArrayOf(android.R.attr.state_activated)
                        false -> intArrayOf()
                    },
                    defaultColor,
                )
            }
        )

        subtitleTextView.text = listOfNotNull(
            audio.artistName ?: context.getString(R.string.artist_unknown),
            audio.albumTitle,
        ).joinToString(" • ")
        durationTextView.text = audio.durationMs?.let {
            TimestampFormatter.formatTimestampMillis(it)
        }

        favoriteMaterialButton.setIconResource(
            when (audio.isFavorite) {
                true -> R.drawable.ic_heart_filled
                false -> R.drawable.ic_heart_unfilled
            }
        )
        favoriteMaterialButton.contentDescription = context.getString(
            when (audio.isFavorite) {
                true -> R.string.remove_from_favorites
                false -> R.string.add_to_favorites
            }
        )

        thumbnailImageView.loadThumbnail(audio.thumbnail, placeholder = R.drawable.ic_music_note)
    }
}
