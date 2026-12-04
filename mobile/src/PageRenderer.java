import javax.microedition.lcdui.*;
import java.util.Vector;

public class PageRenderer {

    private Vector blocks = new Vector();

    private ImageCache imageCache;

    private boolean imagesEnabled = true;

    public void configureImages(
        ImageCache cache,
        boolean enabled
    ) {

        imageCache = cache;
        imagesEnabled = enabled;
    }

    
    public Vector getVisibleImageUrls(
        int scroll,
        int viewport
    ) {

        Vector urls = new Vector();

        if (!imagesEnabled) return urls;

        int top = Math.max(0, scroll - 240);
        int bottom = scroll + viewport + 240;

        for (int i = 0; i < blocks.size(); i++) {

            PageBlock block =
                (PageBlock) blocks.elementAt(i);

            if (block.y > bottom) break;

            if (block.type != PageBlock.IMAGE)
                continue;

            if (block.y + block.height < top)
                continue;

            if (block.imageFailed)
                continue;

            if (imageCache != null &&
                imageCache.get(block.url) != null)
                continue;

            if (!urls.contains(block.url)) {

                urls.addElement(block.url);
            }
        }

        return urls;
    }

    public void resetImageFailures() {

        for (int i = 0; i < blocks.size(); i++) {

            PageBlock block =
                (PageBlock) blocks.elementAt(i);

            block.imageFailed = false;
        }
    }

public Vector getImageUrls() {

        Vector urls = new Vector();

        if (!imagesEnabled) return urls;

        for (int i = 0; i < blocks.size(); i++) {

            PageBlock block =
                (PageBlock) blocks.elementAt(i);

            if (block.type == PageBlock.IMAGE
                && block.url != null
                && !urls.contains(block.url)) {

                urls.addElement(block.url);
            }
        }

        return urls;
    }

    public void updateImage(
        String url,
        boolean failed
    ) {

        for (int i = 0; i < blocks.size(); i++) {

            PageBlock block =
                (PageBlock) blocks.elementAt(i);

            if (block.type == PageBlock.IMAGE
                && url.equals(block.url)) {

                block.imageFailed = failed;
            }
        }
    }

    private void addImage(
        String alt,
        String url
    ) {

        if (!imagesEnabled) return;

        PageBlock block = new PageBlock(
            PageBlock.IMAGE,
            alt,
            url
        );

        block.x = 8;
        block.y = contentHeight;
        block.width = layoutWidth;

        block.height = 184;

        blocks.addElement(block);

        contentHeight += block.height + 6;
    }

    private void paintImage(
        Graphics g,
        BrowserTheme theme,
        PageBlock block,
        int y
    ) {

        int width = block.width;

        int imageArea = 160;

        g.setColor(theme.card);

        g.fillRoundRect(
            block.x, y,
            width, imageArea,
            8, 8
        );

        Image image = imageCache == null
            ? null : imageCache.get(block.url);

        if (image != null) {

            int cx = block.x + width / 2;

            int iy = y +
                (imageArea - image.getHeight()) / 2;

            g.drawImage(
                image, cx, iy,
                Graphics.TOP | Graphics.HCENTER
            );

        } else {

            g.setColor(theme.secondary);
            g.setFont(normal);

            String message = block.imageFailed
                ? "Image unavailable"
                : "Loading image...";

            g.drawString(
                message,
                block.x + width / 2,
                y + 72,
                Graphics.TOP | Graphics.HCENTER
            );
        }

        String caption = block.text;

        while (caption.length() > 0 &&
            normal.stringWidth(caption) > width) {

            caption = caption.substring(
                0, caption.length() - 1
            );
        }

        g.setFont(normal);
        g.setColor(theme.secondary);

        g.drawString(
            caption,
            block.x + width / 2,
            y + 164,
            Graphics.TOP | Graphics.HCENTER
        );
    }



    private int contentHeight;

    private int layoutWidth;

