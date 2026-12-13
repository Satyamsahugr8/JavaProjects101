# 20 · Image Toolkit

> Grayscale, thumbnail and watermark images — pure JDK.

**Intermediate** · about 55 minutes

An image-processing toolkit built on the JDK's own imaging classes: it converts images to grayscale pixel by pixel, generates scaled thumbnails, and stamps a semi-transparent watermark. No third-party libraries — just BufferedImage, Graphics2D and ImageIO. It is a genuinely handy tool and a clear window into how raster images actually work.

### The mistake this avoids: Scaling an image by throwing pixels away

A thumbnail made by sampling every nth pixel looks harsh and aliased. Drawing through Graphics2D with interpolation turned on averages the pixels that get merged, which is why the output looks like a photograph rather than a screenshot of one.

## What you'll learn

- BufferedImage pixels
- Graphics2D
- ImageIO read/write
- alpha compositing

## What it does

- Pixel-level grayscale
- Scaled thumbnails
- Semi-transparent watermark
- Reads and writes PNG

## How it works

1. Load an image into a BufferedImage (or generate one).
2. Grayscale walks every pixel and replaces it with its luminance.
3. Thumbnails redraw the image smaller with Graphics2D.
4. Watermarking draws translucent text over a copy of the image.

## Files in this project

- `ImageToolkit.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/20-image-toolkit
javac *.java
java ImageToolkit
```

That runs a self-contained demo with sample data.

**Using it for real.** Pass your own arguments:

```bash
java ImageToolkit grayscale in.png out.png
```

## What to expect

The program runs a self-contained demo using sample data and prints its results, so you can confirm it works correctly the first time you run it. Nothing is installed and no external services are required.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. The grayscale conversion weights red, green and blue differently instead of averaging them. Why?
2. Why does the watermark need to know about transparency to look right?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Process a whole folder rather than one file at a time.**

> Hint: Project 06 walks a tree; the same loop works here.

**2. Keep the aspect ratio when making a thumbnail, and letterbox if asked.**

> Hint: Scale by the smaller of the two ratios.

**3. Read the orientation from the file and rotate the image the right way up.**

> Hint: Phone photos are often stored sideways with a flag saying so.

**4. Add a command line so it can be used like the other tools in this pack.**

> Hint: The Cli class from projects 04, 06 and 21 drops straight in.

## Answers

**Check 1.** The grayscale conversion weights red, green and blue differently instead of averaging them. Why?

Because the eye is far more sensitive to green than to blue, so a flat average makes greens too dark and blues too light. The weights approximate perceived brightness, which is what a person means by how light something looks.

**Check 2.** Why does the watermark need to know about transparency to look right?

Text painted at full opacity covers the picture underneath. Drawing with an alpha composite blends it, so the mark is legible and the image still shows through - the difference between a watermark and a sticker.

**Exercise 1.** Process a whole folder rather than one file at a time.

Take an input and an output folder, mirror the names, and skip anything ImageIO cannot read rather than stopping. Report at the end how many were converted and how many were skipped.

**Exercise 2.** Keep the aspect ratio when making a thumbnail, and letterbox if asked.

Compute both ratios, use the smaller, and centre the result on a background of the requested size when letterboxing. Rounding is where the off-by-one pixel borders come from - check the edges.

**Exercise 3.** Read the orientation from the file and rotate the image the right way up.

Read the orientation tag, apply the matching rotation with an AffineTransform, and clear the flag on the way out. Test with a photo taken in portrait - that is the one that usually comes out wrong.

**Exercise 4.** Add a command line so it can be used like the other tools in this pack.

Make each operation a subcommand with its own options, keep the demo when there are no arguments, and use the same exit codes as the rest of the pack. Consistency across tools is a feature.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — APIs, Media & Dev Tools.
