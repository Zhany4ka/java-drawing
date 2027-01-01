/** Runs the plain-JVM test suites and exits non-zero on failure. */
public final class TestRunner {
    private TestRunner() {
    }

    public static void main(String[] args) {
        int total = 0;
        total += DrawingModelTest.run();
        total += BrushStrokeTest.run();
        total += DrawPanelTest.run();
        total += DrawingExporterTest.run();
        total += ShortcutTest.run();
        System.out.println("All tests passed (" + total + " checks)");
    }
}
