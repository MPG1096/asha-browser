import javax.microedition.lcdui.*;

public class BrowserCanvas extends Canvas {

    private AshaBrowser browser;

    private BrowserTheme theme =
        new BrowserTheme(ThemeStore.load());

    private Font small = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_PLAIN,
        Font.SIZE_SMALL
    );

    private Font normal = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_PLAIN,
        Font.SIZE_MEDIUM
    );

    private Font bold = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_BOLD,
        Font.SIZE_MEDIUM
    );

    private Font large = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_BOLD,
        Font.SIZE_LARGE
    );

    private String[] labels = {
        "Google",
        "Wikipedia",
        "News",
        "Downloads",
        "Bookmarks",
        "Settings"
    };

    private String[] symbols = {
        "G", "W", "N", "D", "B", "S"
    };

    private int[] colors = {
        0x4285F4,
        0x475569,
        0xDC2626,
        0x16A34A,
        0xD97706,
        0x64748B
    };

    private int pressedX;
    private int pressedY;

    public BrowserCanvas(AshaBrowser browser) {

        this.browser = browser;

        setFullScreenMode(true);
    }

    public boolean isDarkTheme() {
        return theme.dark;
    }

    public void toggleTheme() {

        theme = new BrowserTheme(!theme.dark);
        ThemeStore.save(theme.dark);
        repaint();
    }

    protected void showNotify() {
        repaint();
    }

    private void fill(
        Graphics g,
        int color,
        int x,
        int y,
        int w,
        int h
    ) {

        g.setColor(color);
        g.fillRect(x, y, w, h);
    }

    private void center(
        Graphics g,
        String value,
        Font font,
        int color,
        int x,
        int y
    ) {

        g.setFont(font);
        g.setColor(color);

        g.drawString(
            value, x, y,
            Graphics.HCENTER | Graphics.TOP
        );
    }

    
    private int gridTop() {

        return 120;
    }

    private int cellHeight() {

        return Math.max(
            30,
            Math.min(
                50,
                (getHeight() - 164) / 2
            )
        );
    }

    private int recentTop() {

        return gridTop() + cellHeight() * 2 + 5;
    }

    private int visibleRecentCount() {

        int available =
            getHeight() - 40 - recentTop() - 16;

        return Math.max(
            0,
            Math.min(
                browser.recentWebsiteCount(),
                available / 18
            )
        );
    }

    private void drawRecent(Graphics g, int w) {

        int count = visibleRecentCount();

        if (count == 0) return;

        int top = recentTop();

        g.setColor(theme.border);
        g.drawLine(8, top, w - 8, top);

        g.setFont(small);
        g.setColor(theme.secondary);

        g.drawString(
            "Recently visited",
            8, top + 2,
            Graphics.TOP | Graphics.LEFT
        );

        for (int i = 0; i < count; i++) {

            String url = browser.recentWebsite(i);

            if (url.startsWith("https://")) {
                url = url.substring(8);
            } else if (url.startsWith("http://")) {
                url = url.substring(7);
            }

            while (url.length() > 0 &&
                small.stringWidth(url) > w - 20) {

                url = url.substring(
                    0, url.length() - 1
                );
            }

            g.setColor(theme.accent);

            g.drawString(
                url, 10, top + 16 + i * 18,
                Graphics.TOP | Graphics.LEFT
            );
        }
    }

    protected void paint(Graphics g) {

        int w = getWidth();
        int h = getHeight();

        fill(g, theme.background, 0, 0, w, h);

        drawHeader(g, w);
        drawAddress(g, w);
        drawBrand(g, w);
        drawShortcuts(g, w);
        drawRecent(g, w);
        drawToolbar(g, w, h);
    }

    private void drawHeader(Graphics g, int w) {

        fill(g, theme.toolbar, 0, 0, w, 26);

        g.setFont(small);
        g.setColor(theme.toolbarText);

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

        fill(g, theme.card, 0, 26, w, 38);

        g.setColor(theme.background);

        g.fillRoundRect(
            6, 31, w - 12, 28, 10, 10
        );

        g.setColor(theme.border);

        g.drawRoundRect(
            6, 31, w - 12, 28, 10, 10
        );

        g.setColor(theme.secondary);

        g.drawArc(15, 38, 10, 10, 0, 360);
        g.drawLine(23, 46, 28, 51);

        g.setFont(small);

        g.drawString(
            "Search or enter URL",
            35, 38,
            Graphics.TOP | Graphics.LEFT
        );
    }

    private void drawBrand(Graphics g, int w) {

        int top = gridTop();

        if (top < 112) return;

        int cx = w / 2;

        g.setColor(theme.accent);

        g.fillArc(cx - 15, 69, 30, 30, 0, 360);

        g.setColor(0xFFFFFF);

        g.drawArc(cx - 7, 70, 14, 28, 0, 360);
        g.drawLine(cx - 14, 84, cx + 14, 84);
        g.drawLine(cx, 70, cx, 98);

        center(
            g, "Asha", large,
            theme.text, cx, 100
        );
    }

    private void drawShortcuts(Graphics g, int w) {

        int cw = w / 3;
        int ch = cellHeight();
        int top = gridTop();

        int iconSize = Math.min(
            34, ch - small.getHeight() - 5
        );

        if (iconSize < 12) iconSize = 12;

        for (int i = 0; i < 6; i++) {

            int col = i % 3;
            int row = i / 3;

            int cx = col * cw + cw / 2;
            int y = top + row * ch;

            g.setColor(colors[i]);

            g.fillRoundRect(
                cx - iconSize / 2,
                y,
                iconSize,
                iconSize,
                9, 9
            );

            center(
                g, symbols[i], bold,
                0xFFFFFF, cx,
                y + Math.max(
                    0,
                    (iconSize - bold.getHeight()) / 2
                )
            );

            center(
                g, labels[i], small,
                theme.text, cx,
                y + iconSize + 3
            );
        }
    }

    private void drawToolbar(
        Graphics g, int w, int h
    ) {

        int y = h - 40;
        int bw = w / 5;

        fill(g, theme.toolbar, 0, y, w, 40);

        String[] buttons = {
            "<", ">", "Home",
            "" + browser.canvasTabCount(),
            "Menu"
        };

        for (int i = 0; i < 5; i++) {

            center(
                g,
                buttons[i],
                small,
                theme.toolbarText,
                i * bw + bw / 2,
                y + 12
            );
        }
    }

    protected void pointerPressed(int x, int y) {

        pressedX = x;
        pressedY = y;
    }

    protected void pointerReleased(int x, int y) {

        if (Math.abs(x - pressedX) > 15 ||
            Math.abs(y - pressedY) > 15) {

            return;
        }

        int w = getWidth();
        int h = getHeight();

        if (y >= 26 && y < 64) {

            browser.canvasAddress();
            return;
        }

        if (y >= h - 40) {

            int index = Math.min(
                4, x * 5 / w
            );

            browser.canvasToolbar(index);
            return;
        }

        
        int recentY = recentTop() + 16;

        if (y >= recentY &&
            y < recentY + visibleRecentCount() * 18) {

            browser.openRecentWebsite(
                (y - recentY) / 18
            );

            return;
        }

        int top = gridTop();
        int ch = cellHeight();

        if (y >= top && y < top + ch * 2) {

            int col = Math.min(2, x * 3 / w);
            int row = (y - top) / ch;

            int index = row * 3 + col;

            if (index >= 0 && index < 6) {

                browser.canvasShortcut(index);
            }
        }
    }

    protected void keyPressed(int keyCode) {

        if (keyCode == KEY_NUM0) {

            browser.canvasAddress();

        } else if (keyCode == KEY_STAR) {

            toggleTheme();
        }
    }
}