    private Font normal = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_PLAIN,
        Font.SIZE_SMALL
    );

    private Font heading = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_BOLD,
        Font.SIZE_MEDIUM
    );

    private Font title = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_BOLD,
        Font.SIZE_LARGE
    );

    private Font link = Font.getFont(
        Font.FACE_SYSTEM,
        Font.STYLE_UNDERLINED,
        Font.SIZE_SMALL
    );

    public void parse(String data, int width) {

        blocks.removeAllElements();

        layoutWidth = Math.max(20, width - 18);

        contentHeight = 8;

        int start = 0;

        boolean formAdded = false;

        while (start < data.length()
            && blocks.size() < 1000) {

            int end = data.indexOf('\n', start);

            if (end < 0) end = data.length();

            String line = data.substring(start, end);

            start = end + 1;

            if (line.startsWith("TITLE|")) {

                addText(
                    PageBlock.TITLE,
                    line.substring(6),
                    null
                );

            } else if (line.startsWith("HEADING|")) {

                addText(
                    PageBlock.HEADING,
                    line.substring(8),
                    null
                );

            } else if (line.startsWith("TEXT|")) {

                addText(
                    PageBlock.TEXT,
                    line.substring(5),
                    null
                );

            } else if (line.startsWith("PARAGRAPH|")) {

                addText(
                    PageBlock.TEXT,
                    line.substring(10),
                    null
                );

                contentHeight += 6;

            } else if (line.startsWith("BULLET|")) {

                addText(
                    PageBlock.TEXT,
                    "- " + line.substring(7),
                    null
                );

            } else if (line.startsWith("ROW|")) {

                addText(
                    PageBlock.TEXT,
                    line.substring(4),
                    null
                );

            } else if (line.startsWith("LINK|")) {

                int split = line.indexOf('|', 5);

                if (split > 5) {

                    addText(
                        PageBlock.LINK,
                        line.substring(5, split),
                        line.substring(split + 1)
                    );
                }

            
} else if (line.startsWith("IMAGE|")) {

                int split = line.indexOf('|', 6);

                if (split >= 6) {

                    addImage(
                        line.substring(6, split),
                        line.substring(split + 1)
                    );
                }

            } else if (line.startsWith("DIVIDER|")) {

                PageBlock block = new PageBlock(
                    PageBlock.DIVIDER, "", null
                );

                block.x = 8;
                block.y = contentHeight;
                block.width = layoutWidth;
                block.height = 10;

                blocks.addElement(block);

                contentHeight += 10;

            } else if (line.startsWith("BREAK|")) {

                contentHeight += 8;

            } else if (line.startsWith("FORM|")
                && !formAdded) {

                addText(
                    PageBlock.FORM,
                    "[Open interactive form]",
                    null
                );

                formAdded = true;
            }
        }

        contentHeight += 12;
    }

    private Font getFont(int type) {

        if (type == PageBlock.TITLE) return title;

        if (type == PageBlock.HEADING) return heading;

        if (type == PageBlock.LINK
            || type == PageBlock.IMAGE
            || type == PageBlock.FORM) return link;

        return normal;
    }

    private void addText(
        int type,
        String value,
        String url
    ) {

        Font font = getFont(type);

        value = value.trim();

        if (value.length() == 0) return;

        int start = 0;

        while (start < value.length()
            && blocks.size() < 1000) {

            int end = start;
            int lastSpace = -1;
            int pixels = 0;

            while (end < value.length()) {

                char c = value.charAt(end);

                int next = font.charWidth(c);

                if (pixels + next > layoutWidth) {
                    break;
                }

                pixels += next;

                if (c == ' ') lastSpace = end;

                end++;
            }

            if (end == start) {

                end++;

            } else if (end < value.length()
                && lastSpace > start) {

                end = lastSpace;
            }

            String text = value.substring(
                start, end
            ).trim();

            if (text.length() > 0) {

                PageBlock block = new PageBlock(
                    type, text, url
                );

                block.x = 8;
                block.y = contentHeight;
                block.width = layoutWidth;
                block.height = font.getHeight() + 3;

                blocks.addElement(block);

                contentHeight += block.height;
            }

            start = end;

            while (start < value.length()
                && value.charAt(start) == ' ') {

                start++;
            }
        }

        contentHeight += 4;
    }

    public int getContentHeight() {

        return contentHeight;
    }

    public void paint(
        Graphics g,
        BrowserTheme theme,
        int top,
        int viewportHeight,
        int scroll
    ) {

        int bottom = top + viewportHeight;

        for (int i = 0; i < blocks.size(); i++) {

            PageBlock block =
                (PageBlock) blocks.elementAt(i);

            int y = top + block.y - scroll;

            if (y + block.height < top) continue;

            if (y >= bottom) break;

            if (block.type == PageBlock.IMAGE) {

                paintImage(g, theme, block, y);
                continue;
            }

            if (block.type == PageBlock.DIVIDER) {

                g.setColor(theme.border);

                g.drawLine(
                    block.x,
                    y + 4,
                    block.x + block.width,
                    y + 4
                );

                continue;
            }

            g.setFont(getFont(block.type));

            if (block.type == PageBlock.LINK
                || block.type == PageBlock.IMAGE
                || block.type == PageBlock.FORM) {

                g.setColor(theme.accent);

            } else {

                g.setColor(theme.text);
            }

            g.drawString(
                block.text,
                block.x,
                y,
                Graphics.TOP | Graphics.LEFT
            );
        }
    }

    public PageBlock hitTest(int x, int y) {

        for (int i = 0; i < blocks.size(); i++) {

            PageBlock block =
                (PageBlock) blocks.elementAt(i);

            if (y >= block.y
                && y < block.y + block.height
                && x >= block.x
                && x < block.x + block.width) {

                if (block.type == PageBlock.LINK
                    || block.type == PageBlock.IMAGE
                    || block.type == PageBlock.FORM) {

                    return block;
                }
            }
        }

        return null;
    }
}
