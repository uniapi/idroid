/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F1\u06F9
 */
package localhost.idroid.salamun

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

data class VectorLabRenderer(val width: Int = 800, val height: Int = 800) {
	// Reusable mutable off-screen pixel buffer and bound Canvas
	val surfaceBitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
	private val canvas = Canvas(surfaceBitmap)
	private val gridPaint = Paint().apply {
		color = Color.parseColor("#22262E")
		strokeWidth = 1f
		style = Paint.Style.STROKE
	}
	private val primaryStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#00E5FF")
		style = Paint.Style.STROKE
	}
	private val evenOddFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#FF4081")
		style = Paint.Style.FILL
	}
	private val guideLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		strokeWidth = 2f
		style = Paint.Style.STROKE
		pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
	}
	private val guidePointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		style = Paint.Style.FILL
	}
	private val badgeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#1E242B")
		style = Paint.Style.FILL
	}
	private val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.WHITE
		textSize = 36f
		textAlign = Paint.Align.CENTER
		isFakeBoldText = true
	}
	fun render(state: VectorLabState): Bitmap {
		// 1. Clear background & draw subtle 50px coordinate grid
		canvas.drawColor(Color.parseColor("#14171C"))
		drawCoordinateGrid()
		// Configure dynamic primary stroke Paint from state
		primaryStrokePaint.apply {
			strokeWidth = state.strokeWidth
			strokeCap = state.strokeCap
			strokeJoin = state.strokeJoin
			pathEffect = if (state.dashEnabled) {
				DashPathEffect(floatArrayOf(34f, 18f), state.dashPhase)
			} else {
				null
			}
		}
		// 2. Top-Left: Open line & Arc demonstrating Paint.Cap (BUTT vs ROUND vs SQUARE)
		drawCapShowcase(state)
		// 3. Top-Right: Compound Path with FillType.EVEN_ODD cutout
		drawEvenOddCutoutShowcase()
		// 4. Middle: Sharp Zigzag Path demonstrating Paint.Join (MITTER vs ROUND vs BEVEL)
		drawJoinShowcase(state)
		// 5. Lower-Middle: Cubic Bezier Curve with optional control-point tangent guides
		drawBezierShowcase(state)
		// 6. Bottom: Precision FontMetrics Typography Badge
		drawFontMetricsBadge(state)
		return surfaceBitmap
	}
	private fun drawCoordinateGrid() {
		val step = 50f
		var x = step
		while (x < width) {
			canvas.drawLine(x, 0f, x, height.toFloat(), gridPaint)
			x += step
		}
		var y = step
		while (y < height) {
			canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
			y += step
		}
	}
	private fun drawCapShowcase(state: VectorLabState) {
		val startX = 70f
		val endX = 330f
		val lineY = 95f
		canvas.drawLine(startX, lineY, endX, lineY, primaryStrokePaint)
		var arcBounds = RectF(90f, 145f, 310f, 295f)
		canvas.drawArc(arcBounds, 195f, 150f, false, primaryStrokePaint)
		if (state.showGuides) {
			// Exact mathematical endpoints highlight how ROUND/SQUARE extend beyond BUTT
			guidePointPaint.color = Color.parseColor("#FFEB3B")
			canvas.drawCircle(startX, lineY, 5f, guidePointPaint)
			canvas.drawCircle(endX, lineY, 5f, guidePointPaint)
		}
	}
	private fun drawEvenOddCutoutShowcase() {
		val cx = 600f
		val cy = 165f
		val compoundPath = Path().apply {
			fillType = Path.FillType.EVEN_ODD
			// Outer circle
			addCircle(cx, cy, 105f, Path.Direction.CW)
			// Inner 5-pointed star punched out transparently via EVEN_ODD rule
			addStarSubPath(this, cx, cy, outerRadius = 70f, innerRadius = 28f, points = 5)
		}
		canvas.drawPath(compoundPath, evenOddFillPaint)
	}
	private fun addStarSubPath(path: Path, cx: Float, cy: Float, outerRadius: Float, innerRadius: Float, points: Int) {
		val totalVertices = points * 2
		val angleStep = Math.PI / points
		for (i in 0 until totalVertices) {
			var r = if (i % 2 == 0) outerRadius else innerRadius
			val angle = i * angleStep - Math.PI / 2.0
			val x = (cx + cos(angle) * r).toFloat()
			val y = (cy + sin(angle) * r).toFloat()
			if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
		}
		path.close()
	}
	private fun drawJoinShowcase(state: VectorLabState) {
		val zigzag = Path().apply {
			moveTo(80f, 430f)
			lineTo(200f, 330f)
			lineTo(320f, 430f)
			lineTo(440f, 330f)
			lineTo(560f, 430f)
			lineTo(680f, 330f)
		}
		canvas.drawPath(zigzag, primaryStrokePaint)
		if (state.showGuides) {
			guidePointPaint.color = Color.parseColor("#FFEB3B")
			listOf(
				80f to 430f, 200f to 330f, 320f to 430f,
				440f to 330f, 560f to 430f, 680f to 330f
			).forEach { (vx, vy) ->
				canvas.drawCircle(vx, vy, 5f, guidePointPaint)
			}
		}
	}
	private fun drawBezierShowcase(state: VectorLabState) {
		val p0x = 80f; val p0y = 580f
		val c1x = 240f; val c1y = 455f
		val c2x = 560f; val c2y = 705f
		val p3x = 720f; val p3y = 580f
		val bezierPath = Path().apply {
			moveTo(p0x, p0y)
			cubicTo(c1x, c1y, c2x, c2y, p3x, p3y)
		}
		canvas.drawPath(bezierPath, primaryStrokePaint)
		if (state.showGuides) {
			guideLinePaint.color = Color.parseColor("#90CAF9")
			canvas.drawLine(p0x, p0y, c1x, c1y, guideLinePaint)
			canvas.drawLine(p3x, p3y, c2x, c2y, guideLinePaint)
			guidePointPaint.color = Color.parseColor("#FF5252")
			canvas.drawCircle(c1x, c1y, 8f, guidePointPaint)
			canvas.drawCircle(c2x, c2y, 8f, guidePointPaint)
		}
	}
	private fun drawFontMetricsBadge(state: VectorLabState) {
		val badgeRect = RectF(150f, 675f, 650f, 765f)
		val centerX = badgeRect.centerX()
		val centerY = badgeRect.centerY()
		canvas.drawRoundRect(badgeRect, 20f, 20f, badgeFillPaint)
		val label = String.format(
			"STROKE: %.0fpx | %s | %s",
			state.strokeWidth,
			state.strokeCap.name,
			state.strokeJoin.name
		)
		val fm = badgeTextPaint.fontMetrics
		// Vertical centering formula using ascent (negative) and descent (positive)
		val baselineY = centerY - (fm.ascent + fm.descent) / 2f
		canvas.drawText(label, centerX, baselineY, badgeTextPaint)
		if (state.showGuides) {
			// Baselline (Green)
			guideLinePaint.color = Color.parseColor("#69F0AE")
			canvas.drawLine(badgeRect.left + 20f, baselineY, badgeRect.right - 20f, baselineY, guideLinePaint)
			// Ascent (Cyan)
			guideLinePaint.color = Color.parseColor("#40C4FF")
			canvas.drawLine(badgeRect.left + 20f, baselineY + fm.ascent, badgeRect.right - 20f, baselineY + fm.ascent, guideLinePaint)
			// Descent (Orange)
			guideLinePaint.color = Color.parseColor("#FFAB40")
			canvas.drawLine(badgeRect.left + 20f, baselineY + fm.descent, badgeRect.right - 20f, baselineY + fm.descent, guideLinePaint)
		}
	}
	fun release() {
		if (!surfaceBitmap.isRecycled) {
			surfaceBitmap.recycle()
		}
	}
}
