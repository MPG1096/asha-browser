import java.util.Timer;
import java.util.TimerTask;
import javax.microedition.lcdui.*;

public class WebPageCanvas extends Canvas implements ImageLoader.Listener {

    private AshaBrowser browser;

    private ImageCache imageCache =
        new ImageCache();

    private ImageLoader imageLoader;

    private int imageGeneration = 0;

    private int lastImageScroll = -10000;

    private void updateVisibleImages() {

        if (!browser.browserImagesEnabled()) return;

        if (Math.abs(scroll - lastImageScroll) < 100)
            return;

        lastImageScroll = scroll;

        startImages();
    }



    public void imageLoaded(
        String url,
        Image image,
        int generation
    ) {

        if (generation != imageGeneration) {
            return;
        }

        renderer.updateImage(
            url, image == null
        );

        repaint();
    }

    public void cancelImages() {

        imageGeneration++;

        if (imageLoader != null) {
            imageLoader.cancel();
        }
    }

    public int getImageCacheBytes() {

        return imageCache.getUsedBytes();
    }

    public int getCachedImageCount() {

        return imageCache.size();
    }

    private void startImages() {

        imageGeneration++;

        if (imageLoader == null) {

            imageLoader = new ImageLoader(
                browser.getBrowserDisplay(),
                this,
                imageCache
            );
        }

        imageLoader.load(
            renderer.getVisibleImageUrls(
                scroll, viewportHeight()
            ),
            browser.getBackendServer(),
            imageGeneration
        );
    }

    private void openImage(PageBlock block) {

        Image image = imageCache.get(block.url);

        if (image == null) {

            renderer.resetImageFailures();

            startImages();
            return;
        }

        Display display =
            browser.getBrowserDisplay();

        display.setCurrent(
            new ImageViewerCanvas(
                display,
                this,
                image,
                block.text
            )
        );
    }



    private PageRenderer renderer =
        new PageRenderer();

    private BrowserTheme theme =
        new BrowserTheme(false);

