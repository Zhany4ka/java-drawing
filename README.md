# Java Drawing

A small Swing sketch pad with a configurable brush, a few colours, undo/clear
and PNG export. The drawing state, renderer and exporter are plain Java classes
that can be tested without a display.

## Features

- Draw dots and strokes with the left mouse button
- Red, green, blue, black and orange brush colours (applied to the next stroke)
- Adjustable brush radius from 1 to 50 pixels
- Undo removes the last stroke, Redo restores it; Clear removes everything
- Save PNG exports the current canvas as an image
- Keyboard shortcuts: Ctrl+Z undo, Ctrl+Y or Ctrl+Shift+Z redo, Ctrl+S save

## Requirements

- JDK 17 or newer (developed and tested on Java 26)

## Build and run

```sh
javac -encoding UTF-8 -d out Draw.java
java -cp out Draw
```

`javac` compiles the other drawing classes referenced by `Draw.java`
automatically. The window title is `Smooth Drawing Program`. Click to place a
dot or drag with the left mouse button to draw a line. The right mouse button
is ignored. Colour and radius changes apply to the next stroke; drawings remain
visible when the window repaints or resizes.

## Tests

The suite uses only the JDK (no JUnit download) and runs headlessly:

```sh
./scripts/test.ps1          # Windows PowerShell
sh scripts/test.sh          # Linux / macOS
```

or manually:

```sh
javac -encoding UTF-8 -d out/test-classes *.java tests/*.java
java -cp out/test-classes TestRunner
```

The 105 checks cover individual strokes, the drawing model (stroke lifecycle,
brush settings, undo/redo history, clear, validation), panel mouse wiring and
painting, keyboard/action bindings, and PNG export (image dimensions,
background, strokes, layering, file writing and extension handling).

## Project layout

| File | Responsibility |
| --- | --- |
| `Draw.java` | Swing panel, mouse handling and toolbar; application entry point |
| `DrawingModel.java` | Stroke list, active stroke and brush settings; no Swing |
| `BrushStroke.java` | One stroke: start point, radius, colour and path |
| `StrokeRenderer.java` | Paints model strokes onto any `Graphics2D` |
| `DrawingExporter.java` | Renders a model to an image and writes PNG files |
| `tests/` | Plain-JVM test classes and `TestRunner` |
| `scripts/` | Cross-platform compile-and-test scripts |

No external libraries are used. No personal data is collected or transmitted;
`Save PNG` writes only the file you choose on your machine.
