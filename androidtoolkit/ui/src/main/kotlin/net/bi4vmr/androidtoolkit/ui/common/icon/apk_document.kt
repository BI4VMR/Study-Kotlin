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
public val apk_document: ImageVector
  get() {
    if (_apk_document != null) {
      return _apk_document!!
    }
    _apk_document =
      ImageVector.Builder(
          name = "apk_document",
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
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(7f, 19f)
            horizontalLineTo(17f)
            quadTo(16.9f, 17.77f, 16.25f, 16.75f)
            reflectiveQuadToRelative(-1.7f, -1.63f)
            lineToRelative(0.95f, -1.7f)
            quadToRelative(0.05f, -0.1f, 0.03f, -0.22f)
            reflectiveQuadTo(15.38f, 13.02f)
            quadTo(15.28f, 12.98f, 15.16f, 13f)
            quadTo(15.05f, 13.02f, 15f, 13.13f)
            lineToRelative(-0.97f, 1.75f)
            quadToRelative(-0.5f, -0.2f, -1f, -0.31f)
            reflectiveQuadTo(12f, 14.45f)
            reflectiveQuadToRelative(-1.02f, 0.11f)
            reflectiveQuadToRelative(-1f, 0.31f)
            lineTo(9f, 13.13f)
            quadTo(8.95f, 13f, 8.84f, 13f)
            reflectiveQuadTo(8.6f, 13.05f)
            quadToRelative(0f, 0f, -0.1f, 0.38f)
            lineToRelative(0.95f, 1.7f)
            quadToRelative(-1.05f, 0.6f, -1.7f, 1.63f)
            reflectiveQuadTo(7f, 19f)
            close()
            moveTo(9.4f, 17.35f)
            quadTo(9.25f, 17.2f, 9.25f, 17f)
            reflectiveQuadTo(9.4f, 16.65f)
            reflectiveQuadTo(9.75f, 16.5f)
            reflectiveQuadToRelative(0.35f, 0.15f)
            reflectiveQuadTo(10.25f, 17f)
            reflectiveQuadTo(10.1f, 17.35f)
            reflectiveQuadTo(9.75f, 17.5f)
            reflectiveQuadTo(9.4f, 17.35f)
            close()
            moveToRelative(4.5f, 0f)
            quadTo(13.75f, 17.2f, 13.75f, 17f)
            reflectiveQuadTo(13.9f, 16.65f)
            reflectiveQuadTo(14.25f, 16.5f)
            reflectiveQuadToRelative(0.35f, 0.15f)
            reflectiveQuadTo(14.75f, 17f)
            reflectiveQuadTo(14.6f, 17.35f)
            reflectiveQuadTo(14.25f, 17.5f)
            reflectiveQuadTo(13.9f, 17.35f)
            close()
            moveTo(6f, 22f)
            quadTo(5.18f, 22f, 4.59f, 21.41f)
            reflectiveQuadTo(4f, 20f)
            verticalLineTo(4f)
            quadTo(4f, 3.17f, 4.59f, 2.59f)
            reflectiveQuadTo(6f, 2f)
            horizontalLineToRelative(8f)
            lineToRelative(6f, 6f)
            verticalLineTo(20f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 22f)
            horizontalLineTo(6f)
            close()
            moveTo(13f, 9f)
            verticalLineTo(4f)
            horizontalLineTo(6f)
            verticalLineTo(20f)
            horizontalLineTo(18f)
            verticalLineTo(9f)
            horizontalLineTo(13f)
            close()
            moveTo(6f, 4f)
            verticalLineTo(9f)
            verticalLineTo(4f)
            verticalLineTo(9f)
            verticalLineTo(20f)
            verticalLineTo(4f)
            close()
          }
        }
        .build()
    return _apk_document!!
  }

private var _apk_document: ImageVector? = null
