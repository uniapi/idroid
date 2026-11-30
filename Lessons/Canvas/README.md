# 🎨 Android Canvas

## 1. Architectural Overview: The 2D Drawing Pipeline

In Android's 2D graphics architecture (`android.graphics`), drawing requires **four distinct components** working together:

1. **The Pixel Buffer (`Bitmap`):** The underlying 2D memory surface where final pixels are stored.
2. **The Drawing Engine (`Canvas`):** The API that issues drawing commands (`drawLine`, `drawRect`, `drawCircle`, `drawPath`, `drawText`, `drawBitmap`)
and manages the active coordinate transformation matrix and clipping bounds.
3. **The Styling Brush (`Paint`):** Defines *how* primitives are rendered—colors, stroke thickness, fill vs. stroke style, anti-aliasing, text metrics, shaders, and color filters.
4. **The Geometry Primitives (`RectF`, `Path`, `Matrix`):** Mathematical shapes, Bézier curves, and affine transformation matrices passed to the `Canvas`.

### Off-Screen Bitmap Rendering vs. View Rendering
Because a `Canvas` is simply a command interface backed by a pixel buffer, you do **not** need to subclass `View` to draw 2D graphics.
Passing a mutable `Bitmap` into `Canvas(bitmap)` creates an off-screen software rendering surface whose output can be displayed inside any standard `ImageView`,
saved to disk as PNG/JPEG, or composited into other bitmaps:

```kotlin
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color

// 1. Allocate a mutable pixel buffer
val surfaceBitmap = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)

// 2. Bind a Canvas directly to that Bitmap's pixel memory
val canvas = Canvas(surfaceBitmap)

// 3. Every draw call now mutates surfaceBitmap's pixels directly
canvas.drawColor(Color.parseColor("#121212"))
```

### Android's 2D Coordinate System
* **Origin `(0, 0)`:** Located at the **top-left** corner of the `Canvas`.
* **X-Axis:** Increases positively to the **right** (`0` to `width`).
* **Y-Axis:** Increases positively **downward** (`0` to `height`).
* **Angles:** Measured in **degrees** (`0°` to `360°`), starting at `0°` (3 o'clock / positive X-axis) and increasing **clockwise** (`90°` is 6 o'clock / straight down).

---

## 2. The Styling Engine (`android.graphics.Paint`)

`Paint` holds all state controlling how geometry and text are rasterized onto the `Canvas`.

### Essential `Paint` Properties
* **`isAntiAlias = true`:** Smooths jagged diagonal and curved edges by blending edge pixels with background colors. Always enable this for circles, curves, and text.
* **`color`:** 32-bit `ARGB` integer (e.g., `Color.CYAN` or `Color.argb(180, 255, 80, 0)`).
* **`style` (`Paint.Style`):**
  * `Paint.Style.FILL`: Fills the interior of the shape (default).
  * `Paint.Style.STROKE`: Draws only the outline using `strokeWidth`.
  * `Paint.Style.FILL_AND_STROKE`: Fills the interior *and* strokes the outline simultaneously.
* **`strokeWidth`:** Line thickness in pixels (centered along the mathematical path boundary).
* **`strokeCap` (`Paint.Cap`):** Controls how open line endpoints terminate:
  * `Cap.BUTT`: Squared off sharply at the exact endpoint.
  * `Cap.ROUND`: Extends past the endpoint with a semicircle of radius `strokeWidth / 2`.
  * `Cap.SQUARE`: Extends past the endpoint with a half-square of length `strokeWidth / 2`.
* **`strokeJoin` (`Paint.Join`):** Controls how sharp corners between connected segments meet:
  * `Join.MITER`: Sharp pointed corner.
  * `Join.ROUND`: Smooth rounded corner.
  * `Join.BEVEL`: Flat diagonal cut across the corner.

```kotlin
import android.graphics.Color
import android.graphics.Paint

val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = Color.parseColor("#00E5FF")
    style = Paint.Style.STROKE
    strokeWidth = 8f
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
}
```

### Dashed & Custom Line Strokes (`PathEffect`)
Attach a `android.graphics.PathEffect` to `paint.pathEffect` to alter stroke geometry:
* **`DashPathEffect(floatArrayOf(20f, 10f), phase)`:** Draws a 20px solid dash followed by a 10px gap. Animating `phase` creates "marching ants" selection borders.
* **`CornerPathEffect(radius)`:** Rounds off sharp vertices on polygons and `Path` segments.
* **`ComposePathEffect(outer, inner)`:** Combines two effects (e.g., rounded corners *plus* dashed lines).

