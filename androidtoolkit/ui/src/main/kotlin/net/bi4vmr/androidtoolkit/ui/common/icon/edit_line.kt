package net.bi4vmr.androidtoolkit.ui.common.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val edit_line: ImageVector
  get() {
    if (_edit_line != null) {
      return _edit_line!!
    }
    _edit_line =
      ImageVector.Builder(
          name = "edit_line",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.NonZero,
          ) {
            moveTo(10.05f, 21f)
            lineToRelative(2f, -2f)
            horizontalLineTo(22f)
            verticalLineToRelative(2f)
            horizontalLineTo(10.05f)
            close()
            moveTo(5f, 19f)
            horizontalLineTo(6.43f)
            lineTo(16.2f, 9.23f)
            lineTo(14.78f, 7.8f)
            lineTo(5f, 17.58f)
            verticalLineTo(19f)
            close()
            moveTo(3f, 21f)
            verticalLineTo(16.75f)
            lineTo(16.2f, 3.57f)
            quadTo(16.48f, 3.3f, 16.85f, 3.15f)
            reflectiveQuadTo(17.63f, 3f)
            quadToRelative(0.4f, 0f, 0.76f, 0.16f)
            reflectiveQuadTo(19.05f, 3.6f)
            lineTo(20.43f, 5f)
            quadToRelative(0.28f, 0.3f, 0.43f, 0.66f)
            reflectiveQuadTo(21f, 6.4f)
            quadToRelative(0f, 0.4f, -0.14f, 0.76f)
            reflectiveQuadTo(20.43f, 7.82f)
            lineTo(7.25f, 21f)
            horizontalLineTo(3f)
            close()
            moveTo(19f, 6.4f)
            lineTo(17.6f, 5f)
            lineTo(19f, 6.4f)
            close()
            moveTo(15.48f, 8.52f)
            lineTo(14.78f, 7.8f)
            lineTo(16.2f, 9.23f)
            lineTo(15.48f, 8.52f)
            close()
          }
        }
        .build()
    return _edit_line!!
  }

private var _edit_line: ImageVector? = null
