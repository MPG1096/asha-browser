import javax.microedition.lcdui.*;

public class BrowserMenuCanvas extends Canvas {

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
        Font.SIZE_MEDIUM
    );

    private String[] labels = {
        "Search", "Page", "New Tab",
        "Saved", "History", "Files",
        "Settings", "Theme", "Memory",
        "Classic", "Exit", "Clear Cache"
    };

    private String[] symbols = {
        "?", "P", "+",
        "B", "H", "D",
        "S", "T", "M",
        "C", "X", "R"
    };

    private int pressX;
    private int pressY;

    public BrowserMenuCanvas(AshaBrowser browser) {

        this.browser = browser;

        theme = new BrowserTheme(
            browser.isBrowserDark()
        );

        setFullScreenMode(true);
    }

    private int cellHeight() {

        return Math.max(
            1, (getHeight() - 66) / 4
        );
    }

    protected void paint(Graphics g) {

        int w = getWidth();
        int h = getHeight();

        g.setColor(theme.background);
        g.fillRect(0, 0, w, h);

        g.setColor(theme.toolbar);
        g.fillRect(0, 0, w, 26);

        g.setFont(small);
        g.setColor(theme.toolbarText);

        g.drawString(
            "BROWSER MENU", w / 2, 6,
            Graphics.TOP | Graphics.HCENTER
        );

        int cw = w / 3;
        int ch = cellHeight();

        for (int i = 0; i < labels.length; i++) {

            int x = (i % 3) * cw;
            int y = 26 + (i / 3) * ch;

            g.setColor(theme.card);

            g.fillRoundRect(
                x + 4, y + 4,
                cw - 8, ch - 8, 10, 10
            );

            g.setFont(bold);
            g.setColor(theme.accent);

            g.drawString(
                symbols[i],
                x + cw / 2,
                y + 7,
                Graphics.TOP | Graphics.HCENTER
            );

            g.setFont(small);
            g.setColor(theme.text);

            g.drawString(
                labels[i],
                x + cw / 2,
                y + ch - small.getHeight() - 7,
                Graphics.TOP | Graphics.HCENTER
            );
        }

        g.setColor(theme.toolbar);
        g.fillRect(0, h - 40, w, 40);

        g.setFont(small);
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

        if (y >= getHeight() - 40) {

            browser.returnFromModernPanel();
            return;
        }

        if (y < 26) return;

        int col = Math.min(
            2, x * 3 / getWidth()
        );

        int row = (y - 26) / cellHeight();

        int index = row * 3 + col;

        if (index >= 0 &&
            index < labels.length) {

            browser.modernMenuAction(index);
        }
    }
}