---

## 3. Core Geometric Primitives

`Canvas` uses floating-point coordinates (`Float`) for sub-pixel positioning accuracy:

| Method | Key Parameters | Notes |
| :--- | :--- | :--- |
| **`drawColor(color)`** | `@ColorInt color` | Fills the entire active clip region with a solid color. |
| **`drawLine(x1, y1, x2, y2, paint)`** | Start `(x1, y1)`, End `(x2, y2)` | Requires `strokeWidth > 0f`. Use `drawLines(floatArray, paint)` for batch rendering. |
| **`drawRect(rectF, paint)`** | `RectF(left, top, right, bottom)` | Draws an axis-aligned rectangle. |
| **`drawRoundRect(rectF, rx, ry, paint)`** | `RectF`, X-radius `rx`, Y-radius `ry` | Draws a rectangle with elliptical/circular rounded corners. |
| **`drawCircle(cx, cy, radius, paint)`** | Center `(cx, cy)`, `radius` | Draws a circle centered at `(cx, cy)`. |
| **`drawOval(rectF, paint)`** | Bounding `RectF` | Draws an ellipse inscribed inside `rectF`. |
| **`drawArc(rectF, startAngle, sweepAngle, useCenter, paint)`** | Bounding `RectF`, angles in degrees, `useCenter: Boolean` | `useCenter = true` draws a closed **pie wedge**; `useCenter = false` draws an **open arc** (for gauges/progress rings). |
| **`drawBitmap(bitmap, left, top, paint)`** | Source `Bitmap`, top-left `(left, top)` | Composites another `Bitmap` onto the `Canvas`. Use `drawBitmap(bmp, srcRect, dstRectF, paint)` to crop and scale on the fly. |

---

## 4. Complex Vector Shapes (`android.graphics.Path`)

When basic circles and rectangles are not enough, `android.graphics.Path` records compound vector contours made of straight lines, arcs, and Bézier curves.

### Path Construction Commands
* **`moveTo(x, y)`:** Lifts the virtual pen and moves to `(x, y)` without drawing.
* **`lineTo(x, y)`:** Draws a straight line segment from the current pen position to `(x, y)`.
* **`quadTo(x1, y1, x2, y2)`:** Draws a **Quadratic Bézier curve** from the current point to `(x2, y2)` pulled toward a single control point `(x1, y1)`.
* **`cubicTo(x1, y1, x2, y2, x3, y3)`:** Draws a **Cubic Bézier curve** from the current point to `(x3, y3)` shaped by two control points `(x1, y1)` and `(x2, y2)`.
* **`close()`:** Connects the current pen position straight back to the sub-path's starting `moveTo` point, ensuring proper `strokeJoin` mitering at the seam.

```kotlin
import android.graphics.Path

val trianglePath = Path().apply {
    moveTo(400f, 100f)  // Top vertex
    lineTo(650f, 500f)  // Bottom-right vertex
    lineTo(150f, 500f)  // Bottom-left vertex
    close()             // Seamlessly closes back to (400f, 100f)
}
canvas.drawPath(trianglePath, strokePaint)
```

### Self-Intersecting Paths & `Path.FillType`
When a `Path` contains overlapping sub-paths (such as a donut ring or a 5-pointed star), `path.fillType` determines which interior regions are filled:
* **`FillType.WINDING` (Default):** Uses the non-zero winding rule; overlapping contours drawn in the same direction stay filled.
* **`FillType.EVEN_ODD`:** Alternates filled and unfilled regions on every boundary crossing—ideal for punching transparent holes inside outer shapes
(e.g., an outer circle plus an inner circle creates a hollow ring).

---

## 5. Text Rendering & Typography Metrics

Drawing text accurately on a `Canvas` requires measuring font metrics because `canvas.drawText(text, x, y, paint)` positions `y` along the **typographic baseline**—*not* the top or vertical center of the text.

```text
--------------------------------------  top (ascent max)
   _   _      _ _

  | | | | ___| | | ___                  ascent
  | |_| |/ _ \ | |/ _ \
==|  _  |  __/ | | (_) |==============  baseline (y coordinate passed to drawText)

  |_| |_|\___|_|_|\___/
             |___/                      descent
--------------------------------------  bottom (descent max)
```

