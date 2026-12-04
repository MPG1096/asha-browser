public class PageBlock {

    public static final int TEXT = 0;
    public static final int TITLE = 1;
    public static final int HEADING = 2;
    public static final int LINK = 3;
    public static final int IMAGE = 4;
    public static final int DIVIDER = 5;
    public static final int FORM = 6;

    public int type;

    public String text;
    public String url;

    public int x;
    public int y;
    public int width;
    public int height;

    public boolean imageFailed = false;


    public PageBlock(
        int type,
        String text,
        String url
    ) {

        this.type = type;
        this.text = text;
        this.url = url;
    }
}
