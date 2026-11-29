package net.bi4vmr.study

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import net.bi4vmr.study.component.WindowDemos

/**
 * 应用程序入口。
 *
 * 调试命令：
 *
 * `./gradlew :M07_GUI:C01_CMP:S02_Desktop:run --console=plain`
 */
fun main() = application {
    Window(
        title = "Compose Desktop 示例",
        onCloseRequest = ::exitApplication
    ) {
        var windowDemosShowState: Boolean by remember { mutableStateOf(false) }

        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Text("Hello, Compose Desktop!")

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { windowDemosShowState = true }
            ) { Text("示例：Window") }
        }


        if (windowDemosShowState) {
            WindowDemos { windowDemosShowState = false }
        }
    }
}
