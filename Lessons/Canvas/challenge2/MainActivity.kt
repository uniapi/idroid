/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F2\u06F0
 */
package localhost.idroid.salamun

import android.util.Log
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.ImageView
import android.widget.TextView
import android.widget.Button
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {
	companion object {
		private const val TAG = "localhost.idroid.salamun"
	}
	private lateinit var ivCanvas: ImageView
	private lateinit var primaryAngleLabel: TextView
	private lateinit var moonAngleLabel: TextView
	private lateinit var scaleLabel: TextView
	private lateinit var offsetXLabel: TextView
	private lateinit var tvTelemetry: TextView
	private lateinit var sbPrimary: SeekBar
	private lateinit var sbMoon: SeekBar
	private lateinit var sbScale: SeekBar
	private lateinit var sbOffsetX: SeekBar
	private lateinit var clipSwitch: Switch
	private lateinit var renderer: OrbitalMatrixRenderer
	private var state = TransformState()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		renderer = OrbitalMatrixRenderer(800, 800)
		buildUi()
		redrawScene()
	}
	private fun buildUi() {
		val density = resources.displayMetrics.density
		fun dp(value: Int): Int = (value * density).toInt()
		val dp8 = dp(8)
		val dp10 = dp(10)
		val dp12 = dp(12)
		val dp14 = dp(14)
		val svRoot = ScrollView(this).apply {
			setBackgroundColor(Color.parseColor("#121212"))
		}
		val container = LinearLayout(this).apply {
			orientation = LinearLayout.VERTICAL
			setPadding(dp14, dp14, dp14, dp14)
		}
		// Off-screen Canvas Preview ImageView
		ivCanvas = ImageView(this).apply {
			layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(330)).apply {
				bottomMargin = dp10
			}
			scaleType = ImageView.ScaleType.FIT_CENTER
			setBackgroundColor(Color.parseColor("#0F1317"))
		}
		// 1. Primary Orbit Angle (0..360°)
		primaryAngleLabel = createLabel("Primary Orbit Angle: 45°")
		sbPrimary = SeekBar(this).apply {
			max = 360
			progress = 45
			setOnSeekBarChangeListener(simpleSeekListener { p ->
				primaryAngleLabel.text = "Primary Orbit Angle: ${p}°"
				state = state.copy(primaryOrbitDegrees = p.toFloat())
				redrawScene()
			})
		}
		// 2. Nested Moon Angle (0..360°)
		moonAngleLabel = createLabel("Nested Moon Angle: 120°")
		sbMoon = SeekBar(this).apply {
			max = 360
			progress = 120
			setOnSeekBarChangeListener(simpleSeekListener { p ->
				moonAngleLabel.text = "Nested Moon Angle: ${p}°"
				state = state.copy(moonOrbitDegrees = p.toFloat())
				redrawScene()
			})
		}
		// 3. Matrix Scale (0.40x..2.20x)
		scaleLabel = createLabel("Matrix Scale: 1.00x")
		sbScale = SeekBar(this).apply {
			max = 180	// +40 -> 40..220 (0.40x..2.20x)
			progress = 60	// 1.00x
			setOnSeekBarChangeListener(simpleSeekListener { p ->
				val scale = (p + 40) / 100f
				scaleLabel.text = String.format("Matrix Scale: %.2fx", scale)
				state = state.copy(spriteScale = scale)
				redrawScene()
			})
		}
		// 4. Matrix X Translation (-180..+180 px)
		offsetXLabel = createLabel("Matrix Offset X: +0 px")
		sbOffsetX = SeekBar(this).apply {
			max = 360
			progress = 180
			setOnSeekBarChangeListener(simpleSeekListener { p ->
				val offset = p - 180
				offsetXLabel.text = String.format("Matrix Offset X: %+d px", offset)
				state = state.copy(spriteOffsetX = offset.toFloat())
				redrawScene()
			})
		}
		// 5. Circular clipPath Switch & Reset Button
		clipSwitch = Switch(this).apply {
			text = "Enable Circular Radar clipPath Mask"
			isChecked = true
			setTextColor(Color.WHITE)
			setPadding(0, dp8, 0, dp8)
			setOnCheckedChangeListener { _, isChecked ->
				state = state.copy(circularClipEnabled = isChecked)
				redrawScene()
			}
		}
		val btnReset = Button(this).apply {
			text = "Reset Transforms"
			setOnClickListener { resetAllControls() }
		}
		// 6. Live 3x3 Affine Matrix Telemetry Output
		tvTelemetry = TextView(this).apply {
			layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
				topMargin = dp10
			}
			setTextColor(Color.parseColor("#80CBC4"))
			typeface = Typeface.MONOSPACE
			textSize = 12f
			setBackgroundColor(Color.parseColor("#1E1E1E"))
			setPadding(dp12, dp12, dp12, dp12)
		}
		with(container) {
			addView(ivCanvas)
			addView(primaryAngleLabel)
			addView(sbPrimary)
			addView(moonAngleLabel)
			addView(sbMoon)
			addView(scaleLabel)
			addView(sbScale)
			addView(offsetXLabel)
			addView(sbOffsetX)
			addView(clipSwitch)
			addView(btnReset)
			addView(tvTelemetry)
		}
		svRoot.addView(container)
		setContentView(svRoot)
	}
	private fun createLabel(initialText: String): TextView {
		return TextView(this).apply {
			text = initialText
			setTextColor(Color.WHITE)
			setTypeface(null, Typeface.BOLD)
		}
	}
	private fun simpleSeekListener(onChanged: (Int) -> Unit): SeekBar.OnSeekBarChangeListener {
		return object : SeekBar.OnSeekBarChangeListener {
			override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
				if (fromUser) onChanged(progress)
			}
			override fun onStartTrackingTouch(sb: SeekBar?) {}
			override fun onStopTrackingTouch(sb: SeekBar?) {}
		}
	}
	private fun resetAllControls(){
		state = TransformState()
		sbPrimary.progress = 45
		sbMoon.progress = 120
		sbScale.progress = 60
		sbOffsetX.progress = 180
		clipSwitch.isChecked = true
		primaryAngleLabel.text = "Primary Orbit Angle: 45°"
		moonAngleLabel.text = "Nested Moon Angle: 120°"
		scaleLabel.text = "Matrix Scale: 1.00x"
		offsetXLabel.text = "Matrix Offset X: +0 px"
		redrawScene()
	}
	private fun redrawScene() {
		val telemetry = renderer.render(state)
		ivCanvas.setImageBitmap(telemetry.bitmap)
		ivCanvas.invalidate()	// Force ImageView to redraw mutated backing Bitmap pixels
		val m = telemetry.matrixValues
		tvTelemetry.text = buildString {
			appendln("3x3 AFFINE TRANSFORMATION MATRIX")
			appendln("----------------------------------------")
			appendln(String.format("[ %7.3f  %7.3f  %7.1f ]", m[0], m[1], m[2]))
			appendln(String.format("[ %7.3f  %7.3f  %7.1f ]", m[3], m[4], m[5]))
			appendln(String.format("[ %7.3f  %7.3f  %7.1f ]", m[6], m[7], m[8]))
			appendln("----------------------------------------")
			appendln(String.format("Mapped Tip World Pos: (%.1f, %.1f)", telemetry.mappedTipX, telemetry.mappedTipY))
		}
	}
	override fun onDestroy() {
		ivCanvas.setImageBitmap(null)
		renderer.release()
		super.onDestroy()
	}
}
