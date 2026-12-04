import javax.microedition.lcdui.*;

public class ImageViewerCanvas extends Canvas {

    private Display display;
    private Displayable previous;
    private Image image;
    private String caption;

    public ImageViewerCanvas(
        Display display,
        Displayable previous,
        Image image,
        String caption
    ) {

        this.display = display;
        this.previous = previous;
        this.image = image;
        this.caption = caption;

        setFullScreenMode(true);
    }

    protected void paint(Graphics g) {

        int w = getWidth();
        int h = getHeight();

        g.setColor(0x101010);
        g.fillRect(0, 0, w, h);

        g.drawImage(
            image,
            w / 2,
            (h - image.getHeight()) / 2,
            Graphics.TOP | Graphics.HCENTER
        );

        Font font = Font.getFont(
            Font.FACE_SYSTEM,
            Font.STYLE_PLAIN,
            Font.SIZE_SMALL
        );

        g.setFont(font);
        g.setColor(0xFFFFFF);

        String label = caption;

        while (label.length() > 0 &&
            font.stringWidth(label) > w - 16) {

            label = label.substring(
                0, label.length() - 1
            );
        }

        g.drawString(
            label, w / 2, 10,
            Graphics.TOP | Graphics.HCENTER
        );

        g.drawString(
            image.getWidth() + " x "
            + image.getHeight(),
            w / 2, h - 65,
            Graphics.TOP | Graphics.HCENTER
        );

        g.setColor(0x263548);
        g.fillRect(0, h - 40, w, 40);

        g.setColor(0xFFFFFF);

        g.drawString(
            "Back",
            w / 2, h - 28,
            Graphics.TOP | Graphics.HCENTER
        );
    }

    protected void pointerReleased(int x, int y) {

        if (y >= getHeight() - 40) {
            display.setCurrent(previous);
        }
    }

    protected void keyPressed(int keyCode) {

        display.setCurrent(previous);
    }
}
