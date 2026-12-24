import java.awt.image.BufferedImage;

/**
 * Experimental capture of the original booth preview models on the render thread.
 */
public final class PhotoBoothCapture {
    private static final int HEAD = (549 << 16) | 54;
    private static final int BODY = (549 << 16) | 82;
    private static boolean requested;
    private static int reported;
    private static BufferedImage head, body;

    private PhotoBoothCapture() {}

    public static synchronized void request() {
        head = body = null;
        requested = true;
        reported = 0;
        System.out.println("[PhotoBooth] Capture requested");
    }

    public static synchronized void cancel() {
        requested = false;
        head = body = null;
    }

    public static synchronized BufferedImage[] take() {
        if (head == null || body == null) return null;
        BufferedImage[] result = {head, body};
        cancel();
        return result;
    }

    static synchronized int[] before(int id, RasteriserBase raster, int x, int y, int w, int h) {
        if (!requested || (id != HEAD && id != BODY) || w <= 0 || h <= 0 || w > 512 || h > 512) return null;
        if ((id == HEAD && head != null) || (id == BODY && body != null)) return null;
        int bit = id == HEAD ? 1 : 2;
        int[] pixels = raster.readAvatarPixels(x, y, w, h);
        if ((reported & bit) == 0) {
            reported |= bit;
            System.out.println("[PhotoBooth] Model " + (id & 65535) + " renderer=" + raster.getClass().getName() + " bounds=" + x + "," + y + " " + w + "x" + h + " pixels=" + (pixels == null ? -1 : pixels.length));
        }
        return pixels;
    }

    static synchronized void after(int id, RasteriserBase raster, int x, int y, int w, int h, int[] before) {
        if (!requested || before == null) return;
        int[] after = raster.readAvatarPixels(x, y, w, h);
        if (after == null || before.length != w * h || after.length != w * h) return;
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        boolean changed = false;
        for (int i = 0; i < after.length; i++) {
            if ((before[i] & 0xffffff) != (after[i] & 0xffffff)) {
                image.setRGB(i % w, i / w, 0xff000000 | after[i]);
                changed = true;
            }
        }
        if (!changed) return;
        System.out.println("[PhotoBooth] Captured model " + (id & 65535));
        if (id == HEAD) head = image;
        else if (id == BODY) body = image;
        if (head != null && body != null) requested = false;
    }
}
