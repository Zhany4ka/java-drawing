# Architecture

The sketch pad is deliberately split into a Swing-free model and a thin Swing
view so most behaviour can be tested in a headless JVM.

## Layers

| Layer | Class | Responsibility |
| --- | --- | --- |
| Model | `BrushStroke` | One stroke: start point, radius, colour, point count and `Path2D` |
| Model | `DrawingModel` | Ordered strokes, active stroke, brush radius/colour, undo/redo, clear |
| Renderer | `StrokeRenderer` | Paints all model strokes onto a `Graphics2D` |
| View | `Draw` | Mouse listeners, toolbar and repaint scheduling |
| Export | `DrawingExporter` | Renders the model to a `BufferedImage` and writes PNG |

`Draw` never manipulates strokes directly: mouse events call
`DrawingModel.beginStroke`/`extendStroke`/`endStroke`, the toolbar updates
brush settings and calls `undo()`/`clear()`, and `paintComponent` delegates to
`StrokeRenderer`.

## Coordinates and drawing

- Coordinates are component pixels with the origin at the top-left and y
  increasing downwards.
- `beginStroke` captures the current radius and colour. Later changes to the
  brush affect only new strokes.
- Starting a stroke while another is active ends the previous one first.
- `extendStroke` is ignored when no stroke is active.
- `undo` removes the most recent stroke; if that stroke was active the model
  leaves drawing state. It returns `false` when there is nothing to undo and
  pushes the removed stroke onto the redo stack.
- `redo` restores the most recently undone stroke in original order and
  returns `false` when there is nothing to redo.
- `beginStroke` (a new stroke) and `clear` discard the redo history.
- `clear` removes all strokes and ends the active one.

Rendering paints a filled circle at the start point and strokes the `Path2D`
with a round-cap, round-join `BasicStroke` of width `radius * 2`. The canvas and
the exporter call the same `StrokeRenderer.paint`, so an exported image matches
the panel drawing at the same size (white/selected background, same stroke
width and antialiasing).

## Export

`DrawingExporter.render(model, width, height)` validates dimensions and returns
an RGB `BufferedImage` with a white background. An overload accepts a custom
background colour. `writePng` writes the image with `ImageIO`; the toolbar
normalises the chosen filename with `withPngExtension` and reports write errors
in a dialog.

## Tests

`tests/TestRunner` runs plain-Java suites and prints the number of checks:

- `BrushStrokeTest` — validation, getters, path segments, independence;
- `DrawingModelTest` — defaults, brush validation, stroke lifecycle, undo,
  redo, redo invalidation, clear, read-only stroke list;
- `DrawPanelTest` — left/right mouse wiring and headless painting into an
  image;
- `DrawingExporterTest` — argument validation, blank/custom backgrounds,
  stroke and layer rendering, off-canvas strokes, PNG signature and reload;
- `ShortcutTest` — undo/redo action handlers, Ctrl+Z/Ctrl+Y/Ctrl+Shift+Z/Ctrl+S
  input-map bindings and save-action registration.

`scripts/test.ps1` and `scripts/test.sh` compile the production sources and
tests into `out/test-classes` and run `TestRunner`. `out/` and `*.class` are
ignored.

## Possible extensions

- Redo stack and keyboard shortcuts (Ctrl+Z / Ctrl+S)
- Persistence of strokes or a custom binary format
- A status bar showing stroke count and zoom
- A headless CLI that renders a saved stroke list to PNG
