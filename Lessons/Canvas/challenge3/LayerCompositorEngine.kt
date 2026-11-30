/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F2\u06F0
 */
package localhost.idroid.salamun

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode

class LayerCompositorEngine(
	val width: Int = 800,
	val height: Int = 800
) {
	val surfaceBitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
	private val canvas = Canvas(surfaceBitmap)
	private val factory = ShaderAndFilterFactory(width.toFloat(), height.toFloat())
	private val cx = width / 2f
	private val cy = height / 2f
	// Shield / Hexagon Emblem Silhouette Path used as Destination alpha mask
	private val emblemPath = Path().apply {
		moveTo(cx, 90f)
		lineTo(cx + 250f, 210f)
		lineTo(cx + 220f, 510f)
		lineTo(cx, 710f)
		lineTo(cx - 220f, 510f)
		lineTo(cx - 250f, 210f)
		close()
	}
	private val underGridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#263238")
		strokeWidth = 2f
		style = Paint.Style.STROKE
	}
	private val underLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#546E7A")
		textSize = 28f
		textAlign = Paint.Align.CENTER
		isFakeBoldText = true
	}
	private val maskDstPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.WHITE
		style = Paint.Style.FILL
	}
	private val shaderSrcInPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		style = Paint.Style.FILL
		xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
	}
	private val cutoutDstOutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.BLACK
		style = Paint.Style.FILL
		xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
	}
	private val neonGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#00E5FF")
		style = Paint.Style.STROKE
		strokeWidth = 10f
		maskFilter = BlurMaskFilter(26f, BlurMaskFilter.Blur.SOLID)
	}
	private val crispBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.WHITE
		style = Paint.Style.STROKE
		strokeWidth = 3f
	}
	fun render(state: CompositorState): Bitmap {
		// Layer 0 (Base): Dark background + hiddn diagnostic grid revealed by DST_OUT cutout
		canvas.drawColor(Color.parseColor("#101418"))
		drawUnderneathTelemetryGrid()
		// Optional Neon Glow Halo behind the emblem using BlurMaskFilter
		if (state.neonGlowEnabled) {
			neonGlowPaint.colorFilter = factory.createColorFilter(state.colorFilterMode)
			canvas.drawPath(emblemPath, neonGlowPaint)
		}
		// Layer 1 (Isolated Off-Screen Compositing Layer via saveLayer)
		val layerId = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null, Canvas.ALL_SAVE_FLAG)
		try {
			// Step A (Destination): Draw opaque shield silhouette defining the alpha mask
			canvas.drawPath(emblemPath, maskDstPaint)
			// Step B (Source with SRC_IN): Fill with active Shader + ColorMatrixColorFilter
			// Only pixels inside emblemPath's opaque alpha survive!
			shaderSrcInPaint.shader = factory.createShader(state.shaderMode)
			shaderSrcInPaint.colorFilter = factory.createColorFilter(state.colorFilterMode)
			canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), shaderSrcInPaint)
			// Step C (Source with DST_OUT): Punch movable circular aperture through the shield
			// revealing Layer 0's hidden grid underneath
			canvas.drawCircle(state.cutoutCenterX, cy, 95f, cutoutDstOutPaint)
		} finally {
			canvas.restoreToCount(layerId)
		}
		// Layer 2 (Top Crisp Vector Rim around emblem & aperture)
		canvas.drawPath(emblemPath, crispBorderPaint)
		canvas.drawCircle(state.cutoutCenterX, cy, 95f, crispBorderPaint)
		return surfaceBitmap
	}
	private fun drawUnderneathTelemetryGrid() {
		val step = 40f
		var x = step
		while (x < width) {
			canvas.drawLine(x, 0f, x, height.toFloat(), underGridPaint)
			x += step
		}
		var y = step
		while (y < height) {
			canvas.drawLine(0f, y, width.toFloat(), y, underGridPaint)
			y += step
		}
		canvas.drawText("BASE LAYER 0 (REVEALED VIA DST_OUT)", cx, cy + 10f, underLabelPaint)
	}
	fun release() {
		factory.release()
		if (!surfaceBitmap.isRecycled) {
			surfaceBitmap.recycle()
		}
	}
}
