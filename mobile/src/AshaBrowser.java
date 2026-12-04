import javax.microedition.io.file.*;
import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.io.*;
import javax.microedition.rms.*;
import java.io.*;
import java.util.*;

public class AshaBrowser extends MIDlet
    implements CommandListener, ItemCommandListener {

    private Display display;
    private Form home;
    private Form page;
    private TextField server;
    private TextField address;

    private List linkList;
    private List historyList;
    private List bookmarkList;

    private Vector links = new Vector();
    private Vector history = new Vector();
    private Vector bookmarks = new Vector();
    private Hashtable shortcuts = new Hashtable();

    private int position = -1;
    private String currentUrl = "";
    private String currentTitle = "";
    private boolean loading = false;
    private boolean imagesEnabled = true;

    private Command toggleImages =
        new Command("Toggle Images", Command.SCREEN, 9);


    private Command enterUrl =
        new Command("Enter URL", Command.SCREEN, 1);

    private Command go =
        new Command("Go", Command.OK, 1);
    private Command back =
        new Command("Back", Command.BACK, 1);
    private Command forward =
        new Command("Forward", Command.SCREEN, 2);
    private Command refresh =
        new Command("Refresh", Command.SCREEN, 3);
    private Command homeCmd =
        new Command("Home", Command.SCREEN, 4);
    private Command linksCmd =
        new Command("Links", Command.SCREEN, 1);
    private Command historyCmd =
        new Command("History", Command.SCREEN, 5);
    private Command bookmarksCmd =
        new Command("Bookmarks", Command.SCREEN, 6);
    private Command saveCmd =
        new Command("Add Bookmark", Command.SCREEN, 7);
    private Command ping =
        new Command("Test WiFi", Command.SCREEN, 8);
    private Command exit =
        new Command("Exit", Command.EXIT, 9);
    private Command openLink =
        new Command("Open", Command.ITEM, 1);
    private Command close =
        new Command("Close", Command.BACK, 1);
    private Command remove =
        new Command("Delete", Command.SCREEN, 2);

    public void startApp() {
        if (home != null) return;

        display = Display.getDisplay(this);
        readBookmarks();

        home = new Form("Asha Browser 3.0.5");

        home.append("ASHA BROWSER\n");
        home.append("Search and explore the web\n");

        address = new TextField(
            "Search or URL", "", 500, TextField.ANY
        );

        server = new TextField(
            "Backend Server",
            "http://192.168.1.38:8081",
            150, TextField.ANY
        );

        home.append(address);

        addShortcut("Google",
            "https://www.google.com");
        addShortcut("Wikipedia",
            "https://en.wikipedia.org");
        addShortcut("News",
            "https://www.bbc.com/news");
        addShortcut("Hacker News",
            "https://news.ycombinator.com");
        addShortcut("DuckDuckGo",
            "https://html.duckduckgo.com/html/");

        home.append(server);
        loadBrowserSettings();
        loadBrowsingHistory();
        home.addCommand(settingsCmd);
        home.addCommand(modernHomeCmd);
        initializeTabs();
        home.addCommand(tabsCmd);
        home.addCommand(memoryCmd);
        loadGlobalHistory();

        if (globalHistory.size() == 0) {

            for (int i = history.size() - 1;
                 i >= 0 && globalHistory.size() < 50; i--) {

                String url = (String) history.elementAt(i);

                if (!globalHistory.contains(url)) {
                    globalHistory.addElement(url);
                }
            }

            saveGlobalHistory();
        }

        home.addCommand(globalHistoryCmd);


        home.addCommand(downloadsCmd);
        home.addCommand(storageTestCmd);


        home.addCommand(go);
        home.addCommand(historyCmd);
        home.addCommand(bookmarksCmd);
        home.addCommand(ping);
        home.addCommand(exit);

        home.setCommandListener(this);
        showCanvasHome();
    }

    private void addShortcut(String name, String url) {
        StringItem item = new StringItem(
            "", name, Item.HYPERLINK
        );

        item.setDefaultCommand(openLink);
        item.setItemCommandListener(this);
        shortcuts.put(item, url);
        home.append(item);
    }

    public void pauseApp() {}

    public void destroyApp(boolean unconditional) {}

    public void commandAction(Command c, Item item) {
        if (c == submitWebForm) {

            WebForm form = (WebForm) submitForms.get(item);

            if (form != null) {
                navigate(form.buildUrl());
            }

            return;
        }

        if (c == openLink) {
            String url = (String) shortcuts.get(item);

            if (url != null) {
                navigate(url);
            }
        }
    }

    public void commandAction(Command c, Displayable d) {

        if (c == clearCacheCmd) {

            clearBrowserCache();

            showMemoryInfo();

            return;
        }



        if (c == modernPageCmd) {

            modernRendering = true;
            showModernPage();
            return;
        }



        if (c == modernHomeCmd) {

            showCanvasHome();
            return;
        }

        if (c == canvasBackCmd) {

            showCanvasHome();
            return;
        }

        if (d == canvasAddressBox &&
            c == canvasGoCmd) {

            canvasNavigate(
                canvasAddressBox.getString()
            );

            return;
        }

        if (d == canvasMenuList &&
            c == List.SELECT_COMMAND) {

            selectCanvasMenu(
                canvasMenuList.getSelectedIndex()
            );

            return;
        }


        if (c == memoryCmd) {
            showMemoryInfo();
            return;
        }


        if (c == globalHistoryCmd) {

            showGlobalHistory();
            return;
        }

        if (d == globalHistoryList &&
            c == List.SELECT_COMMAND) {

            int index =
                globalHistoryList.getSelectedIndex();

            if (index >= 0) {

                navigate(
                    (String) globalHistory.elementAt(index)
                );
            }

            return;
        }



        if (c == tabsCmd) {
            showTabs();
            return;
        }

        if (c == newTabCmd) {
            createBrowserTab();
            return;
        }

        if (c == tabsBackCmd) {

            display.setCurrent(
                page != null ? page : home
            );

            return;
        }

        if (d == tabsList) {

            int index = tabsList.getSelectedIndex();

            if (c == closeTabCmd) {

                closeBrowserTab(index);

            } else if (c == switchTabCmd ||
                       c == List.SELECT_COMMAND) {

                switchBrowserTab(index);
            }

            return;
        }



        if (c == downloadsCmd) {
            showDownloadManager();
            return;
        }

        if (c == startDownloadCmd) {
            startFileDownload();
            return;
        }

        if (c == cancelDownloadCmd) {

            downloadCancelled = true;

            downloadStatus.setText(
                "Cancelling..."
            );

            return;
        }

        if (c == downloadHomeCmd) {
            display.setCurrent(home);
            return;
        }


        if (c == storageTestCmd) {
            testStorageSupport();
            return;
        }


        if (c == settingsCmd) {
            showBrowserSettings();
            return;
        }

        if (c == saveSettingsCmd) {
            clearBrowserCache();

            String value =
                settingsServer.getString().trim();

            if (!value.startsWith("http://")
                && !value.startsWith("https://")) {

                Alert alert = new Alert(
                    "Invalid Server",
                    "Enter a valid server URL.",
                    null,
                    AlertType.ERROR
                );

                display.setCurrent(alert, settingsForm);
                return;
            }

            while (value.endsWith("/")) {
                value = value.substring(
                    0, value.length() - 1
                );
            }

            server.setString(value);

            imagesEnabled =
                settingsImages.getSelectedIndex() == 0;

            saveBrowserSettings();

            display.setCurrent(home);
            return;
        }

        if (c == clearHistoryCmd) {
            globalHistory.removeAllElements();
            saveGlobalHistory();

            for (int i = 0; i < browserTabs.size(); i++) {

                BrowserTab tab =
                    (BrowserTab) browserTabs.elementAt(i);

                tab.navigation.removeAllElements();
                tab.index = -1;
            }


            history.removeAllElements();
            position = -1;

            saveBrowsingHistory();
            showBrowserSettings();
            return;
        }



        if (c == exit) {
            notifyDestroyed();

        } else if (c == go) {
            String value = address.getString().trim();

            if (value.length() == 0) return;

            if ("asha:test".equals(value) || "asha:forms".equals(value) || value.startsWith("http://")
                || value.startsWith("https://")) {

                navigate(value);

            } else if (value.indexOf('.') >= 0
                && value.indexOf(' ') < 0) {

                navigate("https://" + value);

            } else {
                navigate(
                    "https://html.duckduckgo.com/html/?q="
                    + encode(value)
                );
            }

        } else if (c == enterUrl) {

            display.setCurrent(home);
            display.setCurrentItem(address);

        } else if (c == homeCmd) {
            display.setCurrent(home);

        } else if (c == close) {
            display.setCurrent(
                page == null ? home : page
            );

        } else if (c == back) {
            if (!loading && position > 0) {
                position--;
                loadPage((String)
                    history.elementAt(position));
            } else {
                display.setCurrent(home);
            }

        } else if (c == forward) {
            if (!loading
                && position + 1 < history.size()) {

                position++;
                loadPage((String)
                    history.elementAt(position));
            }

        } else if (c == toggleImages) {
            imagesEnabled = !imagesEnabled;
            saveBrowserSettings();

            if (currentUrl.length() > 0 && !loading) {
                loadPage(currentUrl);
            }

        } else if (c == refresh) {
            invalidateCurrentPage();
            if (currentUrl.length() > 0)
                loadPage(currentUrl);

        } else if (c == linksCmd) {
            showLinks();

        } else if (c == historyCmd) {
            showHistory();

        } else if (c == bookmarksCmd) {
            showBookmarks();

        } else if (c == saveCmd) {
            saveBookmark();

        } else if (c == ping) {
            testConnection();

        } else if (c == remove && d == bookmarkList) {
            int index = bookmarkList.getSelectedIndex();

            if (index >= 0) {
                bookmarks.removeElementAt(index);
                writeBookmarks();
                showBookmarks();
            }

        } else if (c == List.SELECT_COMMAND) {

            if (d == linkList) {
                int index = linkList.getSelectedIndex();

                if (index >= 0)
                    navigate((String)
                        links.elementAt(index));

            } else if (d == historyList) {
                int index = historyList.getSelectedIndex();

                if (!loading && index >= 0) {
                    position = index;
                    loadPage((String)
                        history.elementAt(index));
                }

            } else if (d == bookmarkList) {
                int index = bookmarkList.getSelectedIndex();

                if (index >= 0)
                    navigate((String)
                        bookmarks.elementAt(index));
            }
        }
    }

    private void navigate(String url) {
        if (loading) return;

        while (history.size() > position + 1)
            history.removeElementAt(history.size() - 1);

        history.addElement(url);

        if (history.size() > 100)
            history.removeElementAt(0);

        position = history.size() - 1;
        loadPage(url);
    }

    private void loadPage(final String url) {

        if (webPageCanvas != null) {
            webPageCanvas.cancelImages();
        }

        recordGlobalVisit(url);
        saveBrowsingHistory();
        if (loading) return;

        loading = true;
        currentUrl = url;
        address.setString(
            url.length() > 500
                ? url.substring(0, 500) : url
        );

        final Form wait = new Form("Loading...");
        wait.append("Connecting to website...\n");
        wait.append(url);
        display.setCurrent(wait);

        
        String cached = pageCache.get(url);

        if (cached != null) {

            loading = false;
            renderPage(cached);
            return;
        }

        final String endpoint = server.getString()
            + ("asha:test".equals(url)
                ? "/v2/test-page"
                : "asha:forms".equals(url)
                    ? "/v3/test-form"

                : "/v3/browse?url=" + encode(url));

        new Thread(new Runnable() {
            public void run() {
                String response;

                try {
                    response = fetch(endpoint);
                } catch (Exception e) {
                    response = "TITLE|Error\nTEXT|"
                        + e.toString();
                }

                final String data = response;

                display.callSerially(new Runnable() {
                    public void run() {
                        loading = false;
                        renderPage(data);
                    }
                });
            }
        }).start();
    }

    private void renderPage(String data) {

        if (currentUrl.startsWith("http://") ||
            currentUrl.startsWith("https://")) {

            if (data.startsWith("TITLE|") &&
                !data.startsWith("TITLE|Error") &&
                data.indexOf("\nURL|") >= 0) {

                pageCache.put(currentUrl, data);
            }
        }


        lastPageData = data;
        activeForm = null;
        submitForms.clear();

        page = new Form("Asha Browser 3.0.5");

        final Vector imageUrls = new Vector();
        final Vector imageItems = new Vector();
        links.removeAllElements();

        shortcuts.clear();

        for (int i = 0; i < home.size(); i++) {
            Item item = home.get(i);

            if (item instanceof StringItem) {
                String name = ((StringItem) item).getText();

                if ("Google".equals(name))
                    shortcuts.put(item, "https://www.google.com");
                else if ("Wikipedia".equals(name))
                    shortcuts.put(item, "https://en.wikipedia.org");
                else if ("News".equals(name))
                    shortcuts.put(item, "https://www.bbc.com/news");
                else if ("Hacker News".equals(name))
                    shortcuts.put(item, "https://news.ycombinator.com");
                else if ("DuckDuckGo".equals(name))
                    shortcuts.put(item, "https://html.duckduckgo.com/html/");
            }
        }

        linkList = new List(
            "Website Links", List.IMPLICIT
        );

        currentTitle = currentUrl;
        int start = 0;

        while (start < data.length()) {

            int end = data.indexOf('\n', start);

            if (end < 0) end = data.length();

            String line = data.substring(start, end);
            start = end + 1;

            if (line.startsWith("TITLE|")) {

                currentTitle = line.substring(6);

                StringItem heading = new StringItem(
                    "", currentTitle + "\n"
                );

                heading.setFont(Font.getFont(
                    Font.FACE_SYSTEM,
                    Font.STYLE_BOLD,
                    Font.SIZE_MEDIUM
                ));

                page.append(heading);

            } else if (line.startsWith("URL|")) {

                currentUrl = line.substring(4);

                if (position >= 0
                    && position < history.size()) {

                    history.setElementAt(
                        currentUrl, position
                    );
                }

            } else if (
                line.startsWith("FORM|") ||
                line.startsWith("INPUT|") ||
                line.startsWith("HIDDEN|") ||
                line.startsWith("SELECT|") ||
                line.startsWith("SUBMIT|")
            ) {

                renderWebForm(line);

            } else if (line.startsWith("HEADING|")) {

                appendHeading(line.substring(8));

            } else if (line.startsWith("PARAGRAPH|")) {

                page.append(line.substring(10) + "\\n");

            } else if (line.startsWith("BULLET|")) {

                page.append("- " + line.substring(7));

            } else if (line.startsWith("ROW|")) {

                StringItem row = new StringItem(
                    "", line.substring(4)
                );

                row.setFont(Font.getFont(
                    Font.FACE_SYSTEM,
                    Font.STYLE_PLAIN,
                    Font.SIZE_SMALL
                ));

                page.append(row);

            } else if (line.startsWith("BREAK|")) {

                page.append("\\n");

            } else if (line.startsWith("DIVIDER|")) {

                page.append("------------------------");

            } else if (line.startsWith("TEXT|")) {

                page.append(line.substring(5));
                page.append("\n\n");

            } else if (line.startsWith("IMAGE|")) {

                int split = line.indexOf('|', 6);

                if (split > 6 && imagesEnabled) {

                    String alt = line.substring(6, split);
                    String imageUrl = line.substring(split + 1);

                    ImageItem imageItem = new ImageItem(
                        alt, null,
                        Item.LAYOUT_CENTER,
                        "Loading image..."
                    );

                    page.append(imageItem);
                    imageUrls.addElement(imageUrl);
                    imageItems.addElement(imageItem);
                }

            } else if (line.startsWith("LINK|")) {

                int split = line.indexOf('|', 5);

                if (split > 5) {

                    String name =
                        line.substring(5, split);

                    String url =
                        line.substring(split + 1);

                    links.addElement(url);
                    linkList.append(name, null);

                    StringItem item = new StringItem(
                        "", name, Item.HYPERLINK
                    );

                    item.setDefaultCommand(openLink);
                    item.setItemCommandListener(this);

                    shortcuts.put(item, url);
                    page.append(item);
                }
            }
        }

        page.setTitle(currentTitle.length() > 40
            ? currentTitle.substring(0, 40)
            : currentTitle);

        page.addCommand(back);
        page.addCommand(forward);
        page.addCommand(refresh);
        page.addCommand(settingsCmd);
        page.addCommand(modernHomeCmd);
        page.addCommand(modernPageCmd);
        page.addCommand(tabsCmd);
        page.addCommand(memoryCmd);
        page.addCommand(globalHistoryCmd);
        page.addCommand(downloadsCmd);
        page.addCommand(enterUrl);
        page.addCommand(toggleImages);
        page.addCommand(homeCmd);
        page.addCommand(linksCmd);
        page.addCommand(saveCmd);
        page.addCommand(historyCmd);
        page.addCommand(bookmarksCmd);
        page.setCommandListener(this);

        linkList.addCommand(close);
        linkList.setCommandListener(this);

        if (modernRendering) {
            showModernPage();
        } else {
            display.setCurrent(page);
        }

        if (imagesEnabled && imageUrls.size() > 0) {
            if (!modernRendering) {
                loadImages(page, imageUrls, imageItems);
            }
        }
    }

    private void showLinks() {
        if (linkList != null)
            display.setCurrent(linkList);
    }

    private void showHistory() {
        historyList = new List(
            "History", List.IMPLICIT
        );

        for (int i = 0; i < history.size(); i++) {
            historyList.append(
                (String) history.elementAt(i), null
            );
        }

        historyList.addCommand(close);
        historyList.setCommandListener(this);
        display.setCurrent(historyList);
    }

    private void showBookmarks() {
        bookmarkList = new List(
            "Bookmarks", List.IMPLICIT
        );

        for (int i = 0; i < bookmarks.size(); i++) {
            bookmarkList.append(
                (String) bookmarks.elementAt(i), null
            );
        }

        bookmarkList.addCommand(close);
        bookmarkList.addCommand(remove);
        bookmarkList.setCommandListener(this);
        display.setCurrent(bookmarkList);
    }

    private void saveBookmark() {
        if (currentUrl.length() == 0) return;

        if (!bookmarks.contains(currentUrl)) {
            bookmarks.addElement(currentUrl);
            writeBookmarks();
        }

        Alert alert = new Alert(
            "Bookmark", "Bookmark saved.",
            null, AlertType.INFO
        );

        alert.setTimeout(1500);
        display.setCurrent(alert, page);
    }

    private void readBookmarks() {
        RecordStore store = null;

        try {
            store = RecordStore.openRecordStore(
                "AshaBookmarks", true
            );

            RecordEnumeration records =
                store.enumerateRecords(null, null, false);

            while (records.hasNextElement()) {
                bookmarks.addElement(
                    new String(records.nextRecord(), "UTF-8")
                );
            }

            records.destroy();

        } catch (Exception e) {
        } finally {
            try {
                if (store != null)
                    store.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void writeBookmarks() {
        RecordStore store = null;

        try {
            try {
                RecordStore.deleteRecordStore(
                    "AshaBookmarks"
                );
            } catch (Exception e) {}

            store = RecordStore.openRecordStore(
                "AshaBookmarks", true
            );

            for (int i = 0; i < bookmarks.size(); i++) {
                byte[] data = ((String)
                    bookmarks.elementAt(i))
                    .getBytes("UTF-8");

                store.addRecord(data, 0, data.length);
            }

        } catch (Exception e) {
        } finally {
            try {
                if (store != null)
                    store.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void testConnection() {
        if (loading) return;

        loading = true;

        final String endpoint =
            server.getString() + "/ping";

        new Thread(new Runnable() {
            public void run() {
                String result;

                try {
                    result = fetch(endpoint);
                } catch (Exception e) {
                    result = e.toString();
                }

                final String message = result;

                display.callSerially(new Runnable() {
                    public void run() {
                        loading = false;

                        Alert alert = new Alert(
                            "Connection Test",
                            message, null, AlertType.INFO
                        );

                        alert.setTimeout(Alert.FOREVER);
                        display.setCurrent(alert, home);
                    }
                });
            }
        }).start();
    }

    private String fetch(String url) throws Exception {

        HttpConnection conn = null;
        InputStream input = null;

        try {
            conn = (HttpConnection) Connector.open(url);
            conn.setRequestMethod(HttpConnection.GET);

            int status = conn.getResponseCode();

            if (status != 200)
                throw new IOException("HTTP " + status);

            input = conn.openInputStream();

            ByteArrayOutputStream output =
                new ByteArrayOutputStream();

            byte[] buffer = new byte[512];
            int count;

            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);

                if (output.size() >= 48000) break;
            }

            return new String(
                output.toByteArray(), "UTF-8"
            );

        } finally {
            try {
                if (input != null) input.close();
            } catch (Exception e) {}

            try {
                if (conn != null) conn.close();
            } catch (Exception e) {}
        }
    }


    private void loadImages(
        final Form targetPage,
        final Vector urls,
        final Vector items
    ) {
        final String base = server.getString();

        new Thread(new Runnable() {
            public void run() {

                for (int i = 0; i < urls.size(); i++) {

                    final ImageItem item =
                        (ImageItem) items.elementAt(i);

                    try {
                        String url =
                            (String) urls.elementAt(i);

                        final Image image = fetchImage(
                            base + "/v2/cached-image?url="
                            + encode(url)
                        );

                        display.callSerially(new Runnable() {
                            public void run() {
                                if (page == targetPage
                                    && imagesEnabled) {
                                    item.setImage(image);
                                }
                            }
                        });

                    } catch (Exception e) {

                        display.callSerially(new Runnable() {
                            public void run() {
                                item.setAltText(
                                    "Image unavailable"
                                );
                            }
                        });
                    }
                }
            }
        }).start();
    }

    private Image fetchImage(String url)
        throws Exception {

        HttpConnection conn = null;
        InputStream input = null;

        try {
            conn = (HttpConnection) Connector.open(url);
            conn.setRequestMethod(HttpConnection.GET);

            if (conn.getResponseCode() != 200) {
                throw new IOException("Image unavailable");
            }

            input = conn.openInputStream();

            ByteArrayOutputStream output =
                new ByteArrayOutputStream();

            byte[] buffer = new byte[512];
            int count;

            while ((count = input.read(buffer)) != -1) {

                if (output.size() + count > 65536) {
                    throw new IOException("Image too large");
                }

                output.write(buffer, 0, count);
            }

            byte[] data = output.toByteArray();

            return Image.createImage(
                data, 0, data.length
            );

        } finally {

            try {
                if (input != null) input.close();
            } catch (Exception e) {}

            try {
                if (conn != null) conn.close();
            } catch (Exception e) {}
        }
    }


    private void appendHeading(String text) {

        StringItem heading = new StringItem("", text);

        heading.setFont(Font.getFont(
            Font.FACE_SYSTEM,
            Font.STYLE_BOLD,
            Font.SIZE_MEDIUM
        ));

        heading.setLayout(
            Item.LAYOUT_NEWLINE_BEFORE |
            Item.LAYOUT_NEWLINE_AFTER
        );

        page.append(heading);
    }


    private WebForm activeForm;

    private Hashtable submitForms = new Hashtable();

    private Command submitWebForm =
        new Command("Submit", Command.ITEM, 1);

    private class WebForm {

        String action;
        Vector names = new Vector();
        Vector fields = new Vector();
        Vector choices = new Vector();

        WebForm(String action) {
            this.action = action;
        }

        void add(String name, Object field, Vector values) {
            names.addElement(name);
            fields.addElement(field);
            choices.addElement(
                values == null ? new Vector() : values
            );
        }

        String buildUrl() {

            StringBuffer result = new StringBuffer();

            for (int i = 0; i < names.size(); i++) {

                Object field = fields.elementAt(i);
                String value = "";

                if (field instanceof TextField) {

                    value = ((TextField) field).getString();

                } else if (field instanceof ChoiceGroup) {

                    int index =
                        ((ChoiceGroup) field).getSelectedIndex();

                    Vector values =
                        (Vector) choices.elementAt(i);

                    if (index >= 0 && index < values.size()) {
                        value = (String) values.elementAt(index);
                    }

                } else {
                    value = (String) field;
                }

                if (result.length() > 0) {
                    result.append('&');
                }

                result.append(
                    encode((String) names.elementAt(i))
                );

                result.append('=');
                result.append(encode(value));
            }

            String base = action;

            int fragment = base.indexOf('#');

            if (fragment >= 0) {
                base = base.substring(0, fragment);
            }

            int query = base.indexOf('?');

            if (query >= 0) {
                base = base.substring(0, query);
            }

            return base + "?" + result.toString();
        }
    }

    private Vector splitRecord(String value, char separator) {

        Vector parts = new Vector();

        int start = 0;

        while (true) {

            int end = value.indexOf(separator, start);

            if (end < 0) {
                parts.addElement(value.substring(start));
                break;
            }

            parts.addElement(value.substring(start, end));
            start = end + 1;
        }

        return parts;
    }

    private String decodeField(String value) {

        try {

            ByteArrayOutputStream out =
                new ByteArrayOutputStream();

            for (int i = 0; i < value.length(); i++) {

                char c = value.charAt(i);

                if (c == '%' && i + 2 < value.length()) {

                    int n = Integer.parseInt(
                        value.substring(i + 1, i + 3), 16
                    );

                    out.write(n);
                    i += 2;

                } else {
                    out.write((int) c);
                }
            }

            return new String(
                out.toByteArray(), "UTF-8"
            );

        } catch (Exception e) {
            return value;
        }
    }

    private void renderWebForm(String line) {

        Vector parts = splitRecord(line, '|');

        String type = (String) parts.elementAt(0);

        if ("FORM".equals(type) && parts.size() >= 2) {

            activeForm = new WebForm(
                decodeField((String) parts.elementAt(1))
            );

            return;
        }

        if (activeForm == null) return;

        if ("INPUT".equals(type) && parts.size() >= 4) {

            String name = decodeField(
                (String) parts.elementAt(1)
            );

            String label = decodeField(
                (String) parts.elementAt(2)
            );

            String value = decodeField(
                (String) parts.elementAt(3)
            );

            if (value.length() > 500) {
                value = value.substring(0, 500);
            }

            TextField field = new TextField(
                label, value, 500, TextField.ANY
            );

            page.append(field);
            activeForm.add(name, field, null);

        } else if ("HIDDEN".equals(type)
                   && parts.size() >= 3) {

            activeForm.add(
                decodeField((String) parts.elementAt(1)),
                decodeField((String) parts.elementAt(2)),
                null
            );

        } else if ("SELECT".equals(type)
                   && parts.size() >= 4) {

            String name = decodeField(
                (String) parts.elementAt(1)
            );

            String label = decodeField(
                (String) parts.elementAt(2)
            );

            ChoiceGroup group = new ChoiceGroup(
                label, Choice.POPUP
            );

            Vector options = splitRecord(
                (String) parts.elementAt(3), ','
            );

            Vector values = new Vector();

            int selected = 0;

            for (int i = 0; i < options.size(); i++) {

                Vector option = splitRecord(
                    (String) options.elementAt(i), ':'
                );

                if (option.size() < 3) continue;

                values.addElement(
                    decodeField((String) option.elementAt(0))
                );

                group.append(
                    decodeField((String) option.elementAt(1)),
                    null
                );

                if ("1".equals(option.elementAt(2))) {
                    selected = group.size() - 1;
                }
            }

            if (group.size() > 0) {

                group.setSelectedIndex(selected, true);
                page.append(group);
                activeForm.add(name, group, values);
            }

        } else if ("SUBMIT".equals(type)) {

            StringItem button = new StringItem(
                "", "Submit", Item.BUTTON
            );

            button.setDefaultCommand(submitWebForm);
            button.setItemCommandListener(this);

            submitForms.put(button, activeForm);
            page.append(button);

            activeForm = null;
        }
    }


    private Command settingsCmd =
        new Command("Settings", Command.SCREEN, 8);

    private Command saveSettingsCmd =
        new Command("Save Settings", Command.OK, 1);

    private Command clearHistoryCmd =
        new Command("Clear History", Command.SCREEN, 8);

    private Form settingsForm;
    private TextField settingsServer;
    private ChoiceGroup settingsImages;

    private void saveBrowserSettings() {

        RecordStore rs = null;

        try {
            rs = RecordStore.openRecordStore(
                "AshaSettings", true
            );

            String data = server.getString() + "\n"
                + (imagesEnabled ? "1" : "0");

            byte[] bytes = data.getBytes("UTF-8");

            if (rs.getNumRecords() == 0) {
                rs.addRecord(bytes, 0, bytes.length);
            } else {
                rs.setRecord(1, bytes, 0, bytes.length);
            }

        } catch (Exception e) {
            System.out.println(e.toString());
        } finally {
            try {
                if (rs != null) rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void loadBrowserSettings() {

        RecordStore rs = null;

        try {
            rs = RecordStore.openRecordStore(
                "AshaSettings", false
            );

            String data = new String(
                rs.getRecord(1), "UTF-8"
            );

            int split = data.indexOf('\n');

            if (split >= 0) {

                String savedServer =
                    data.substring(0, split);

                if (savedServer.length() <= 150) {
                    server.setString(savedServer);
                }

                imagesEnabled =
                    "1".equals(data.substring(split + 1));
            }

        } catch (Exception e) {
        } finally {
            try {
                if (rs != null) rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void saveBrowsingHistory() {

        RecordStore rs = null;

        try {

            ByteArrayOutputStream bytes =
                new ByteArrayOutputStream();

            DataOutputStream out =
                new DataOutputStream(bytes);

            int start = Math.max(0, history.size() - 50);

            out.writeInt(history.size() - start);

            for (int i = start; i < history.size(); i++) {
                out.writeUTF(
                    (String) history.elementAt(i)
                );
            }

            out.flush();

            byte[] data = bytes.toByteArray();

            rs = RecordStore.openRecordStore(
                "AshaHistory", true
            );

            if (rs.getNumRecords() == 0) {
                rs.addRecord(data, 0, data.length);
            } else {
                rs.setRecord(1, data, 0, data.length);
            }

        } catch (Exception e) {
            System.out.println(e.toString());
        } finally {
            try {
                if (rs != null) rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void loadBrowsingHistory() {

        RecordStore rs = null;

        try {

            rs = RecordStore.openRecordStore(
                "AshaHistory", false
            );

            DataInputStream input =
                new DataInputStream(
                    new ByteArrayInputStream(
                        rs.getRecord(1)
                    )
                );

            int count = input.readInt();

            history.removeAllElements();

            for (int i = 0; i < count && i < 50; i++) {
                history.addElement(input.readUTF());
            }

            position = history.size() - 1;

        } catch (Exception e) {
        } finally {
            try {
                if (rs != null) rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void showBrowserSettings() {

        settingsForm = new Form("Browser Settings");

        settingsServer = new TextField(
            "Backend Server",
            server.getString(),
            150,
            TextField.ANY
        );

        settingsImages = new ChoiceGroup(
            "Image Loading",
            Choice.EXCLUSIVE
        );

        settingsImages.append("Enabled", null);
        settingsImages.append("Disabled", null);

        settingsImages.setSelectedIndex(
            imagesEnabled ? 0 : 1, true
        );

        settingsForm.append(settingsServer);
        settingsForm.append(settingsImages);

        settingsForm.append(
            "History: " + history.size() + " pages"
        );

        settingsForm.addCommand(saveSettingsCmd);
        settingsForm.addCommand(clearHistoryCmd);
        settingsForm.addCommand(close);

        settingsForm.setCommandListener(this);

        display.setCurrent(settingsForm);
    }


    private Command storageTestCmd =
        new Command("Storage Test", Command.SCREEN, 9);

    private void testStorageSupport() {

        String result;

        try {

            Class.forName(
                "javax.microedition.io.file.FileConnection"
            );

            result = "JSR-75 FileConnection is available.";

            String version = System.getProperty(
                "microedition.io.file.FileConnection.version"
            );

            result += " Version: " + version;

        } catch (Exception e) {

            result = "FileConnection unavailable: "
                + e.toString();
        }

        Alert alert = new Alert(
            "Storage Compatibility",
            result,
            null,
            AlertType.INFO
        );

        alert.setTimeout(Alert.FOREVER);

        display.setCurrent(alert, home);
    }


    private Command downloadsCmd =
        new Command("Downloads", Command.SCREEN, 7);

    private Command startDownloadCmd =
        new Command("Download", Command.OK, 1);

    private Command cancelDownloadCmd =
        new Command("Cancel", Command.STOP, 1);

    private Command downloadHomeCmd =
        new Command("Home", Command.BACK, 2);

    private Form downloadForm;
    private Form progressForm;

    private TextField downloadUrl;
    private TextField downloadName;
    private ChoiceGroup storageChoice;

    private Gauge downloadGauge;
    private StringItem downloadStatus;

    private Vector storageRoots = new Vector();
    private Vector completedDownloads = new Vector();

    private volatile boolean downloadRunning = false;
    private volatile boolean downloadCancelled = false;

    private static final int MAX_DOWNLOAD =
        5 * 1024 * 1024;

    private void showDownloadManager() {

        if (downloadRunning) {
            display.setCurrent(progressForm);
            return;
        }

        downloadForm = new Form("Download Manager");

        downloadUrl = new TextField(
            "File URL",
            currentUrl.length() <= 1000 ? currentUrl : "",
            1000,
            TextField.ANY
        );

        downloadName = new TextField(
            "Save as",
            "download.txt",
            80,
            TextField.ANY
        );

        storageChoice = new ChoiceGroup(
            "Storage",
            Choice.POPUP
        );

        storageRoots.removeAllElements();

        try {

            Enumeration roots =
                FileSystemRegistry.listRoots();

            while (roots.hasMoreElements()) {

                String root =
                    (String) roots.nextElement();

                storageRoots.addElement(root);
                storageChoice.append(root, null);
            }

        } catch (Exception e) {

            downloadForm.append(
                "Storage error: " + e.toString()
            );
        }

        downloadForm.append(downloadUrl);
        downloadForm.append(downloadName);

        if (storageRoots.size() > 0) {

            downloadForm.append(storageChoice);
            downloadForm.addCommand(startDownloadCmd);

        } else {

            downloadForm.append(
                "No accessible storage found."
            );
        }

        downloadForm.append("\nMaximum file size: 5 MB\n");

        if (completedDownloads.size() > 0) {

            downloadForm.append("\nCompleted downloads:\n");

            for (int i = 0;
                 i < completedDownloads.size(); i++) {

                downloadForm.append(
                    (String) completedDownloads.elementAt(i)
                    + "\n"
                );
            }
        }

        downloadForm.addCommand(downloadHomeCmd);
        downloadForm.setCommandListener(this);

        display.setCurrent(downloadForm);
    }

    private boolean validFilename(String name) {

        if (name.length() == 0 ||
            name.equals(".") ||
            name.equals("..")) {
            return false;
        }

        for (int i = 0; i < name.length(); i++) {

            char c = name.charAt(i);

            boolean valid =
                (c >= 'a' && c <= 'z') ||
                (c >= 'A' && c <= 'Z') ||
                (c >= '0' && c <= '9') ||
                c == '.' || c == '-' || c == '_';

            if (!valid) return false;
        }

        return true;
    }

    private void startFileDownload() {

        if (downloadRunning) return;

        final String url =
            downloadUrl.getString().trim();

        final String filename =
            downloadName.getString().trim();

        if (!url.startsWith("https://") &&
            !url.startsWith("http://")) {

            showDownloadAlert("Enter a valid file URL.");
            return;
        }

        if (!validFilename(filename)) {

            showDownloadAlert(
                "Use letters, numbers, dots, "
                + "hyphens or underscores in filenames."
            );

            return;
        }

        int index = storageChoice.getSelectedIndex();

        if (index < 0) {
            showDownloadAlert("Select storage.");
            return;
        }

        final String root =
            (String) storageRoots.elementAt(index);

        final String base = server.getString();

        downloadRunning = true;
        downloadCancelled = false;

        progressForm = new Form("Downloading");

        progressForm.append(filename);

        downloadGauge = new Gauge(
            "Progress", false, 100, 0
        );

        downloadStatus = new StringItem(
            "", "Connecting..."
        );

        progressForm.append(downloadGauge);
        progressForm.append(downloadStatus);

        progressForm.addCommand(cancelDownloadCmd);
        progressForm.setCommandListener(this);

        display.setCurrent(progressForm);

        new Thread(new Runnable() {

            public void run() {

                performDownload(
                    base, url, root, filename
                );
            }

        }).start();
    }

    private void showDownloadAlert(String message) {

        Alert alert = new Alert(
            "Download Manager",
            message,
            null,
            AlertType.INFO
        );

        alert.setTimeout(Alert.FOREVER);

        display.setCurrent(alert, downloadForm);
    }

    private void updateDownloadProgress(
        final int percent,
        final String message
    ) {

        display.callSerially(new Runnable() {

            public void run() {

                downloadGauge.setValue(percent);
                downloadStatus.setText(message);
            }

        });
    }

    private void performDownload(
        String base,
        String url,
        String root,
        String filename
    ) {

        HttpConnection http = null;
        FileConnection folder = null;
        FileConnection file = null;

        InputStream input = null;
        OutputStream output = null;

        boolean created = false;
        boolean success = false;

        String result = "";

        int total = 0;

        String rootUrl = "file:///" + root;

        if (!rootUrl.endsWith("/")) {
            rootUrl += "/";
        }

        String folderUrl = rootUrl + "AshaDownloads/";
        String fileUrl = folderUrl + filename;

        try {

            folder = (FileConnection) Connector.open(
                folderUrl, Connector.READ_WRITE
            );

            if (!folder.exists()) {
                folder.mkdir();
            }

            if (!folder.isDirectory() ||
                !folder.canWrite()) {

                throw new IOException(
                    "Storage is not writable"
                );
            }

            folder.close();
            folder = null;

            file = (FileConnection) Connector.open(
                fileUrl, Connector.READ_WRITE
            );

            if (file.exists()) {

                throw new IOException(
                    "File already exists. Choose another name."
                );
            }

            http = (HttpConnection) Connector.open(
                base + "/v4/download?url=" + encode(url)
            );

            http.setRequestMethod(HttpConnection.GET);

            int status = http.getResponseCode();

            if (status != 200) {

                throw new IOException(
                    "Server returned HTTP " + status
                );
            }

            long length = http.getLength();

            if (length > MAX_DOWNLOAD) {

                throw new IOException(
                    "File exceeds 5 MB"
                );
            }

            if (length > 0 &&
                file.availableSize() < length) {

                throw new IOException(
                    "Insufficient storage"
                );
            }

            if (downloadCancelled) {
                throw new IOException("Cancelled");
            }

            file.create();
            created = true;

            input = http.openInputStream();
            output = file.openOutputStream();

            byte[] buffer = new byte[1024];

            int count;
            int lastPercent = -1;

            while ((count = input.read(buffer)) != -1) {

                if (downloadCancelled) {

                    throw new IOException(
                        "Download cancelled"
                    );
                }

                if (total + count > MAX_DOWNLOAD) {

                    throw new IOException(
                        "File exceeds 5 MB"
                    );
                }

                output.write(buffer, 0, count);

                total += count;

                int percent = length > 0
                    ? (int) ((total * 100L) / length)
                    : 0;

                if (percent > 100) percent = 100;

                if (percent != lastPercent ||
                    (length <= 0 && total % 8192 == 0)) {

                    lastPercent = percent;

                    updateDownloadProgress(
                        percent,
                        (total / 1024) + " KB downloaded"
                    );
                }
            }

            if (downloadCancelled) {
                throw new IOException("Cancelled");
            }

            if (length >= 0 && total != length) {
                throw new IOException("Incomplete download");
            }

            output.flush();
            output.close();
            output = null;

            success = true;

            result = "Saved successfully:\n"
                + fileUrl + "\n"
                + total + " bytes";

        } catch (Exception e) {

            result = "Download failed:\n"
                + e.toString();

        } finally {

            try {
                if (output != null) output.close();
            } catch (Exception e) {}

            try {
                if (input != null) input.close();
            } catch (Exception e) {}

            try {
                if (http != null) http.close();
            } catch (Exception e) {}

            try {

                if (file != null) {

                    if (created && !success) {
                        file.delete();
                    }

                    file.close();
                }

            } catch (Exception e) {

                result += "\nStorage cleanup error.";

                try {
                    if (file != null) file.close();
                } catch (Exception ignored) {}
            }

            try {
                if (folder != null) folder.close();
            } catch (Exception e) {}
        }

        final boolean completed = success;
        final String message = result;
        final String savedName = filename;

        display.callSerially(new Runnable() {

            public void run() {

                downloadRunning = false;

                if (completed) {

                    downloadGauge.setValue(100);

                    completedDownloads.addElement(
                        savedName
                    );

                    if (completedDownloads.size() > 20) {
                        completedDownloads.removeElementAt(0);
                    }
                }

                showDownloadManager();
                showDownloadAlert(message);
            }
        });
    }


    private static final int MAX_TABS = 4;

    private Vector browserTabs = new Vector();

    private int activeTab = 0;

    private List tabsList;

    private Command tabsCmd =
        new Command("Tabs", Command.SCREEN, 3);

    private Command newTabCmd =
        new Command("New Tab", Command.SCREEN, 1);

    private Command closeTabCmd =
        new Command("Close Tab", Command.SCREEN, 2);

    private Command switchTabCmd =
        new Command("Open Tab", Command.OK, 1);

    private Command tabsBackCmd =
        new Command("Back", Command.BACK, 9);

    private class BrowserTab {
        int scrollPosition = 0;

        String url = "";
        String title = "New Tab";

        Vector navigation = new Vector();

        int index = -1;
    }

    private void initializeTabs() {

        if (browserTabs.size() > 0) return;

        BrowserTab tab = new BrowserTab();

        tab.navigation = copyHistory(history);
        tab.index = position;

        browserTabs.addElement(tab);
        activeTab = 0;
    }

    private Vector copyHistory(Vector source) {

        Vector result = new Vector();

        for (int i = 0; i < source.size(); i++) {

            result.addElement(source.elementAt(i));
        }

        return result;
    }

    private void saveActiveTab() {

        initializeTabs();

        BrowserTab tab =
            (BrowserTab) browserTabs.elementAt(activeTab);

        tab.url = currentUrl;

        if (webPageCanvas != null) {

            tab.scrollPosition =
                webPageCanvas.getScrollPosition();
        }


        tab.title = currentTitle.length() > 0
            ? currentTitle : "New Tab";

        tab.navigation = copyHistory(history);

        tab.index = position;
    }

    private void showTabs() {

        if (loading) return;

        saveActiveTab();

        tabsList = new List(
            "Tabs (" + browserTabs.size() + "/"
            + MAX_TABS + ")",
            List.IMPLICIT
        );

        for (int i = 0; i < browserTabs.size(); i++) {

            BrowserTab tab =
                (BrowserTab) browserTabs.elementAt(i);

            String label = (i == activeTab ? "* " : "")
                + (i + 1) + ". " + tab.title;

            if (tab.url.length() > 0) {
                label += "\n" + tab.url;
            }

            tabsList.append(label, null);
        }

        tabsList.setSelectedIndex(activeTab, true);

        tabsList.addCommand(newTabCmd);
        tabsList.addCommand(closeTabCmd);
        tabsList.addCommand(switchTabCmd);
        tabsList.addCommand(tabsBackCmd);

        tabsList.setCommandListener(this);

        display.setCurrent(tabsList);
    }

    private void restoreTab(int index) {

        if (index < 0 || index >= browserTabs.size()) {
            return;
        }

        activeTab = index;

        BrowserTab tab =
            (BrowserTab) browserTabs.elementAt(index);

        history.removeAllElements();

        for (int i = 0; i < tab.navigation.size(); i++) {

            history.addElement(
                tab.navigation.elementAt(i)
            );
        }

        position = tab.index;

        currentUrl = tab.url;
        pendingScroll = tab.scrollPosition;

        currentTitle = tab.title;

        page = null;

        links.removeAllElements();

        if (currentUrl.length() == 0) {

            address.setString("");
            lastPageData = "";
            showCanvasHome();

        } else {

            loadPage(currentUrl);
        }
    }

    private void switchBrowserTab(int index) {

        if (loading) return;

        if (index < 0 || index >= browserTabs.size()) {
            return;
        }

        saveActiveTab();
        restoreTab(index);
    }

    private void createBrowserTab() {

        if (loading) return;

        saveActiveTab();

        if (browserTabs.size() >= MAX_TABS) {

            Alert alert = new Alert(
                "Tab Limit",
                "Maximum four tabs. Close a tab first.",
                null,
                AlertType.INFO
            );

            display.setCurrent(alert, tabsList);
            return;
        }

        BrowserTab tab = new BrowserTab();

        browserTabs.addElement(tab);

        restoreTab(browserTabs.size() - 1);
    }

    private void closeBrowserTab(int index) {

        if (loading) return;

        if (index < 0 || index >= browserTabs.size()) {
            return;
        }

        saveActiveTab();

        if (browserTabs.size() == 1) {

            browserTabs.setElementAt(
                new BrowserTab(), 0
            );

            restoreTab(0);
            return;
        }

        browserTabs.removeElementAt(index);

        if (index == activeTab) {

            int next = Math.min(
                index, browserTabs.size() - 1
            );

            restoreTab(next);

        } else {

            if (index < activeTab) activeTab--;

            showTabs();
        }
    }


    private Vector globalHistory = new Vector();

    private List globalHistoryList;

    private Command globalHistoryCmd =
        new Command("All History", Command.SCREEN, 6);

    private void recordGlobalVisit(String url) {

        if (!url.startsWith("http://") &&
            !url.startsWith("https://")) return;

        globalHistory.removeElement(url);

        globalHistory.insertElementAt(url, 0);

        while (globalHistory.size() > 50) {
            globalHistory.removeElementAt(
                globalHistory.size() - 1
            );
        }

        saveGlobalHistory();
    }

    private void saveGlobalHistory() {

        RecordStore rs = null;

        try {

            ByteArrayOutputStream bytes =
                new ByteArrayOutputStream();

            DataOutputStream out =
                new DataOutputStream(bytes);

            out.writeInt(globalHistory.size());

            for (int i = 0; i < globalHistory.size(); i++) {

                out.writeUTF(
                    (String) globalHistory.elementAt(i)
                );
            }

            out.flush();

            byte[] data = bytes.toByteArray();

            rs = RecordStore.openRecordStore(
                "AshaGlobalHistory", true
            );

            if (rs.getNumRecords() == 0) {

                rs.addRecord(data, 0, data.length);

            } else {

                rs.setRecord(1, data, 0, data.length);
            }

        } catch (Exception e) {

            System.out.println(e.toString());

        } finally {

            try {
                if (rs != null) rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void loadGlobalHistory() {

        RecordStore rs = null;

        try {

            rs = RecordStore.openRecordStore(
                "AshaGlobalHistory", false
            );

            DataInputStream input =
                new DataInputStream(
                    new ByteArrayInputStream(
                        rs.getRecord(1)
                    )
                );

            int count = input.readInt();

            globalHistory.removeAllElements();

            for (int i = 0; i < count && i < 50; i++) {

                globalHistory.addElement(
                    input.readUTF()
                );
            }

            input.close();

        } catch (Exception e) {

        } finally {

            try {
                if (rs != null) rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    private void showGlobalHistory() {

        globalHistoryList = new List(
            "All Browsing History",
            List.IMPLICIT
        );

        for (int i = 0; i < globalHistory.size(); i++) {

            globalHistoryList.append(
                (String) globalHistory.elementAt(i),
                null
            );
        }

        globalHistoryList.addCommand(close);

        globalHistoryList.setCommandListener(this);

        display.setCurrent(globalHistoryList);
    }


    private Command memoryCmd =
        new Command("Memory Info", Command.SCREEN, 9);

    private void showMemoryInfo() {

        Runtime runtime = Runtime.getRuntime();

        long total = runtime.totalMemory();
        long free = runtime.freeMemory();
        long used = total - free;

        Form info = new Form("Memory Information");

        info.append("Asha Browser 3.0.5\n\n");

        info.append(
            "Allocated heap: " + total / 1024 + " KB\n"
        );

        info.append(
            "Free heap: " + free / 1024 + " KB\n"
        );

        info.append(
            "Used heap: " + used / 1024 + " KB\n"
        );

        info.append(
            "Open tabs: " + browserTabs.size() + "\n"
        );

        info.append(
            "Global history: " + globalHistory.size() + "\n"
        );

        info.append(
            "Images: " +
            (imagesEnabled ? "Enabled" : "Disabled")
        );

        
        if (webPageCanvas != null) {

            info.append(
                "Cached images: "
                + webPageCanvas.getCachedImageCount()
                + "\n"
            );

            info.append(
                "Image cache: "
                + webPageCanvas.getImageCacheBytes()
                    / 1024
                + " KB\n"
            );
        }

        
        info.append(
            "\nPERFORMANCE\n"
        );

        info.append(
            "Cached pages: "
            + pageCache.size() + "\n"
        );

        info.append(
            "Page cache: "
            + pageCache.getUsedBytes()
                / 1024 + " KB\n"
        );

        info.append(
            "Page cache hits: "
            + pageCache.getHits() + "\n"
        );

        info.append(
            "Page cache misses: "
            + pageCache.getMisses() + "\n"
        );

        int requests =
            pageCache.getHits()
            + pageCache.getMisses();

        if (requests > 0) {

            info.append(
                "Cache hit rate: "
                + pageCache.getHits() * 100
                    / requests + "%\n"
            );
        }

        info.addCommand(clearCacheCmd);

        info.addCommand(close);
        info.setCommandListener(this);

        display.setCurrent(info);
    }


    private BrowserCanvas browserCanvas;

    private TextBox canvasAddressBox;

    private List canvasMenuList;

    private Command canvasGoCmd =
        new Command("Go", Command.OK, 1);

    private Command canvasBackCmd =
        new Command("Back", Command.BACK, 2);

    private Command modernHomeCmd =
        new Command("Modern Home", Command.SCREEN, 2);

    private void showCanvasHome() {

        if (browserCanvas == null) {

            browserCanvas = new BrowserCanvas(this);
        }

        display.setCurrent(browserCanvas);
        browserCanvas.repaint();
    }

    public int canvasTabCount() {

        return Math.max(1, browserTabs.size());
    }

    public void canvasAddress() {

        canvasAddressBox = new TextBox(
            "Search or enter URL",
            "",
            500,
            TextField.ANY
        );

        canvasAddressBox.addCommand(canvasGoCmd);
        canvasAddressBox.addCommand(canvasBackCmd);

        canvasAddressBox.setCommandListener(this);

        display.setCurrent(canvasAddressBox);
    }

    private void canvasNavigate(String value) {

        value = value.trim();

        if (value.length() == 0) {

            showCanvasHome();
            return;
        }

        if (value.startsWith("http://") ||
            value.startsWith("https://") ||
            "asha:test".equals(value) ||
            "asha:forms".equals(value)) {

            navigate(value);

        } else if (
            value.indexOf('.') >= 0 &&
            value.indexOf(' ') < 0
        ) {

            navigate("https://" + value);

        } else {

            navigate(
                "https://html.duckduckgo.com/html/?q="
                + encode(value)
            );
        }
    }

    public void canvasShortcut(int index) {

        switch (index) {

            case 0:
                navigate("https://www.google.com");
                break;

            case 1:
                navigate("https://en.wikipedia.org");
                break;

            case 2:
                navigate("https://news.ycombinator.com");
                break;

            case 3:
                showDownloadManager();
                break;

            case 4:
                showBookmarks();
                break;

            case 5:
                showBrowserSettings();
                break;
        }
    }

    public void canvasToolbar(int index) {

        if (loading) return;

        switch (index) {

            case 0:

                if (position > 0) {

                    position--;

                    loadPage(
                        (String) history.elementAt(position)
                    );
                }

                break;

            case 1:

                if (position + 1 < history.size()) {

                    position++;

                    loadPage(
                        (String) history.elementAt(position)
                    );
                }

                break;

            case 2:
                showCanvasHome();
                break;

            case 3:
                showGraphicalTabs();
                break;

            case 4:
                showGraphicalMenu();
                break;
        }
    }

    private void showCanvasMenu() {

        canvasMenuList = new List(
            "Browser Menu",
            List.IMPLICIT
        );

        canvasMenuList.append("Search or URL", null);
        canvasMenuList.append("Current Page", null);
        canvasMenuList.append("New Tab", null);
        canvasMenuList.append("Bookmarks", null);
        canvasMenuList.append("History", null);
        canvasMenuList.append("Downloads", null);
        canvasMenuList.append("Settings", null);
        canvasMenuList.append("Toggle Theme", null);
        canvasMenuList.append("Memory Info", null);
        canvasMenuList.append("Classic Interface", null);
        canvasMenuList.append("Exit", null);

        canvasMenuList.addCommand(canvasBackCmd);
        canvasMenuList.setCommandListener(this);

        display.setCurrent(canvasMenuList);
    }

    private void selectCanvasMenu(int index) {

        switch (index) {

            case 0:
                canvasAddress();
                break;

            case 1:

                if (page != null) {
                    showModernPage();
                } else {
                    showCanvasHome();
                }

                break;

            case 2:
                createBrowserTab();
                break;

            case 3:
                showBookmarks();
                break;

            case 4:
                showGlobalHistory();
                break;

            case 5:
                showDownloadManager();
                break;

            case 6:
                showBrowserSettings();
                break;

            case 7:
                browserCanvas.toggleTheme();
                showCanvasHome();
                break;

            case 8:
                showMemoryInfo();
                break;

            case 9:
                display.setCurrent(home);
                break;

            case 10:
                notifyDestroyed();
                break;
        }
    }


    private WebPageCanvas webPageCanvas;

    private boolean modernRendering = true;

    private Command modernPageCmd =
        new Command("Modern Page", Command.SCREEN, 3);

    private String lastPageData = "";

    public void canvasOpenLink(String url) {

        if (url != null && !loading) {

            navigate(url);
        }
    }

    public void canvasRefresh() {
        invalidateCurrentPage();

        if (!loading && currentUrl.length() > 0) {

            loadPage(currentUrl);
        }
    }

    public void canvasClassicPage() {

        if (page != null) {

            display.setCurrent(page);

        } else {

            showCanvasHome();
        }
    }

    private void showModernPage() {

        if (lastPageData.length() == 0
            || page == null) {

            showCanvasHome();
            return;
        }

        if (webPageCanvas == null) {

            webPageCanvas = new WebPageCanvas(this);
        }

        display.setCurrent(webPageCanvas);

        webPageCanvas.setPage(
            lastPageData,
            currentUrl,
            browserCanvas != null
                && browserCanvas.isDarkTheme()
        );

        webPageCanvas.restoreScrollPosition(
            pendingScroll
        );

        pendingScroll = 0;

    }


    public Display getBrowserDisplay() {

        return display;
    }

    public String getBackendServer() {

        return server.getString();
    }

    public boolean browserImagesEnabled() {

        return imagesEnabled;
    }


    private PageCache pageCache = new PageCache();

    private int pendingScroll = 0;

    private void invalidateCurrentPage() {

        if (currentUrl.length() > 0) {
            pageCache.remove(currentUrl);
        }
    }

    public void clearBrowserCache() {

        pageCache.clear();

        if (webPageCanvas != null) {
            webPageCanvas.clearImageCache();
        }
    }


    private Command clearCacheCmd =
        new Command("Clear Cache", Command.SCREEN, 2);


    private Displayable panelReturn;

    public boolean isBrowserDark() {

        return browserCanvas != null
            && browserCanvas.isDarkTheme();
    }

    public int getActiveTabIndex() {

        return activeTab;
    }

    public String getTabTitle(int index) {

        BrowserTab tab = (BrowserTab)
            browserTabs.elementAt(index);

        return tab.title;
    }

    public String getTabUrl(int index) {

        BrowserTab tab = (BrowserTab)
            browserTabs.elementAt(index);

        return tab.url.length() == 0
            ? "Empty tab" : tab.url;
    }

    private void showGraphicalTabs() {

        if (loading) return;

        saveActiveTab();

        panelReturn = display.getCurrent();

        display.setCurrent(
            new TabManagerCanvas(this)
        );
    }

    private void showGraphicalMenu() {

        panelReturn = display.getCurrent();

        display.setCurrent(
            new BrowserMenuCanvas(this)
        );
    }

    public void returnFromModernPanel() {

        if (panelReturn != null) {

            display.setCurrent(panelReturn);

        } else {

            showCanvasHome();
        }
    }

    public void modernNewTab() {

        if (browserTabs.size() < MAX_TABS) {

            createBrowserTab();
        }
    }

    public void modernSwitchTab(int index) {

        if (index == activeTab) {

            returnFromModernPanel();

        } else {

            switchBrowserTab(index);
        }
    }

    public void modernCloseTab(int index) {

        if (loading) return;

        saveActiveTab();

        if (browserTabs.size() == 1) {

            browserTabs.setElementAt(
                new BrowserTab(), 0
            );

            restoreTab(0);
            return;
        }

        browserTabs.removeElementAt(index);

        if (index == activeTab) {

            restoreTab(
                Math.min(
                    index, browserTabs.size() - 1
                )
            );

        } else {

            if (index < activeTab) activeTab--;

            display.setCurrent(
                new TabManagerCanvas(this)
            );
        }
    }

    public void modernMenuAction(int index) {

        if (index == 11) {

            clearBrowserCache();
            showMemoryInfo();
            return;
        }

        if (index == 2 &&
            browserTabs.size() >= MAX_TABS) {

            Alert alert = new Alert(
                "Tab Limit",
                "Close a tab before opening another.",
                null,
                AlertType.INFO
            );

            display.setCurrent(
                alert, display.getCurrent()
            );

            return;
        }

        selectCanvasMenu(index);
    }

    public int recentWebsiteCount() {

        return Math.min(3, globalHistory.size());
    }

    public String recentWebsite(int index) {

        return (String)
            globalHistory.elementAt(index);
    }

    public void openRecentWebsite(int index) {

        if (index >= 0 &&
            index < recentWebsiteCount()) {

            navigate(recentWebsite(index));
        }
    }

    private String encode(String value) {
        StringBuffer result = new StringBuffer();
        String hex = "0123456789ABCDEF";

        try {
            byte[] bytes = value.getBytes("UTF-8");

            for (int i = 0; i < bytes.length; i++) {
                int b = bytes[i] & 255;

                if ((b >= 65 && b <= 90)
                    || (b >= 97 && b <= 122)
                    || (b >= 48 && b <= 57)
                    || b == 45 || b == 46
                    || b == 95 || b == 126) {

                    result.append((char)b);

                } else {
                    result.append('%');
                    result.append(hex.charAt(b >> 4));
                    result.append(hex.charAt(b & 15));
                }
            }
        } catch (Exception e) {
            return value;
        }

        return result.toString();
    }
}
