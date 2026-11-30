/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F2\u06F0
 */
package localhost.idroid.salamun

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path

class OrbitalMatrixRenderer(val width: Int = 800, val height: Int = 800) {
	data class RenderTelemetry(
		val bitmap: Bitmap,
		val matrixValues: FloatArray,
		val mappedTipX: Float,
		val mappedTipY: Float
	)
	val surfaceBitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
	private val canvas = Canvas(surfaceBitmap)
	private val centerX = width / 2f
	private val centerY = height / 2f
	private val radarRadius = 330f
	private val radarClipPath = Path().apply {
		addCircle(centerX, centerY, radarRadius, Path.Direction.CW)
	}
	private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#182026")
		style = Paint.Style.FILL
	}
	private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#00E5FF")
		style = Paint.Style.STROKE
		strokeWidth = 4f
	}
	private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#607D8B")
		style = Paint.Style.STROKE
		strokeCap = Paint.Cap.ROUND
	}
	private val orbitRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#2E3B46")
		style = Paint.Style.STROKE
		strokeWidth = 2f
		pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
	}
	private val armPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#90A4AE")
		style = Paint.Style.STROKE
		strokeWidth = 4f
	}
	private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		style = Paint.Style.FILL
	}
	private val spritePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#FF4081")
		style = Paint.Style.FILL_AND_STROKE
		strokeWidth = 3f
	}
	private val crosshairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#76FF03")
		style = Paint.Style.STROKE
		strokeWidth = 2.5f
	}
	private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
		color = Color.parseColor("#B0BEC5")
		textSize = 24f
	}
	// Spacecraft vector shape defined in local coordinates centered at (0, 0), pointing right (+X)
	private val localSpacecraftPath = Path().apply {
		moveTo(60f, 0f)		// Nose Tip at local (60, 0)
		lineTo(-35f, -28f)
		lineTo(-18f, 0f)
		lineTo(-35f, 28f)
		close()
	}
	fun render(state: TransformState): RenderTelemetry {
		// Clear entire canvas outside clip bounds
		canvas.drawColor(Color.parseColor("#0F1317"))
		// 1. Optional Circular Viewport Clipping (isolated with save/restoreToCount)
		val clipSaveCount = canvas.save()
		if (state.circularClipEnabled) {
			canvas.clipPath(radarClipPath)
		}
		// Fill radar interior
		canvas.drawCircle(centerX, centerY, radarRadius, bgPaint)
		// 2. Hierarchial Orbital System (Cumulative Canvas Transforms)
		drawHierarchicalOrrery(state)
		// 3. Explicit Affine Matrix Sprite & World-Point Mapping
		val (matrixValues, mappedTip) = drawMatrixControlledSprite(state)
		// Restore clip bounds so outer HUD frame and corner text are never clipped
		canvas.restoreToCount(clipSaveCount)
		// 4. Unclipped Outer Radar Frame & Mapped Tip World Crosshair
		canvas.drawCircle(centerX, centerY, radarRadius, borderPaint)
		drawWorldTargetMarker(mappedTip[0], mappedTip[1])
		return RenderTelemetry(
			bitmap = surfaceBitmap,
			matrixValues = matrixValues,
			mappedTipX = mappedTip[0],
			mappedTipY = mappedTip[1]
		)
	}
	private fun drawHierarchicalOrrery(state: TransformState) {
		val rootSave = canvas.save()
		try {
			// Level 1: Move origin (0, 0) to center of the radar
			canvas.translate(centerX, centerY)
			// Draw 60 radial ticks using pure canvas.rotate() without sin/cos
			for (i in 0 until 60) {
				val isMajor = i % 5 == 0
				tickPaint.strokeWidth = if (isMajor) 4f else 2f
				tickPaint.color = if (isMajor) Color.parseColor("#00E5FF") else Color.parseColor("#455A64")
				val innerRadius = if (isMajor) radarRadius - 28f else radarRadius - 16f
				canvas.drawLine(innerRadius, 0f, radarRadius - 6f, 0f, tickPaint)
				canvas.rotate(6f)	// Cumulative 6° step (60 * 6° = 360°)
			}
			// Reference orbit tracks
			val primaryOrbitRadius = 185f
			val moonOrbitRadius = 62f
			canvas.drawCircle(0f, 0f, primaryOrbitRadius, orbitRingPaint)
			// Central Sun / Hub
			bodyPaint.color = Color.parseColor("#FFC107")
			canvas.drawCircle(0f, 0f, 26f, bodyPaint)
			// Level 2: Primary Plannet Arm (Cumulative rotation + translation)
			canvas.rotate(state.primaryOrbitDegrees)
			canvas.drawLine(0f, 0f, primaryOrbitRadius, 0f, armPaint)
			// Translate local origin directly to the Planet's center
			canvas.translate(primaryOrbitRadius, 0f)
			canvas.drawCircle(0f, 0f, moonOrbitRadius, orbitRingPaint)
			bodyPaint.color = Color.parseColor("#29B6F6")
			canvas.drawCircle(0f, 0f, 18f, bodyPaint)
			// Level 3: Nested Moon (Inherits Planet's position & rotation automatically)
			canvas.rotate(state.moonOrbitDegrees)
			canvas.drawLine(0f, 0f, moonOrbitRadius, 0f, armPaint)
			bodyPaint.color = Color.parseColor("#ECEFF1")
			canvas.drawCircle(moonOrbitRadius, 0f, 9f, bodyPaint)
		} finally {
			// Pop entire orbital transform stack back to world (0, 0)
			canvas.restoreToCount(rootSave)
		}
	}
	private fun drawMatrixControlledSprite(state: TransformState): Pair<FloatArray, FloatArray> {
		val spriteMatrix = Matrix().apply {
			// 1. Scale around local origin (0, 0)
			postScale(state.spriteScale, state.spriteScale)
			// 2. Rotate around local origin (0, 0)
			postRotate(state.primaryOrbitDegrees * 1.5f)
			// 3. Translate to world center + user X offset
			postTranslate(centerX  + state.spriteOffsetX, centerY)
		}
		// Map local nose tip (60, 0) into world Canvas coordinates
		val tipPoint = floatArrayOf(60f, 0f)
		spriteMatrix.mapPoints(tipPoint)
		// Transform a copy of the vector Path via Matrix and draw
		val transformedPath = Path()
		localSpacecraftPath.transform(spriteMatrix, transformedPath)
		canvas.drawPath(transformedPath, spritePaint)
		val values = FloatArray(9)
		spriteMatrix.getValues(values)
		return values to tipPoint
	}
	private fun drawWorldTargetMarker(worldX: Float, worldY: Float) {
		canvas.drawCircle(worldX, worldY, 14f, crosshairPaint)
		canvas.drawLine(worldX - 22f, worldY, worldX + 22f, worldY, crosshairPaint)
		canvas.drawLine(worldX, worldY - 22f, worldX, worldY + 22f, crosshairPaint)
		val coordText = String.format("TIP (%.0f, %.0f)", worldX, worldY)
		canvas.drawText(coordText, 24f, height - 24f, labelPaint)
	}
	fun release() {
		if (!surfaceBitmap.isRecycled) {
			surfaceBitmap.recycle()
		}
	}
}
