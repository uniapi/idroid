/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F2\u06F0
 */
package localhost.idroid.salamun

import java.io.File
import java.io.FileOutputStream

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
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface

class MainActivity : Activity() {
	companion object {
		private const val TAG = "localhost.idroid.salamun"
	}
	private lateinit var ivCanvas: ImageView
	private lateinit var cutoutLabel: TextView
	private lateinit var tvTelemetry: TextView
	private lateinit var compositor: LayerCompositorEngine
	private var state = CompositorState()
	private var lastExportStatus = "Not exported yet"

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		compositor = LayerCompositorEngine(800, 800)
		buildUi()
		redrawCompositor()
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
			layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(320)).apply {
				bottomMargin = dp10
			}
			scaleType = ImageView.ScaleType.FIT_CENTER
			setBackgroundColor(Color.parseColor("#101418"))
		}
		// 1. Shader Mode Selector Row
		val shaderRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
		CompositorState.ShaderMode.values().forEach { mode ->
			val btn = Button(this).apply {
				layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
				text = mode.label
				textSize = 11f
				setOnClickListener {
					state = state.copy(shaderMode = mode)
					redrawCompositor()
				}
			}
			shaderRow.addView(btn)
		}
		// 2. ColorMatrixColorFilter Selector Row
		val filterRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
		CompositorState.ColorFilterMode.values().forEach { mode ->
			val btn = Button(this).apply {
				layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
				text = mode.label
				textSize = 11f
				setOnClickListener {
					state = state.copy(colorFilterMode = mode)
					redrawCompositor()
				}
			}
			filterRow.addView(btn)
		}
		// 3. DST_OUT Circular Cutout X Position Slider (150..650 px)
		cutoutLabel = createSectionLabel("DST_OUT Cutout X: 400 px")
		val sbCutout = SeekBar(this).apply {
			max = 500	// +150 = 150..650
			progress = 250	// +150 = 400
			setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
				override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
					val xPos = (progress + 150).toFloat()
					cutoutLabel.text = String.format("DST_OUT Cutout X: %.0f px", xPos)
					state = state.copy(cutoutCenterX = xPos)
					redrawCompositor()
				}
				override fun onStartTrackingTouch(sb: SeekBar?) {}
				override fun onStopTrackingTouch(sb: SeekBar?) {}
			})
		}
		// 4. BlurMaskFilter Neon Glow Toggle Switch
		val glowSwitch = Switch(this).apply {
			text = "Enable BlurMaskFilter Neon Glow"
			isChecked = true
			setTextColor(Color.WHITE)
			setPadding(0, dp8, 0, dp8)
			setOnCheckedChangeListener { _, isChecked ->
				state = state.copy(neonGlowEnabled = isChecked)
				redrawCompositor()
			}
		}
		// 5. Export PNG Button
		val btnExport = Button(this).apply {
			text = "Export Composited PNG"
			setOnClickListener { exportCompositedPng() }
		}

		// 6. Live Compositor Telemetry Panel
		tvTelemetry = TextView(this).apply {
			layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
				topMargin = dp10
			}
			setTextColor(Color.parseColor("#CE93D8"))
			typeface = Typeface.MONOSPACE
			textSize = 12f
			setBackgroundColor(Color.parseColor("#1E1E1E"))
			setPadding(dp12, dp12, dp12, dp12)
		}
		with(container) {
			addView(ivCanvas)
			addView(createSectionLabel("Shader Source:"))
			addView(shaderRow)
			addView(createSectionLabel("ColorMatrixColorFilter"))
			addView(filterRow)
			addView(cutoutLabel)
			addView(sbCutout)
			addView(glowSwitch)
			addView(btnExport)
			addView(tvTelemetry)
		}
		svRoot.addView(container)
		setContentView(svRoot)
	}
	private fun createSectionLabel(text: String): TextView {
		return TextView(this).apply {
			this.text = text
			setTextColor(Color.WHITE)
			setTypeface(null, Typeface.BOLD)
		}
	}
	private fun exportCompositedPng() {
		val outFile = File(cacheDir, "composited_emblem.png")
		FileOutputStream(outFile).use { out ->
			compositor.surfaceBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
		}
		val sizeKb = outFile.length() / 1024.0
		lastExportStatus = String.format("Saved %.1f KB -> %s", sizeKb, outFile.name)
		updateTelemetry()
	}
	private fun redrawCompositor() {
		val bitmap = compositor.render(state)
		ivCanvas.setImageBitmap(bitmap)
		ivCanvas.invalidate()	// Force ImageView to redraw mutated backing Bitmap pixels
		updateTelemetry()
	}
	private fun updateTelemetry() {
		tvTelemetry.text = buildString {
			appendln("COMPOSITOR PIPELINE TELEMETRY")
			appendln("----------------------------------------")
			appendln("Active Shader : ${state.shaderMode.description}")
			appendln("Xfermode Pass : saveLayer -> SRC_IN -> DST_OUT")
			appendln("ColorFilter   : ${state.colorFilterMode.description}")
			appendln("Neon Glow     : ${if (state.neonGlowEnabled) "BlurMaskFilter.Blur.SOLID (26px)" else "Disabled"}")
			appendln("Export Status : $lastExportStatus")
		}
	}
	override fun onDestroy() {
		ivCanvas.setImageBitmap(null)
		compositor.release()
		super.onDestroy()
	}
}
