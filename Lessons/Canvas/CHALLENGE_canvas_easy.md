### Challenge 1: Procedural Vector Composition & `Paint` Lab

#### 🎯 Objective
Build an interactive off-screen vector rendering studio that draws multi-layered 2D compositions onto a mutable `Bitmap` (`Canvas(bitmap)`)
and displays the result inside a standard `ImageView`—exercising `Paint` stroke properties, `DashPathEffect`, `Path` Bézier curves, `Path.FillType.EVEN_ODD` cutouts,
and pixel-accurate `FontMetrics` text centering.

---

#### 📋 Functional Requirements

1. **Off-Screen `Canvas(bitmap)` Surface:**
   * Allocate an **800 × 800** mutable `Bitmap` (`Bitmap.Config.ARGB_8888`) and bind a `android.graphics.Canvas` to it.
   * Clear and redraw the `Bitmap` dynamically whenever the user adjusts any `Paint` control, then update a standard `ImageView` (zero `View` subclassing, zero XML layouts, zero AndroidX).

2. **Interactive `Paint` Styling Controls:**
   * **Stroke Width Slider (`SeekBar`):** Dynamically adjusts `paint.strokeWidth` from `2f` to `36f`.
   * **Stroke Cap Selector:** Toggles `paint.strokeCap` between `Paint.Cap.BUTT`, `Paint.Cap.ROUND`, and `Paint.Cap.SQUARE` on an open reference polyline and dashed arc.
   * **Stroke Join Selector:** Toggles `paint.strokeJoin` between `Paint.Join.MITER`, `Paint.Join.ROUND`, and `Paint.Join.BEVEL` on a sharp zigzag `Path` so students clearly see how corner geometry changes.
   * **Dashed Stroke Toggle (`Switch`):** Attaches or removes a `DashPathEffect(floatArrayOf(30f, 18f), phase)`
	and includes an **[ Animate Dash Phase ]** button (or slider) to shift the dash offset along the path.

3. **Complex `Path` Geometry & `FillType.EVEN_ODD` Cutouts:**
   * Construct a compound `Path` containing two concentric shapes (e.g., an outer rounded polygon or circle and an inner star/circle)
	using `Path.FillType.EVEN_ODD` to punch a clean transparent hole through the filled center.
   * Draw a smooth cubic Bézier waveform (`path.cubicTo(...)`) across the lower canvas with visible control-point anchor markers (`drawCircle` + dashed tangent lines)
	so students can visualize how Bézier control points pull the curve.

4. **Precision `FontMetrics` Typography Badge:**
   * Render a crisp numeric telemetry readout (e.g., `"WIDTH: 14px"`) dead-center inside a circular badge using `Paint.Align.CENTER` and `paint.fontMetrics` (`centerY - (fm.ascent + fm.descent) / 2f`),
	drawing thin horizontal guide lines for **top**, **ascent**, **baseline**, and **descent** when a **[ Show Font Metrics Guides ]** switch is enabled.

---

#### 🏗️ Pure-Code UI Blueprint
Build the entire interface programmatically in `MainActivity.kt` using `LinearLayout`, `ScrollView`, `ImageView`, `TextView`, `SeekBar`, `Switch`, and `Button`:

```text
+--------------------------------------------------+

|                                                  |
|          ImageView (800 x 800 Off-Screen         |
|               Canvas Rendering)                  |
|                                                  |
+--------------------------------------------------+

| Stroke Width: [------o-----------] (14 px)       |
| Dash Phase  : [---o--------------] (20 px)       |
| Cap : [ BUTT ]   [ ROUND ]   [ SQUARE ]          |
| Join: [ MITER ]  [ ROUND ]   [ BEVEL ]           |
| [x] Enable DashPathEffect                        |
| [x] Show FontMetrics & Bezier Control Guides     |
+--------------------------------------------------+
```

---

#### ✅ Verification Checklist
* [ ] All drawing happens off-screen via `Canvas(bitmap)` and renders into a standard `ImageView` without overriding `View.onDraw()`.
* [ ] Switching `Paint.Cap` visibly changes the ends of open lines (`BUTT` stops flush at endpoints; `ROUND` and `SQUARE` extend by `strokeWidth / 2`).
* [ ] Switching `Paint.Join` visibly alters the sharp vertices of the zigzag `Path`.
* [ ] Centering text using `fontMetrics` keeps the label visually centered vertically inside the badge across all font sizes,
and toggling **Show FontMetrics Guides** draws accurate `ascent`, `baseline`, and `descent` lines.
* [ ] Zero `androidx.*` imports anywhere in the codebase.
