package net.bi4vmr.androidtoolkit.ui.about

import androidx.compose.foundation.layout.Box
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import net.bi4vmr.androidtoolkit.ui.GlobalStateManager


@Composable
fun AboutPage() {
    Box(contentAlignment = Alignment.Center) {
        Text("关于")
    }
}
