import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import javax.imageio.ImageIO;

// Private opcode 82: ordered, byte-length-framed avatar chunks.
public final class PhotoBoothUpload {
    private static byte[] payload;
    private static int offset, sequence;
    private static long deadline;
    private static boolean waiting;
    private PhotoBoothUpload() {}

    static void click(int hash) {
        if ((hash >>> 16) != 549) return;
        System.out.println("[PhotoBooth] Button " + (hash & 65535));
        switch (hash & 65535) {
            case 13: cancel(); break;
            case 31: if (!waiting) cancel(); break;
            case 35: if (waiting) break; cancel(); PhotoBoothCapture.request(); redraw(); break;
            case 33:
                if (waiting) break;
                payload = null; offset = sequence = 0;
                waiting = true; deadline = System.currentTimeMillis() + 45000L;
                redraw(); break;
        }
    }
    private static void redraw() {
        for (int child : new int[]{54, 82}) {
            Component component = InterfaceList.getComponent((549 << 16) | child);
            if (component != null) InterfaceList.redraw(component);
        }
    }
    static void cancel() {
        waiting = false; payload = null; offset = sequence = 0;
        PhotoBoothCapture.cancel();
    }
    static void tick() {
        if (!waiting) return;
        if (System.currentTimeMillis() > deadline) { System.out.println("[PhotoBooth] Upload timeout, offset=" + offset); cancel(); return; }
        if (payload == null) {
            BufferedImage[] images = PhotoBoothCapture.take();
            if (images == null) { redraw(); return; }
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                DataOutputStream data = new DataOutputStream(bytes);
                for (BufferedImage image : images) {
                    ByteArrayOutputStream png = new ByteArrayOutputStream();
                    if (!ImageIO.write(image, "png", png)) throw new IllegalStateException("PNG writer unavailable");
                    data.writeInt(png.size()); png.writeTo(data);
                }
                payload = bytes.toByteArray();
                System.out.println("[PhotoBooth] Encoded PNG payload: " + payload.length + " bytes");
                if (payload.length > 524288) { cancel(); return; }
            } catch (Exception ex) { ex.printStackTrace(); cancel(); return; }
        }
        for (int i = 0; i < 1 && offset < payload.length && Protocol.outboundBuffer.pos < 2500; i++) {
            int count = Math.min(252, payload.length - offset);
            Protocol.writeOpcode(ClientProt.PHOTO_UPLOAD);
            Protocol.outboundBuffer.p1(count + 3);
            Protocol.outboundBuffer.p2(sequence++);
            Protocol.outboundBuffer.p1(offset + count == payload.length ? 1 : 0);
            for (int j = 0; j < count; j++) Protocol.outboundBuffer.p1(payload[offset++] & 255);
        }
        if (offset == payload.length) { System.out.println("[PhotoBooth] Queued " + sequence + " chunks, " + offset + " bytes"); cancel(); }
    }
}
