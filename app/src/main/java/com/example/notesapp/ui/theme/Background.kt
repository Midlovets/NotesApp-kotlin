package com.example.notesapp.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.notesapp.R

/**
 * Recreates the original web app's look: a dimmed full-bleed background image
 * on a near-black backdrop (see body { background: url(figure.png) ... } in the
 * original CSS), with all screen content drawn on top.
 */
@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    Box(modifier = Modifier
        .fillMaxSize()
        .background(DarkBg)
    ) {
        Image(
            painter = painterResource(id = R.drawable.figure),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.35f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg.copy(alpha = 0.55f))
        )
        content()
    }
}