### Centering Text Horizontally and Vertically
* **Horizontal Centering:** Set `paint.textAlign = Paint.Align.CENTER` and pass `centerX` as `x`.
* **Vertical Centering:** Compute the vertical offset from `paint.fontMetrics` so the visual midpoint between `ascent` and `descent` aligns with `centerY`:

```kotlin
fun drawCenteredText(canvas: Canvas, text: String, centerX: Float, centerY: Float, paint: Paint) {
    paint.textAlign = Paint.Align.CENTER
    val fm = paint.fontMetrics
    // ascent is negative (above baseline), descent is positive (below baseline)
    val baselineY = centerY - (fm.ascent + fm.descent) / 2f
    canvas.drawText(text, centerX, baselineY, paint)
}
```

---

## 6. Coordinate Transformations, State Stack & Clipping

Rather than recalculating rotated or scaled coordinates manually with trigonometry for every shape, you transform the **`Canvas` coordinate space itself**.

### The `save()` / `restore()` State Stack
Transformations (`translate`, `rotate`, `scale`, `skew`) and clipping regions are **cumulative**—calling `canvas.rotate(30f)` twice rotates by `60°`.
To isolate transformations to a single object without corrupting subsequent draw calls, push and pop the `Canvas` state stack:

```kotlin
val saveCount = canvas.save() // 1. Push current matrix & clip bounds onto stack
try {
    canvas.translate(400f, 300f) // Move origin (0, 0) to (400, 300)
    canvas.rotate(45f)           // Rotate coordinate axes 45° clockwise around new origin
    canvas.scale(1.5f, 1.5f)     // Scale axes by 1.5x
    canvas.drawRect(-50f, -50f, 50f, 50f, fillPaint)
} finally {
    canvas.restoreToCount(saveCount) // 2. Pop stack: origin, rotation & scale reset cleanly
}
```

### Explicit Affine Matrices (`android.graphics.Matrix`)
For complex chained transformations or transforming `Bitmap` objects directly, use `android.graphics.Matrix`:
* `matrix.setTranslate(dx, dy)` / `postTranslate(dx, dy)`
* `matrix.setRotate(degrees, pivotX, pivotY)` / `postRotate(...)`
* `matrix.setScale(sx, sy, pivotX, pivotY)` / `postScale(...)`
* Apply to `Canvas` via `canvas.concat(matrix)` or pass directly to `canvas.drawBitmap(bitmap, matrix, paint)`.

### Clipping Regions (`clipRect` & `clipPath`)
Clipping restricts all subsequent draw operations to a specific geometric mask (pixels outside the clip bounds are ignored):
* `canvas.clipRect(left, top, right, bottom)`: Restricts drawing to a rectangular viewport.
* `canvas.clipPath(circlePath)`: Restricts drawing to any arbitrary shape (e.g., cropping a square `Bitmap` into a circular avatar).
* `canvas.clipOutRect(...)` / `canvas.clipOutPath(...)` (API 26+): Punches a protected "do-not-draw" hole in the `Canvas`.
* Always wrap clipping inside `canvas.save()` / `canvas.restore()`, as clipping can only shrink the drawable region unless restored from the stack.

---

## 7. Shaders, Gradients & Porter-Duff Compositing

### Shaders (`android.graphics.Shader`)
Assigning a `Shader` to `paint.shader` replaces flat solid colors with procedural fills across any shape or text:

1. **`LinearGradient`:** Smooth color transition along a line segment from `(x0, y0)` to `(x1, y1)`.
2. **`RadialGradient`:** Circular color transition radiating outward from `(centerX, centerY)` over `radius`.
3. **`SweepGradient`:** Conic/angular color transition sweeping $360^\circ$ around `(cx, cy)` (ideal for color wheels and circular speedometers).
4. **`BitmapShader`:** Tiles or stretches a `Bitmap` texture across any drawn `Path`, circle, or text glyphs using `Shader.TileMode.CLAMP`, `REPEAT`, or `MIRROR`.

```kotlin
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader

val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    shader = LinearGradient(
        0f, 0f, 800f, 600f,
        intArrayOf(Color.parseColor("#FF512F"), Color.parseColor("#DD2476")),
        null, // Evenly spaced color stops
        Shader.TileMode.CLAMP
    )
}
```

### Porter-Duff Blending Modes (`PorterDuffXfermode`)
`paint.xfermode = PorterDuffXfermode(mode)` controls how source pixels being drawn (`Src`) combine mathematically with existing destination pixels already on the `Canvas` (`Dst`):

