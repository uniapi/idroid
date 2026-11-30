/* \uFDFD
 *                           \u0648\u0671\u0630\u0643\u0631 \u0631\u0628\u0651\u0643
 *              \u0643\u062A\u0628\u0647 \u0639\u0628\u062F \u0671\u0644\u0643\u0631\u064A\u0645
 *  \u06F1\u06F4\u06F4\u06F8 \u062C\u0645\u0627\u062F\u0649 \u0627\u0644\u0622\u062E\u0631\u0629 \u06F2\u06F0
 */
package localhost.idroid.salamun

data class  TransformState(
	val primaryOrbitDegrees: Float = 45f,
	val moonOrbitDegrees: Float = 120f,
	val spriteScale: Float = 1.0f,
	val spriteOffsetX: Float = 0f,
	val circularClipEnabled: Boolean = true
)
