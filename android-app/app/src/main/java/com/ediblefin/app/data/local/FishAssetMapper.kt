package com.ediblefin.app.data.local

import android.annotation.SuppressLint
import android.content.Context
import androidx.annotation.DrawableRes

/**
 * Resolves Firestore/JSON image_asset keys (e.g. "fish_bangus") to bundled res/drawable/fish_*.webp IDs.
 * Returns null cleanly before Phase 1 reference photos are added so UI renders a graceful placeholder.
 */
object FishAssetMapper {
    @SuppressLint("DiscouragedApi")
    @DrawableRes
    fun resolveDrawableOrNull(context: Context, imageAssetName: String): Int? {
        if (imageAssetName.isBlank()) return null
        val resId = context.resources.getIdentifier(imageAssetName, "drawable", context.packageName)
        return resId.takeIf { it != 0 }
    }
}