| `PorterDuff.Mode` | Visual Effect | Common Use Case |
| :--- | :--- | :--- |
| **`SRC_OVER`** | Draws `Src` on top of `Dst` (Default). | Standard layering. |
| **`SRC_IN`** | Keeps `Src` pixels **only where `Dst` is opaque**; clears everything else. | Masking a photo (`Src`) inside a star or rounded shape (`Dst`). |
| **`DST_OUT`** | Erases `Dst` wherever `Src` is opaque. | Scratch-off cards, transparent cutouts, spotlight holes. |
| **`MULTIPLY`** | Multiplies `Src` and `Dst` color channels (darkens). | Realistic drop shadows and tint overlays. |
| **`SCREEN`** | Inverts, multiplies, and inverts (brightens). | Glows, lens flares, additive light beams. |

> **Important Off-Screen Layer Rule:** `PorterDuffXfermode` operations like `SRC_IN` and `DST_OUT` read the destination alpha channel.
Always isolate multi-layer `Xfermode` compositing inside `canvas.saveLayer(bounds, null)` and `canvas.restoreToCount(layerId)`
so transparent cutouts don't accidentally punch through to the underlying window background.

---

## 8. Color Filters & Mask Filters (`ColorFilter` & `MaskFilter`)

While `Shader` generates the base pixel colors of a shape, `ColorFilter` and `MaskFilter` act as **real-time post-processing stages** attached directly to `Paint`.

### Color Transformations (`paint.colorFilter`)
`android.graphics.ColorFilter` modifies the RGBA values of every drawn primitive or `Bitmap` at render time **without mutating the underlying source `Bitmap` in memory**:

1. **`PorterDuffColorFilter(color, mode)`:** Tints an entire bitmap or vector shape with a single solid color (e.g., `PorterDuff.Mode.SRC_ATOP` to tint a monochrome icon).
2. **`LightingColorFilter(mul, add)`:** Simulates RGB lighting by multiplying each channel by `mul` (`0xRRGGBB`) and adding `add` (`0xRRGGBB`)—fast and ideal for highlighting or darkening sprites on tap.
3. **`ColorMatrixColorFilter(colorMatrix)`:** Applies a $4 \times 5$ affine transformation matrix across `[R, G, B, A]` channels in a single pass—supporting instant saturation,
hue rotation, contrast, sepia, or color inversion while drawing via `canvas.drawBitmap(bitmap, 0f, 0f, paint)`:

```kotlin
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint

val sepiaMatrix = ColorMatrix().apply {
    setSaturation(0f) // Step 1: Desaturate to grayscale
    postConcat(
        ColorMatrix(
            floatArrayOf(
                1.0f, 0.0f, 0.0f, 0f, 35f,  // Warm Red boost
                0.0f, 1.0f, 0.0f, 0f, 20f,  // Slight Green boost
                0.0f, 0.0f, 0.85f, 0f, -10f, // Reduce Blue
                0.0f, 0.0f, 0.0f, 1f, 0f
            )
        )
    )
}

val filteredPaint = Paint().apply {
    colorFilter = ColorMatrixColorFilter(sepiaMatrix)
}
```

### Alpha Edge Effects (`paint.maskFilter`)
`android.graphics.MaskFilter` modifies the **alpha channel mask** along shape boundaries before colorization:
* **`BlurMaskFilter(radius, style)`:** Blurs the edges of shapes, paths, or text to create soft ambient glows or drop shadows:
  * `Blur.NORMAL`: Blurs both inside and outside the shape edge.
  * `Blur.SOLID`: Keeps the interior solid and blurs only outward (ideal for neon glow effects).
  * `Blur.OUTER`: Draws *only* the outer blur halo, leaving the interior transparent.
  * `Blur.INNER`: Blurs strictly inside the shape boundary.
* **`paint.setShadowLayer(radius, dx, dy, shadowColor)`:** Draws a colored drop shadow offset by `(dx, dy)` behind any primitive, `Path`, or text rendered with that `Paint`.


## 🏆 Module Progress Map
- **Challenge 1: Procedural Vector Composition & `Paint` Lab**
- **Challenge 2: Coordinate Space & `Matrix` Transformation Engine**
- **Challenge 3: Multi-Layer Shader, Porter-Duff Compositing & `ColorFilter` Studio**

---
