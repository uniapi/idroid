### Challenge 2: Coordinate Space & `Matrix` Transformation Engine

#### 🎯 Objective
Build an interactive 2D coordinate transformation sandbox rendered onto an off-screen `Bitmap` (`Canvas(bitmap)`)
that demonstrates how `Canvas` state isolation (`save()` / `restoreToCount()`), hierarchical local-to-world coordinate transforms (a planetary/orbital mechanism),
explicit `android.graphics.Matrix` affine transformations, and `clipPath` viewport masking work without manual trigonometry loops.

---

#### 📋 Functional Requirements

1. **Hierarchical Coordinate Stack (`save()` / `restoreToCount()`):**
   * Render a multi-level **Orbital Telemetry Clock / Orrery** centered on an **800 × 800** off-screen `Canvas`:
     * **Level 1 (Dial Ring):** Translate origin to `(400, 400)` and draw 60 radial tick marks around the perimeter by rotating `6°` per step inside a `save()` / `restore()` loop (major ticks every `30°`).
     * **Level 2 (Primary Planet Arm):** Rotate by `primaryAngle` (`0°..360°`), draw an orbital arm of length `190px`, translate to the arm's tip, and draw a shaded planet.
     * **Level 3 (Nested Moon Orbit):** Without popping Level 2's state yet, rotate by `moonAngle` (`0°..360°`), draw a secondary arm of length `65px`,
		and draw an orbiting moon at its tip—demonstrating **cumulative parent-child coordinate spaces** before restoring the stack back to world coordinates.

2. **Interactive Affine `Matrix` Inspector (`android.graphics.Matrix`):**
   * Render a target reticle / spacecraft sprite on a second layer controlled by explicit `Matrix` operations (`postScale`, `postRotate`, `postTranslate`) driven by interactive `SeekBar` sliders:
     * **Rotation Angle (`0°..360°`)**
     * **Uniform Scale (`0.4x..2.2x`)**
     * **X/Y Translation (`-150px..+150px`)**
   * Use `matrix.mapPoints(floatArray)` to compute the exact **transformed world coordinates** of the sprite's tip/bounding corners
	and draw live crosshair markers + display the 3×3 affine `Matrix` values (`matrix.getValues(floatArray)`) in a telemetry readout.

3. **Geometric Viewport Clipping (`clipPath` & `clipRect`):**
   * Add a **[ Circular Radar Clip Mask ]** `Switch`:
     * When enabled, wrap the entire orbital scene inside `canvas.save()` and `canvas.clipPath(radarCirclePath)`
		so anything extending beyond the circular radar boundary is cleanly clipped away, then restore the clip stack before drawing the outer HUD frame and matrix telemetry overlay.

---

#### 🏗️ Pure-Code UI Blueprint
Build the entire interface programmatically in `MainActivity.kt` using `LinearLayout`, `ScrollView`, `ImageView`, `TextView`, `SeekBar`, `Switch`, and `Button`:

```text
+--------------------------------------------------+

|                                                  |
|          ImageView (800 x 800 Off-Screen         |
|          Orbital & Matrix Canvas Output)         |
|                                                  |
+--------------------------------------------------+

| Primary Orbit Angle : [------o-----------] (120°)|
| Nested Moon Angle   : [---------o--------] (215°)|
| Matrix Scale        : [-----o------------] (1.2x)|
| Matrix Offset X     : [--------o---------] (+20) |
| [x] Enable Circular Radar clipPath Mask          |
| [ Reset Transforms ]                             |
+--------------------------------------------------+

| AFFINE MATRIX & WORLD COORDINATES:               |
| [  1.200   0.000  420.0 ]                        |
| [  0.000   1.200  400.0 ]                        |
| [  0.000   0.000    1.0 ]                        |
| Mapped Tip World Pos: (516.0, 400.0)             |
+--------------------------------------------------+
```

---

#### ✅ Verification Checklist
* [ ] Radial tick marks are drawn purely via `canvas.rotate()` inside `save()` / `restoreToCount()` without calling `sin()` or `cos()`.
* [ ] Rotating the Primary Orbit Angle automatically carries the Nested Moon along with it due to cumulative `Canvas` matrix state, while restoring the stack keeps the outer HUD unaffected.
* [ ] Enabling the **Circular Radar `clipPath` Mask** clips zoomed/translated elements cleanly inside the circle while leaving the outer border and corner labels unclipped.
* [ ] `matrix.mapPoints()` accurately tracks the transformed world `(x, y)` point on screen with a live target marker.
* [ ] Zero `androidx.*` imports anywhere in the codebase.
