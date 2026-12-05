package com.wardrobefit.app.presentation.home_closet.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import coil.compose.AsyncImage

data class EquippedAvatarState(
    val bodyBaseUrl: String,
    val shoesUrl: String? = null,
    val bottomUrl: String? = null,
    val topUrl: String? = null,
    val outerwearUrl: String? = null,
    val headFaceUrl: String,
    val accessoryUrl: String? = null
)

/**
 * يعرض الشخصية الكاملة مع تركيب طبقات الملابس المختارة فوق بعضها بانتقالات Material 3 Expressive.
 */
@Composable
fun AvatarLayerComposer(
    state: EquippedAvatarState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight(0.88f)
            .aspectRatio(0.55f),
        contentAlignment = Alignment.Center
    ) {
        // الطبقة 0: الجسم الأساسي
        AsyncImage(model = state.bodyBaseUrl, contentDescription = "Avatar Body")

        // الطبقة 1: الحذاء
        AnimatedLayerImage(url = state.shoesUrl, label = "shoes")

        // الطبقة 2: السروال / التنورة
        AnimatedLayerImage(url = state.bottomUrl, label = "bottom")

        // الطبقة 3: القميص / الفستان
        AnimatedLayerImage(url = state.topUrl, label = "top")

        // الطبقة 4: الجاكيت / المعطف
        AnimatedLayerImage(url = state.outerwearUrl, label = "outerwear")

        // الطبقة 5: الرأس والوجه
        AsyncImage(model = state.headFaceUrl, contentDescription = "Avatar Head")

        // الطبقة 6: القبعة / النظارات
        AnimatedLayerImage(url = state.accessoryUrl, label = "accessory")
    }
}

@Composable
private fun AnimatedLayerImage(url: String?, label: String) {
    AnimatedContent(
        targetState = url,
        transitionSpec = {
            (fadeIn(spring(dampingRatio = 0.7f)) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut()
        },
        label = label
    ) { targetUrl ->
        if (targetUrl != null) {
            AsyncImage(model = targetUrl, contentDescription = label)
        }
    }
}
