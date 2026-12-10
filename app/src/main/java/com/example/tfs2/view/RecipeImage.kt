package com.example.tfs2.view

import android.widget.ImageView
import androidx.core.view.isVisible
import com.squareup.picasso.Picasso

internal fun ImageView.loadRecipeImage(imageUrl: String?) {
    val url = imageUrl?.trim()?.takeIf { it.isNotEmpty() }
    isVisible = url != null
    Picasso.get().load(url).into(this)
}
