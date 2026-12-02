package Main;

import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Holds the details of one reservation. It is passed from screen to screen. */
public class Booking {

    // ---------- Prices (pesos) ----------
    public static final String[] TIERS = {"Basic", "Standard", "Premium"};
    // TODO: Basic and Premium package prices are SAMPLE values. Replace with your real prices.
    public static final int[] PACKAGE_PRICES = {20000, 30000, 40000};
    public static final int[] VIP_PRICES = {350, 500, 800};

    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.US);

    // True if Poppins on this computer has the peso sign
    private static final boolean POPPINS_HAS_PESO =
            new Font("Poppins", Font.PLAIN, 12).canDisplay('\u20B1');

    // TODO: get a unique booking number from your database.
    private static int nextNumber = 125;

    public final String id =
            String.format("BE-%d-%04d", LocalDate.now().getYear(), nextNumber++);

    public LocalDate date;
    public String startTime;
    public String endTime;
    public String clientName = "";
    public String phone = "";
    public String address = "";
    public String reservationType;
    public String eventType;
    public int attendees;
    public int vips;
    public int tier = 1; // Standard
    public boolean cash;

    public long total() {
        return PACKAGE_PRICES[tier] + (long) vips * VIP_PRICES[tier];
    }

    public String timeRange() {
        return startTime + " \u2013 " + endTime;
    }

    /** For on-screen text: borrows the peso sign from another font if needed. */
    public static String rich(String text) {
        if (POPPINS_HAS_PESO) {
            return text;
        }
        return "<html><nobr>" + text.replace("  ", "&nbsp;&nbsp;")
                .replace("\u20B1", "<font face='Dialog'>\u20B1</font>") + "</nobr></html>";
    }

    public static String peso(long amount) {
        return "\u20B1" + String.format(Locale.US, "%,d", amount);
    }

    public void setDate(LocalDate selectedDate) {
    }
    public void setStartTime(LocalTime start) {
    }
    public void setEndTime(LocalTime end) {
    }
}
