package gsxconfig;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class GSXConfigTest {
    private static final int MAX = 100;
    private static final long msb0baseTime = 2085978496000L;
    private static final long msb1baseTime = -2208988800000L;
    private static final String TIME_STAMP_FORMAT = "EEE ddMMMyyyy HH:mm:ss.SSS";

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }

    @Test
    public void testRTC() throws Exception {
        GSXConfig config = new GSXConfig();
        DateFormat df = getDateFormat();

        try {
            config.connect("192.168.2.10", null);
            long lastDiff = 0L;
            long lastTime = System.currentTimeMillis();

            while (true) {
                String s = config.drainInput();
                if (s == null || s.length() == 0) {
                    continue;
                }
                int rtci = s.indexOf("rtc=");
                if (rtci < 0) {
                    continue;
                }
                String rtc = s.substring(rtci + 4, rtci + 4 + 8);
                Date date = ntpToDate(rtc);
                long now = System.currentTimeMillis();
                long diff = date.getTime() - now;
                System.out.println(diff / 1000L);
                if (Math.abs(diff - lastDiff) > 2000L) {
                    System.out.println("*** difference changed by: " + (diff - lastDiff) / 1000L + " seconds.");
                    System.out.println("*** last time this happened was " + (now - lastTime) / 1000L + " seconds ago.");
                    lastTime = now;
                }

                lastDiff = diff;
                Thread.sleep(10000L);
            }
        } finally {
            config.disconnect();
        }
    }

    public static Date ntpToDate(String ntpHexString) {
        return ntpToDate(Long.parseLong(ntpHexString, 16));
    }

    public static Date ntpToDate(long ntpSeconds) {
        long msb = ntpSeconds & 0x80000000L;
        long dateBase = 0L;
        if (msb == 0L) {
            dateBase = msb0baseTime + ntpSeconds * 1000L;
        } else {
            dateBase = msb1baseTime + ntpSeconds * 1000L;
        }

        return new Date(dateBase);
    }

    private static DateFormat getDateFormat() {
        DateFormat df = new SimpleDateFormat(TIME_STAMP_FORMAT);
        df.setTimeZone(TimeZone.getDefault());
        return df;
    }
}
