# Changelog

All notable changes to this fork are documented here.

## Unreleased

### Added

- `DrawingModel`: Swing-free stroke list, active stroke, brush radius and
  colour, undo/redo stacks, clear and validation.
- `BrushStroke`: standalone stroke with start point, radius, colour, path and
  point count.
- `StrokeRenderer`: shared stroke painting for the canvas and exports.
- `DrawingExporter`: headless PNG rendering with a configurable background and
  `.png` extension normalisation.
- Toolbar actions for Undo, Redo, Clear and Save PNG.
- Keyboard shortcuts: Ctrl+Z undo, Ctrl+Y / Ctrl+Shift+Z redo, Ctrl+S save.
- Black and orange brush colours.
- Plain-JVM test suite (105 checks) with `scripts/test.ps1` and
  `scripts/test.sh`.
- `docs/ARCHITECTURE.md` and this changelog.

### Changed

- `Draw` delegates mouse handling, brush settings and painting to the model,
  renderer and exporter instead of owning mutable strokes itself.
- README rewritten with build, controls, tests and module layout.

### Fixed

- Painting and exported PNGs now share one rendering path and keep strokes
  across repaints (earlier fixes retained).
- Null models, null colours, invalid radii and invalid image dimensions are
  rejected with clear exceptions.
