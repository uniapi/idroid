/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F2\u06F0
 */
package localhost.idroid.salamun

data class  CompositorState(
	val shaderMode: ShaderMode = ShaderMode.SWEEP,
	val colorFilterMode: ColorFilterMode = ColorFilterMode.NORMAL,
	val cutoutCenterX: Float = 400f,
	val neonGlowEnabled: Boolean = true
) {
	enum class ShaderMode(val label: String, val description: String) {
		LINEAR("Linear", "LinearGradient (Diagonal Multi-Stop)"),
		RADIAL("Radial", "RadialGradient (Core-to-Edge Sphere)"),
		SWEEP("Sweep", "SweepGradient (360° Conic Wheel)"),
		BITMAP_TILE("BitmapTile", "BitmapShader (64x64 REPEAT Pattern)")
	}
	enum class ColorFilterMode(val label: String, val description: String) {
		NORMAL("Normal", "None (Identity RGBA)"),
		SEPIA("Sepia", "ColorMatrixColorFilter (Warm Sepia)"),
		NIGHT_VISION("Night", "ColorMatrixColorFilter (Green Phosphor)"),
		INVERT("Invert", "ColorMatrixColorFilter (RGB Negative)")
	}
}
