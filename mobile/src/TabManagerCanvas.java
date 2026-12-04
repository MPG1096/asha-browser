import javax.microedition.lcdui.*;

public class TabManagerCanvas extends Canvas {

    private AshaBrowser browser;
    private BrowserTheme theme;

    private Font small = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_PLAIN,
        Font.SIZE_SMALL
    );

    private Font bold = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_BOLD,
        Font.SIZE_SMALL
    );

    private int pressX;
    private int pressY;

    public TabManagerCanvas(AshaBrowser browser) {

        this.browser = browser;

        theme = new BrowserTheme(
            browser.isBrowserDark()
        );

        setFullScreenMode(true);
    }

    private int rowHeight() {

        return Math.max(
            1, (getHeight() - 104) / 4
        );
    }

    private String fit(
        String value, Font font, int width
    ) {

        if (font.stringWidth(value) <= width)
            return value;

        int end = value.length();

        while (end > 0 &&
            font.substringWidth(value, 0, end)
            + font.stringWidth("...") > width) {

            end--;
        }

        return value.substring(0, end) + "...";
    }

    protected void paint(Graphics g) {

        int w = getWidth();
        int h = getHeight();

        g.setColor(theme.background);
        g.fillRect(0, 0, w, h);

        g.setColor(theme.toolbar);
        g.fillRect(0, 0, w, 26);

        g.setColor(theme.toolbarText);
        g.setFont(small);

        g.drawString(
            "OPEN TABS",
            8, 6,
            Graphics.TOP | Graphics.LEFT
        );

        g.drawString(
            browser.canvasTabCount() + "/4",
            w - 8, 6,
            Graphics.TOP | Graphics.RIGHT
        );

        int rh = rowHeight();

        for (int i = 0;
            i < browser.canvasTabCount(); i++) {

            int y = 26 + i * rh;

            boolean active =
                i == browser.getActiveTabIndex();

            g.setColor(theme.card);

            g.fillRoundRect(
                6, y + 3,
                w - 12, rh - 6, 8, 8
            );

            g.setColor(
                active ? theme.accent : theme.border
            );

            g.drawRoundRect(
                6, y + 3,
                w - 12, rh - 6, 8, 8
            );

            g.setFont(bold);
            g.setColor(theme.text);

            g.drawString(
                fit(
                    browser.getTabTitle(i),
                    bold, w - 65
                ),
                14, y + 7,
                Graphics.TOP | Graphics.LEFT
            );

            g.setFont(small);
            g.setColor(theme.secondary);

            g.drawString(
                fit(
                    browser.getTabUrl(i),
                    small, w - 65
                ),
                14, y + 8 + bold.getHeight(),
                Graphics.TOP | Graphics.LEFT
            );

            g.setColor(0xDC2626);

            g.drawString(
                "X", w - 22, y + rh / 3,
                Graphics.TOP | Graphics.HCENTER
            );
        }

        g.setColor(theme.accent);

        g.fillRoundRect(
            8, h - 74,
            w - 16, 30, 8, 8
        );

        g.setColor(0xFFFFFF);
        g.setFont(small);

        g.drawString(
            browser.canvasTabCount() < 4
                ? "+ New Tab"
                : "Tab limit reached",
            w / 2, h - 66,
            Graphics.TOP | Graphics.HCENTER
        );

        g.setColor(theme.toolbar);
        g.fillRect(0, h - 40, w, 40);

        g.setColor(theme.toolbarText);

        g.drawString(
            "Back to browser",
            w / 2, h - 28,
            Graphics.TOP | Graphics.HCENTER
        );
    }

    protected void pointerPressed(int x, int y) {

        pressX = x;
        pressY = y;
    }

    protected void pointerReleased(int x, int y) {

        if (Math.abs(x - pressX) > 12 ||
            Math.abs(y - pressY) > 12) return;

        int h = getHeight();

        if (y >= h - 40) {

            browser.returnFromModernPanel();
            return;
        }

        if (y >= h - 74) {

            if (browser.canvasTabCount() < 4) {

                browser.modernNewTab();
            }

            return;
        }

        if (y < 26) return;

        int index = (y - 26) / rowHeight();

        if (index >= browser.canvasTabCount())
            return;

        if (x >= getWidth() - 40) {

            browser.modernCloseTab(index);

        } else {

            browser.modernSwitchTab(index);
        }
    }
}
