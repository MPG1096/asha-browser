import java.util.Hashtable;
import java.util.Vector;

public class PageCache {

    private static final int MAX_PAGES = 6;

    private static final int MAX_BYTES =
        512 * 1024;

    private static final long TTL =
        5 * 60 * 1000L;

    private Hashtable entries = new Hashtable();
    private Vector order = new Vector();

    private int usedBytes = 0;
    private int hits = 0;
    private int misses = 0;

    private class Entry {

        String data;
        long timestamp;
        int size;

        Entry(String data) {

            this.data = data;
            timestamp = System.currentTimeMillis();
            size = data.length() * 2;
        }
    }

    public synchronized String get(String url) {

        Entry entry = (Entry) entries.get(url);

        if (entry == null) {

            misses++;
            return null;
        }

        if (System.currentTimeMillis()
            - entry.timestamp > TTL) {

            remove(url);

            misses++;
            return null;
        }

        order.removeElement(url);
        order.addElement(url);

        hits++;

        return entry.data;
    }

    public synchronized void put(
        String url, String data
    ) {

        if (url == null || data == null) return;

        Entry entry = new Entry(data);

        if (entry.size > MAX_BYTES) return;

        remove(url);

        while (order.size() > 0 &&
            (usedBytes + entry.size > MAX_BYTES ||
             order.size() >= MAX_PAGES)) {

            remove((String) order.elementAt(0));
        }

        entries.put(url, entry);
        order.addElement(url);

        usedBytes += entry.size;
    }

    public synchronized void remove(String url) {

        Entry old = (Entry) entries.remove(url);

        order.removeElement(url);

        if (old != null) {
            usedBytes -= old.size;
        }
    }

    public synchronized void clear() {

        entries.clear();
        order.removeAllElements();

        usedBytes = 0;
    }

    public synchronized int size() {
        return entries.size();
    }

    public synchronized int getUsedBytes() {
        return usedBytes;
    }

    public synchronized int getHits() {
        return hits;
    }

    public synchronized int getMisses() {
        return misses;
    }
}
