### Challenge 3: Multi-Layer Shader, Porter-Duff Compositing & `ColorFilter` Studio

#### 🎯 Objective
Build an off-screen multi-layer compositing engine (`Canvas(bitmap)`) that combines procedural `Shader` fills (`SweepGradient`, `RadialGradient`, `BitmapShader`),
isolated `canvas.saveLayer()` + `PorterDuffXfermode` alpha masks (`SRC_IN` and `DST_OUT`), real-time `ColorMatrixColorFilter` color grading,
and `BlurMaskFilter` neon glow effects—and exports the final composited artwork to disk.

---

#### 📋 Functional Requirements

1. **Procedural `Shader` Fill Generator:**
   * Generate a reusable 64 × 64 geometric tile `Bitmap` (e.g., diagonal blueprint stripes / checkerboard) and wrap it in a `BitmapShader(tileBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)`.
   * Allow the user to switch the primary background/shape fill between four distinct `android.graphics.Shader` modes:
     * **`LinearGradient`:** Diagonal multi-stop cyber gradient.
     * **`RadialGradient`:** Luminous core-to-edge energy sphere.
     * **`SweepGradient`:** Full 360° angular color wheel centered on the canvas.
     * **`BitmapShader`:** Seamless repeating pattern fill.

2. **Off-Screen Layer & `PorterDuffXfermode` Alpha Compositing (`saveLayer`):**
   * Isolate a compositing pass using `val layerId = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)` and `canvas.restoreToCount(layerId)`:
     * **Destination (`Dst`):** Draw a bold geometric silhouette (e.g., a shield, badge, or multi-ring emblem) with `Paint.Style.FILL`.
     * **Source (`Src`) with `PorterDuff.Mode.SRC_IN`:** Draw the active `Shader` layer over the destination using `PorterDuffXfermode(PorterDuff.Mode.SRC_IN)`
		so the shader is masked strictly inside the silhouette's alpha boundary.
     * **Interactive `PorterDuff.Mode.DST_OUT` Cutout:** Punch a movable circular "spotlight / X-ray aperture"
		through the composited layer using `PorterDuffXfermode(PorterDuff.Mode.DST_OUT)` driven by an X-position `SeekBar`, revealing a hidden underlying telemetry grid beneath the masked layer.

3. **Real-Time `ColorMatrixColorFilter` & `BlurMaskFilter` Post-Processing:**
   * Provide a selector for `paint.colorFilter` applied when compositing a foreground badge/texture:
     * **Normal (None)**
     * **Sepia Tone (`ColorMatrix`)**
     * **High-Contrast Night Vision (Green channel boost via `ColorMatrix`)**
     * **Color Inversion (`ColorMatrix` negative matrix)**
   * Add a **[ Neon Outer Glow (`BlurMaskFilter`) ]** toggle `Switch` that renders a crisp vector frame around the masked emblem using `BlurMaskFilter(24f, BlurMaskFilter.Blur.SOLID)`
	(note: disable hardware acceleration on the preview `ImageView` via `setLayerType(View.LAYER_TYPE_SOFTWARE, null)`
	if rendering `BlurMaskFilter` directly on a `View`, though our off-screen `Canvas(bitmap)` already executes in software!).

4. **Composited PNG Export:**
   * Provide an **[ Export Composited PNG ]** button that compresses the final `800 × 800` `Bitmap` to `cacheDir`
	as a lossless PNG (preserving transparency if transparent corners are enabled) and displays the output path and byte size.

---

#### 🏗️ Pure-Code UI Blueprint
Build the entire interface programmatically in `MainActivity.kt` using `LinearLayout`, `ScrollView`, `ImageView`, `TextView`, `SeekBar`, `Switch`, and `Button`:

```text
+--------------------------------------------------+

|                                                  |
|          ImageView (800 x 800 Multi-Layer        |
|          Shader & Xfermode Compositor)           |
|                                                  |
+--------------------------------------------------+

| Shader: [Linear] [Radial] [Sweep] [BitmapTile]   |
| Filter: [Normal] [Sepia]  [Night] [Invert]       |
| DST_OUT Cutout X: [--------o---------] (400 px)  |
| [x] Enable BlurMaskFilter Neon Glow              |
| [ Export Composited PNG ]                        |
+--------------------------------------------------+

| COMPOSITOR TELEMETRY:                            |
| • Active Shader : SweepGradient (360° Conic)     |
| • Xfermode Pass : saveLayer -> SRC_IN -> DST_OUT |
| • ColorFilter   : Night Vision ColorMatrix       |
| • Export Status : Saved 214.6 KB PNG             |
+--------------------------------------------------+
```

---

#### ✅ Verification Checklist
* [ ] `PorterDuff.Mode.SRC_IN` cleanly clips the active `Shader` inside the destination silhouette without bleeding outside its edges.
* [ ] Moving the **DST_OUT Cutout X** slider punches a clean transparent hole through the composited layer, revealing the underlying grid layer beneath it.
* [ ] `canvas.saveLayer(...)` is properly paired with `canvas.restoreToCount(layerId)` so `Xfermode` operations never corrupt the base canvas background.
* [ ] Switching `ColorMatrixColorFilter` presets visibly transforms the composited colors without mutating the underlying source pattern `Bitmap`.
* [ ] Zero `androidx.*` imports anywhere in the codebase.
