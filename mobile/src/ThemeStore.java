import javax.microedition.rms.RecordStore;

public class ThemeStore {

    private static final String STORE =
        "AshaTheme";

    public static boolean load() {

        RecordStore rs = null;

        try {

            rs = RecordStore.openRecordStore(
                STORE, false
            );

            byte[] data = rs.getRecord(1);

            return data.length > 0 &&
                data[0] == 1;

        } catch (Exception e) {

            return false;

        } finally {

            try {
                if (rs != null)
                    rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }

    public static void save(boolean dark) {

        RecordStore rs = null;

        try {

            rs = RecordStore.openRecordStore(
                STORE, true
            );

            byte[] data = {
                (byte) (dark ? 1 : 0)
            };

            if (rs.getNumRecords() == 0) {

                rs.addRecord(data, 0, 1);

            } else {

                rs.setRecord(1, data, 0, 1);
            }

        } catch (Exception e) {

            System.out.println(e.toString());

        } finally {

            try {
                if (rs != null)
                    rs.closeRecordStore();
            } catch (Exception e) {}
        }
    }
}
