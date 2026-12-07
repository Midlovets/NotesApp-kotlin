package com.example.notesapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GoldBrush = Brush.horizontalGradient(listOf(GoldStart, GoldEnd))

@Composable
fun NotesAppLogo(fontSize: androidx.compose.ui.unit.TextUnit = 26.sp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Notes",
            style = TextStyle(brush = GoldBrush, fontWeight = FontWeight.Bold, fontSize = fontSize)
        )
        Text(
            text = "App",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize
        )
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(GoldBrush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.invoke()
        Text(text = text, color = TextDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun PillOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Transparent)
            .border(BorderStroke(1.5.dp, TextGold), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = text, color = TextGold, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

/** Text field color scheme matching the original gold-on-dark inputs. */
@Composable
fun goldFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    focusedLabelColor = TextGold,
    unfocusedLabelColor = TextGold.copy(alpha = 0.7f),
    focusedBorderColor = TextGold,
    unfocusedBorderColor = TextGold.copy(alpha = 0.4f),
    cursorColor = TextGold,
    focusedPlaceholderColor = TextGold.copy(alpha = 0.6f),
    unfocusedPlaceholderColor = TextGold.copy(alpha = 0.5f)
)

@Composable
fun NoteTagChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = "#$text",
        color = TextDark,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(GoldBrush)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}