    private Font small = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_PLAIN,
        Font.SIZE_SMALL
    );

    private String pageData = "";
    private String url = "";

    private int scroll = 0;

    private Timer scrollTimer;

    private TimerTask momentumTask;

    private int momentumGeneration = 0;

    private int velocity = 0;

    private int lastDragY;

    private long lastDragTime;

    public int getScrollPosition() {

        return scroll;
    }

    public void restoreScrollPosition(int value) {

        stopMomentum();

        scroll = value;

        clampScroll();
        lastImageScroll = -10000;
        updateVisibleImages();


        clampScroll();
        repaint();
    }

    public void clearImageCache() {

        cancelImages();
        imageCache.clear();
        repaint();
    }

    private void stopMomentum() {

        momentumGeneration++;

        if (momentumTask != null) {

            momentumTask.cancel();
            momentumTask = null;
        }

        if (scrollTimer != null) {

            scrollTimer.cancel();
            scrollTimer = null;
        }

        velocity = 0;
    }

    private void startMomentum(int speed) {

        stopMomentum();

        velocity = Math.max(
            -40, Math.min(40, speed)
        );

        if (Math.abs(velocity) < 2) return;

        final int token = momentumGeneration;

        scrollTimer = new Timer();

        momentumTask = new TimerTask() {

            public void run() {

                browser.getBrowserDisplay()
                    .callSerially(new Runnable() {

                    public void run() {

                        if (token != momentumGeneration) {
                            return;
                        }

                        if (browser.getBrowserDisplay()
                            .getCurrent() != WebPageCanvas.this) {

                            stopMomentum();
                            return;
                        }

                        int previous = scroll;

                        scroll += velocity;

                        clampScroll();
                        updateVisibleImages();


                        clampScroll();

                        velocity = velocity * 85 / 100;

                        repaint();

                        if (Math.abs(velocity) < 2 ||
                            scroll == previous) {

                            stopMomentum();
                        }
                    }
                });
            }
        };

        scrollTimer.schedule(
            momentumTask, 40, 40
        );
    }

    protected void hideNotify() {

        stopMomentum();
    }



    private int pressX;
    private int pressY;

    private int initialScroll;

    private boolean dragging;

    private static final int HEADER = 26;
    private static final int ADDRESS = 36;
    private static final int TOOLBAR = 40;

    public WebPageCanvas(AshaBrowser browser) {

        this.browser = browser;

        setFullScreenMode(true);
    }

    public void setPage(
        String data,
        String url,
        boolean dark
    ) {

        stopMomentum();
        pageData = data;
        this.url = url;

        theme = new BrowserTheme(dark);

        scroll = 0;

        renderer.configureImages(
            imageCache,
            browser.browserImagesEnabled()
        );

        renderer.parse(data, getWidth());
        lastImageScroll = scroll;

        startImages();

        repaint();
    }

    protected void sizeChanged(int w, int h) {

        if (renderer != null) {

            renderer.parse(pageData, w);
            clampScroll();
        }
    }

    private int contentTop() {

        return HEADER + ADDRESS;
    }

    private int viewportHeight() {

        return Math.max(
            1,
            getHeight() - contentTop() - TOOLBAR
        );
    }

    private int maxScroll() {

        return Math.max(
            0,
            renderer.getContentHeight()
            - viewportHeight()
        );
    }

    private void clampScroll() {

        scroll = Math.max(
            0,
            Math.min(scroll, maxScroll())
        );
    }

    private String shorten(
        String value,
        int width
    ) {

        if (small.stringWidth(value) <= width) {

            return value;
        }

        int end = value.length();

        while (end > 0 &&
            small.substringWidth(
                value, 0, end
            ) + small.stringWidth("...") > width) {

            end--;
        }

        return value.substring(0, end) + "...";
    }

    protected void showNotify() {

        theme = new BrowserTheme(
            browser.isBrowserDark()
        );

        repaint();
    }

    protected void paint(Graphics g) {

        int w = getWidth();
        int h = getHeight();

        g.setColor(theme.background);
        g.fillRect(0, 0, w, h);

        g.setClip(
            0,
            contentTop(),
            w,
            viewportHeight()
        );

        renderer.paint(
            g,
            theme,
            contentTop(),
            viewportHeight(),
            scroll
        );

        g.setClip(0, 0, w, h);

        drawHeader(g, w);

        drawAddress(g, w);

        drawToolbar(g, w, h);

        drawScrollbar(g, w);
    }

    private void drawHeader(Graphics g, int w) {

        g.setColor(theme.toolbar);
        g.fillRect(0, 0, w, HEADER);

        g.setColor(theme.toolbarText);
        g.setFont(small);

        g.drawString(
            "ASHA BROWSER",
            8, 6,
            Graphics.TOP | Graphics.LEFT
        );

        g.drawString(
            "3.0.5",
            w - 8, 6,
            Graphics.TOP | Graphics.RIGHT
        );
    }

    private void drawAddress(Graphics g, int w) {

        g.setColor(theme.card);

        g.fillRect(
            0, HEADER, w, ADDRESS
        );

        g.setColor(theme.background);

        g.fillRoundRect(
            5, HEADER + 5,
            w - 44, 26, 8, 8
        );

        g.setColor(theme.text);
        g.setFont(small);

        String label = url;

        if (label.startsWith("https://")) {

            label = label.substring(8);

        } else if (label.startsWith("http://")) {

            label = label.substring(7);
        }

        g.drawString(
            shorten(label, w - 60),
            12, HEADER + 10,
            Graphics.TOP | Graphics.LEFT
        );

        g.setColor(theme.accent);

        g.drawArc(
            w - 28,
            HEADER + 9,
            16, 16, 40, 300
        );

        g.drawLine(
            w - 13, HEADER + 8,
            w - 13, HEADER + 16
        );

        g.drawLine(
            w - 13, HEADER + 16,
            w - 21, HEADER + 16
        );
    }

    private void drawToolbar(
        Graphics g, int w, int h
    ) {

        int y = h - TOOLBAR;

        g.setColor(theme.toolbar);
        g.fillRect(0, y, w, TOOLBAR);

        String[] buttons = {
            "<", ">", "Home",
            "" + browser.canvasTabCount(),
            "Menu"
        };

        g.setColor(theme.toolbarText);
        g.setFont(small);

        for (int i = 0; i < 5; i++) {

            g.drawString(
                buttons[i],
                (i * w / 5)
                + (w / 10),
                y + 12,
                Graphics.TOP | Graphics.HCENTER
            );
        }
    }

    private void drawScrollbar(Graphics g, int w) {

        int total = renderer.getContentHeight();

        int view = viewportHeight();

        if (total <= view) return;

        int thumb = Math.max(
            12, view * view / total
        );

        int offset =
            scroll * (view - thumb)
            / Math.max(1, maxScroll());

        g.setColor(theme.border);

        g.fillRect(
            w - 4,
            contentTop(),
            3,
            view
        );

        g.setColor(theme.secondary);

        g.fillRoundRect(
            w - 4,
            contentTop() + offset,
            3,
            thumb,
            3, 3
        );
    }

    protected void pointerPressed(int x, int y) {

        stopMomentum();

        lastDragY = y;

        lastDragTime = System.currentTimeMillis();


        pressX = x;
        pressY = y;

        initialScroll = scroll;

        dragging = false;
    }

    protected void pointerDragged(int x, int y) {

        if (pressY < contentTop()
            || pressY >= getHeight() - TOOLBAR) {

            return;
        }

        if (Math.abs(y - pressY) > 5
            || Math.abs(x - pressX) > 8) {

            dragging = true;
        }

        if (dragging) {

            
            long now = System.currentTimeMillis();

            long elapsed = now - lastDragTime;

            if (elapsed > 0) {

                velocity = (int) (
                    (lastDragY - y) * 40L / elapsed
                );

                velocity = Math.max(
                    -40, Math.min(40, velocity)
                );
            }

            lastDragY = y;
            lastDragTime = now;

            scroll = initialScroll + pressY - y;

            clampScroll();
            updateVisibleImages();


            clampScroll();

            repaint();
        }
    }

    protected void pointerReleased(int x, int y) {

        if (dragging) {

            long elapsed =
                System.currentTimeMillis()
                - lastDragTime;

            if (elapsed < 120) {

                startMomentum(velocity);
            }

            return;
        }



        if (dragging
            || Math.abs(x - pressX) > 8
            || Math.abs(y - pressY) > 8) {

            return;
        }

        int w = getWidth();
        int h = getHeight();

        if (y >= HEADER && y < contentTop()) {

            if (x >= w - 38) {

                browser.canvasRefresh();

            } else {

                browser.canvasAddress();
            }

            return;
        }

        if (y >= h - TOOLBAR) {

            browser.canvasToolbar(
                Math.min(4, x * 5 / w)
            );

            return;
        }

        if (y >= contentTop()) {

            PageBlock block = renderer.hitTest(
                x,
                y - contentTop() + scroll
            );

            if (block != null) {

                if (block.type == PageBlock.LINK) {

                    browser.canvasOpenLink(block.url);

                } else if (
                    block.type == PageBlock.IMAGE
                ) {

                    openImage(block);


                } else {

                    browser.canvasClassicPage();
                }
            }
        }
    }

    protected void keyPressed(int keyCode) {

        int action = 0;

        try {
            action = getGameAction(keyCode);
        } catch (Exception e) {}

        if (action == UP) {

            scroll -= 35;

        } else if (action == DOWN) {

            scroll += 35;

        } else if (keyCode == KEY_NUM0) {

            browser.canvasAddress();

        } else if (keyCode == KEY_STAR) {

            theme = new BrowserTheme(!theme.dark);
        }

        clampScroll();

        repaint();
    }
}
