# 44 · Swing Stopwatch

Start, stop and reset - driven by a Swing Timer.

A stopwatch with start, stop and reset, driven by a javax.swing.Timer that ticks on the UI thread. It teaches the right way to do periodic updates in a GUI - not a background thread poking the UI, but a Timer that fires safely on the event dispatch thread.

## Run

```bash
cd src/44-swing-stopwatch
javac SwingStopwatch.java && java SwingStopwatch
```

> This is a Swing GUI app — run it on a machine with a desktop.
