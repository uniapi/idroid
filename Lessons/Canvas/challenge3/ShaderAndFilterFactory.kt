/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F2\u06F0
 */
package localhost.idroid.salamun

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient

class ShaderAndFilterFactory(
	private val canvasWidth: Float,
	private val canvasHeight: Float
) {
	// Resusable 64x64 procedural blueprint tile Bitmap for BitmapShader
	private val tileBitmap: Bitmap = createBlueprintTileBitmap()

	private fun createBlueprintTileBitmap(): Bitmap {
		val size = 64
		val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
		val c = Canvas(bmp)
		c.drawColor(Color.parseColor("#0D47A1"))
		val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
			color = Color.parseColor("#40C4FF")
			strokeWidth = 4f
		}
		// Diagonal crosshatch tile pattern
		c.drawLine(0f, 0f, size.toFloat(), size.toFloat(), linePaint)
		c.drawLine(0f, size.toFloat(), size.toFloat(), 0f, linePaint)
		c.drawRect(0f, 0f, size.toFloat(), size.toFloat(), linePaint.apply {
			style = Paint.Style.STROKE
			strokeWidth = 2f
		})
		return bmp
	}
	fun createShader(mode: CompositorState.ShaderMode): Shader {
		val cx = canvasWidth / 2f
		val cy = canvasHeight / 2f
		return when (mode) {
			CompositorState.ShaderMode.LINEAR -> LinearGradient(
				100f, 100f,
				canvasWidth - 100f, canvasHeight - 100f,
				intArrayOf(
					Color.parseColor("#FF1744"),
					Color.parseColor("#FF9100"),
					Color.parseColor("#00E5FF"),
					Color.parseColor("#651FFF")
				),
				null,
				Shader.TileMode.CLAMP
			)
			CompositorState.ShaderMode.RADIAL -> RadialGradient(
				cx, cy,
				320f,
				intArrayOf(
					Color.parseColor("#FFFFFF"),
					Color.parseColor("#00E5FF"),
					Color.parseColor("#2979FF"),
					Color.parseColor("#1A237E")
				),
				floatArrayOf(0.0f, 0.35f, 0.75f, 1.0f),
				Shader.TileMode.CLAMP
			)
			CompositorState.ShaderMode.SWEEP -> SweepGradient(
				cx, cy,
				intArrayOf(
					Color.parseColor("#FF1744"),
					Color.parseColor("#FFEA00"),
					Color.parseColor("#00E676"),
					Color.parseColor("#00E5FF"),
					Color.parseColor("#D500F9"),
					Color.parseColor("#FF1744")
				),
				null
			)
			CompositorState.ShaderMode.BITMAP_TILE -> BitmapShader(
				tileBitmap,
				Shader.TileMode.REPEAT,
				Shader.TileMode.REPEAT
			)
		}
	}
	fun createColorFilter(mode: CompositorState.ColorFilterMode): ColorFilter? {
		return when (mode) {
			CompositorState.ColorFilterMode.NORMAL -> null
			CompositorState.ColorFilterMode.SEPIA -> {
				val matrix = ColorMatrix().apply {
					setSaturation(0f)
					postConcat(
						ColorMatrix(
							floatArrayOf(
								1.15f, 0f, 0f, 0f, 32f,
								0f, 0.95f, 0f, 0f, 18f,
								0f, 0f, 0.75f, 0f, -12f,
								0f, 0f, 0f, 1f, 0f
							)
						)
					)
				}
				ColorMatrixColorFilter(matrix)
			}
			CompositorState.ColorFilterMode.NIGHT_VISION -> {
				val matrix = ColorMatrix(
					floatArrayOf(
						0.1f, 0.2f, 0.1f, 0f, 0f,
						0.3f, 1.4f, 0.3f, 0f, 20f,
						0.1f, 0.2f, 0.1f, 0f, 0f,
						0f,   0f,   0f,   1f, 0f
					)
				)
				ColorMatrixColorFilter(matrix)
			}
			CompositorState.ColorFilterMode.INVERT -> {
				val matrix = ColorMatrix(
					floatArrayOf(
						-1f, 0f, 0f, 0f, 255f,
						 0f,-1f, 0f, 0f, 255f,
						 0f, 0f,-1f, 0f, 255f,
						 0f, 0f, 0f, 1f,   0f
					)
				)
				ColorMatrixColorFilter(matrix)
			}
		}
	}
	fun release() {
		if (!tileBitmap.isRecycled) {
			tileBitmap.recycle()
		}
	}
}
