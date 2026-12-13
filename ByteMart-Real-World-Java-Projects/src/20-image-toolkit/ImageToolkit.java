import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.*;
import java.util.Comparator;

public class ImageToolkit {

    static BufferedImage grayscale(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                Color c = new Color(src.getRGB(x, y));
                int lum = (int) (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue());
                out.setRGB(x, y, new Color(lum, lum, lum).getRGB());
            }
        }
        return out;
    }

    static BufferedImage thumbnail(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    static BufferedImage watermark(BufferedImage src, String text) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(14, src.getWidth() / 12)));
        g.drawString(text, 20, src.getHeight() - 20);
        g.dispose();
        return out;
    }

    static BufferedImage gradient(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                img.setRGB(x, y, new Color(x * 255 / w, y * 255 / h, 140).getRGB());
        return img;
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 3) {
            BufferedImage in = ImageIO.read(new File(args[1]));
            BufferedImage out = switch (args[0]) {
                case "grayscale" -> grayscale(in);
                case "thumbnail" -> thumbnail(in, 160, 120);
                case "watermark" -> watermark(in, "ByteMart");
                default -> throw new IllegalArgumentException("Unknown op: " + args[0]);
            };
            ImageIO.write(out, "png", new File(args[2]));
            System.out.println(args[0] + " -> " + args[2] + " (" + out.getWidth() + "x" + out.getHeight() + ")");
            return;
        }

        // No args: generate an image and run every operation on it.
        Path dir = Files.createTempDirectory("imgkit");
        BufferedImage base = gradient(400, 300);
        write(base, dir.resolve("gradient.png"));
        System.out.println("Generated gradient        : 400x300");

        BufferedImage gray = grayscale(base);
        write(gray, dir.resolve("gray.png"));
        System.out.println("Grayscale written         : " + gray.getWidth() + "x" + gray.getHeight());

        BufferedImage thumb = thumbnail(base, 100, 75);
        write(thumb, dir.resolve("thumb.png"));
        System.out.println("Thumbnail written         : " + thumb.getWidth() + "x" + thumb.getHeight());

        BufferedImage marked = watermark(base, "ByteMart");
        Path markedPath = dir.resolve("watermarked.png");
        write(marked, markedPath);
        System.out.println("Watermarked written       : " + Files.size(markedPath) + " bytes on disk");

        try (var w = Files.walk(dir)) {
            w.sorted(Comparator.reverseOrder()).forEach(p -> { try { Files.delete(p); } catch (Exception e) {} });
        }
        System.out.println("All operations succeeded.");
    }

    private static void write(BufferedImage img, Path path) throws Exception {
        ImageIO.write(img, "png", path.toFile());
    }
}
