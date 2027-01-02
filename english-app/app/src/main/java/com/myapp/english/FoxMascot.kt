package com.myapp.english

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

@Composable
fun FoxMascot(
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    Image(
        painter = painterResource(id = R.drawable.fox_mascot_3d),
        contentDescription = "Иллюстрированный зимний лисёнок English Quest",
        modifier = modifier,
        contentScale = contentScale
    )
}
