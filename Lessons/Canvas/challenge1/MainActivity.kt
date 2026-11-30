/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F1\u06F9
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
import android.graphics.Paint
import android.graphics.Typeface

class MainActivity : Activity() {
	companion object {
		private const val TAG = "localhost.idroid.salamun"
	}
	private lateinit var ivCanvas: ImageView
	private lateinit var tvWidth: TextView
	private lateinit var tvPhase: TextView
	private lateinit var renderer: VectorLabRenderer

	private var currentState = VectorLabState()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		renderer = VectorLabRenderer(800, 800)
		buildUi()
		redrawCanvas()
	}
	private fun buildUi() {
		val density = resources.displayMetrics.density
		fun dp(value: Int): Int = (value * density).toInt()
		val dp2 = dp(2)
		val dp6 = dp(6)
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
				bottomMargin = dp12
			}
			scaleType = ImageView.ScaleType.FIT_CENTER
			setBackgroundColor(Color.parseColor("#1E1E1E"))
		}
		// Stroke Width Slider (2..36 px)
		tvWidth = TextView(this).apply {
			text = "Stroke Width: 16 px"
			setTextColor(Color.WHITE)
			setTypeface(null, Typeface.BOLD)
		}
		val sbWidth = SeekBar(this).apply {
			max = 34	// +2 = 36f
			progress = 14	// +2 = 16f
			setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
				override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
					val newWidth = (progress + 2).toFloat()
					tvWidth.text = String.format("Stroke Width: %.0f px", newWidth)
					updateState(currentState.copy(strokeWidth = newWidth))
				}
				override fun onStartTrackingTouch(sb: SeekBar?) {}
				override fun onStopTrackingTouch(sb: SeekBar?) {}
			})
		}
		// Dash Phase Offset Slider (0..100 px)
		tvPhase = TextView(this).apply {
			text = "Dash Phase Offset: 0 px"
			setTextColor(Color.WHITE)
			setPadding(0, dp8, 0, 0)
		}
		val sbPhase = SeekBar(this).apply {
			max = 100
			progress = 0
			setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
				override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
					val newPhase = progress.toFloat()
					tvPhase.text = String.format("Dash Phase Offset: %.0f px", newPhase)
					updateState(currentState.copy(dashPhase = newPhase))
				}
				override fun onStartTrackingTouch(sb: SeekBar?) {}
				override fun onStopTrackingTouch(sb: SeekBar?) {}
			})
		}
		// Stroke Cap Button Row
		val tvCap = TextView(this).apply {
			text = "Paint.Cap:"
			setTextColor(Color.WHITE)
			setPadding(0, dp10, 0, dp2)
		}
		val capRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
		Paint.Cap.values().forEach { cap ->
			val btn = Button(this).apply {
				layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
				text = cap.name
				setOnClickListener { updateState(currentState.copy(strokeCap = cap)) }
			}
			capRow.addView(btn)
		}
		// Stroke Join Button Row
		val tvJoin = TextView(this).apply {
			text = "Paint.Join:"
			setTextColor(Color.WHITE)
			setPadding(0, dp8, 0, dp2)
		}
		val joinRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
		Paint.Join.values().forEach { join ->
			val btn = Button(this).apply {
				layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
				text = join.name
				setOnClickListener { updateState(currentState.copy(strokeJoin = join)) }
			}
			joinRow.addView(btn)
		}
		// Switches for DashPathEffect & FontMetrics/Bezier Guides
		val dashSwitch = Switch(this).apply {
			text = "Enable DashPathEffect"
			setTextColor(Color.WHITE)
			setPadding(0, dp10, 0, dp6)
			setOnCheckedChangeListener { _, isChecked ->
				updateState(currentState.copy(dashEnabled = isChecked))
			}
		}
		val guidesSwitch = Switch(this).apply {
			text = "Show FontMetrics & Bezier Control Guides"
			isChecked = true
			setTextColor(Color.WHITE)
			setPadding(0, dp6, 0, dp10)
			setOnCheckedChangeListener { _, isChecked ->
				updateState(currentState.copy(showGuides = isChecked))
			}
		}
		with(container) {
			addView(ivCanvas)
			addView(tvWidth)
			addView(sbWidth)
			addView(tvPhase)
			addView(sbPhase)
			addView(tvCap)
			addView(capRow)
			addView(tvJoin)
			addView(joinRow)
			addView(dashSwitch)
			addView(guidesSwitch)
		}
		svRoot.addView(container)
		setContentView(svRoot)
	}
	private fun updateState(newState: VectorLabState) {
		currentState = newState
		redrawCanvas()
	}
	private fun redrawCanvas() {
		val updatedBitmap = renderer.render(currentState)
		ivCanvas.setImageBitmap(updatedBitmap)
		ivCanvas.invalidate()	// Force ImageView to redraw mutated backing Bitmap pixels
	}
	override fun onDestroy() {
		ivCanvas.setImageBitmap(null)
		renderer.release()
		super.onDestroy()
	}
}
