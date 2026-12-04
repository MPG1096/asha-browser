public class BrowserTheme {

    public int background;
    public int toolbar;
    public int toolbarText;
    public int text;
    public int secondary;
    public int card;
    public int border;
    public int accent;

    public boolean dark;

    public BrowserTheme(boolean dark) {

        this.dark = dark;

        if (dark) {

            background = 0x121212;
            toolbar = 0x202938;
            toolbarText = 0xFFFFFF;
            text = 0xEEEEEE;
            secondary = 0xAAAAAA;
            card = 0x252525;
            border = 0x404040;
            accent = 0x60A5FA;

        } else {

            background = 0xFFFFFF;
            toolbar = 0x142C49;
            toolbarText = 0xFFFFFF;
            text = 0x172033;
            secondary = 0x64748B;
            card = 0xEDF2F7;
            border = 0xD5DDE5;
            accent = 0x1763A6;
        }
    }
}
