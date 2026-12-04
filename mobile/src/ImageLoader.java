import javax.microedition.lcdui.*;
import javax.microedition.io.*;
import java.io.*;
import java.util.Vector;

public class ImageLoader {

    public interface Listener {

        void imageLoaded(
            String url,
            Image image,
            int generation
        );
    }

    private Display display;
    private Listener listener;
    private ImageCache cache;

    private Vector queue = new Vector();

    private String server = "";

    private int generation = 0;

    private boolean running = false;

    public ImageLoader(
        Display display,
        Listener listener,
        ImageCache cache
    ) {

        this.display = display;
        this.listener = listener;
        this.cache = cache;
    }

    public synchronized void load(
        Vector urls,
        String server,
        int generation
    ) {

        queue.removeAllElements();

        this.server = server;
        this.generation = generation;

        for (int i = 0; i < urls.size(); i++) {

            Object url = urls.elementAt(i);

            if (!queue.contains(url)) {
                queue.addElement(url);
            }
        }

        if (!running) {

            running = true;

            new Thread(new Runnable() {

                public void run() {
                    process();
                }

            }).start();
        }
    }

    public synchronized void cancel() {

        queue.removeAllElements();
        generation++;
    }

    private void process() {

        while (true) {

            String url;
            String base;
            int token;

            synchronized (this) {

                if (queue.size() == 0) {

                    running = false;
                    return;
                }

                url = (String) queue.elementAt(0);

                queue.removeElementAt(0);

                base = server;
                token = generation;
            }

            Image image = cache.get(url);

            if (image == null) {

                try {

                    image = fetch(
                        base + "/v2/cached-image?url="
                        + encode(url)
                    );

                } catch (Exception e) {

                    image = null;

                } catch (OutOfMemoryError e) {

                    cache.clear();
                    image = null;
                }
            }

            synchronized (this) {

                if (token != generation) {
                    continue;
                }

                if (image != null) {
                    cache.put(url, image);
                }
            }

            final String resultUrl = url;
            final Image resultImage = image;
            final int resultToken = token;

            display.callSerially(new Runnable() {

                public void run() {

                    listener.imageLoaded(
                        resultUrl,
                        resultImage,
                        resultToken
                    );
                }

            });
        }
    }

    private Image fetch(String url)
        throws Exception {

        HttpConnection connection = null;
        InputStream input = null;

        try {

            connection = (HttpConnection)
                Connector.open(url);

            connection.setRequestMethod(
                HttpConnection.GET
            );

            if (connection.getResponseCode() != 200) {

                throw new IOException(
                    "Image unavailable"
                );
            }

            input = connection.openInputStream();

            ByteArrayOutputStream output =
                new ByteArrayOutputStream();

            byte[] buffer = new byte[1024];

            int count;

            while ((count = input.read(buffer)) != -1) {

                if (output.size() + count > 65536) {

                    throw new IOException(
                        "Image exceeds size limit"
                    );
                }

                output.write(buffer, 0, count);
            }

            byte[] data = output.toByteArray();

            Image image = Image.createImage(
                data, 0, data.length
            );

            if (image.getWidth() > 200 ||
                image.getHeight() > 160) {

                throw new IOException(
                    "Image dimensions exceed limit"
                );
            }

            return image;

        } finally {

            try {
                if (input != null) input.close();
            } catch (Exception e) {}

            try {
                if (connection != null)
                    connection.close();
            } catch (Exception e) {}
        }
    }

    private String encode(String value) {

        try {

            byte[] bytes = value.getBytes("UTF-8");

            StringBuffer result = new StringBuffer();

            String hex = "0123456789ABCDEF";

            for (int i = 0; i < bytes.length; i++) {

                int b = bytes[i] & 255;

                if ((b >= 65 && b <= 90) ||
                    (b >= 97 && b <= 122) ||
                    (b >= 48 && b <= 57) ||
                    b == 45 || b == 46 ||
                    b == 95 || b == 126) {

                    result.append((char) b);

                } else {

                    result.append('%');
                    result.append(hex.charAt(b >> 4));
                    result.append(hex.charAt(b & 15));
                }
            }

            return result.toString();

        } catch (Exception e) {

            return value;
        }
    }
}
