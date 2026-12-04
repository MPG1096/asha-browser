import javax.microedition.lcdui.Image;
import java.util.Hashtable;
import java.util.Vector;

public class ImageCache {

    private Hashtable images = new Hashtable();
    private Vector order = new Vector();

    private int usedBytes = 0;

    private static final int MAX_BYTES = 768 * 1024;
    private static final int MAX_IMAGES = 5;

    private int estimate(Image image) {

        return image.getWidth()
            * image.getHeight() * 4;
    }

    public synchronized Image get(String url) {

        Image image = (Image) images.get(url);

        if (image != null) {

            order.removeElement(url);
            order.addElement(url);
        }

        return image;
    }

    public synchronized void put(
        String url, Image image
    ) {

        int size = estimate(image);

        if (size > MAX_BYTES) return;

        Image old = (Image) images.remove(url);

        if (old != null) {

            usedBytes -= estimate(old);
            order.removeElement(url);
        }

        while (order.size() > 0 &&
            (usedBytes + size > MAX_BYTES ||
             order.size() >= MAX_IMAGES)) {

            String key =
                (String) order.elementAt(0);

            Image removed =
                (Image) images.remove(key);

            order.removeElementAt(0);

            if (removed != null) {
                usedBytes -= estimate(removed);
            }
        }

        images.put(url, image);
        order.addElement(url);

        usedBytes += size;
    }

    public synchronized void clear() {

        images.clear();
        order.removeAllElements();

        usedBytes = 0;
    }

    public synchronized int getUsedBytes() {
        return usedBytes;
    }

    public synchronized int size() {
        return images.size();
    }
}
