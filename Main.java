/**
 * MG Glomo - Backend Service Starter
 * Handles booking generation, PIN management, and WhatsApp integration.
 *
 * Created by: Manikant Maurya
 * Location: Murarchak, Paliganj, Patna - 801110
 * Contact: +91 9334957500
 *
 * Compile : javac Main.java
 * Run     : java Main
 */
public class Main {

    // ==============================
    // Configuration
    // ==============================
    private static final String COMPANY   = "MG Glomo";
    private static final String OWNER     = "Manikant Maurya";
    private static final String LOCATION  = "Murarchak, Paliganj, Patna - 801110";
    private static final String PHONE     = "+919334957500";
    private static final String WHATSAPP_BASE = "https://wa.me/919334957500?text=";

    /** Status levels for a PIN service request */
    public enum Status {
        ASSIGNED("Assigned"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /** Represents a booking inquiry */
    public static class Booking {
        public String name;
        public String phone;
        public String service;
        public String area;
        public String pinStart;
        public String pinEnd;
        public String notes;
        public String timestamp;

        public Booking(String name, String phone, String service, String area,
                       String pinStart, String pinEnd, String notes) {
            this.name      = name;
            this.phone     = phone;
            this.service   = service;
            this.area      = area;
            this.pinStart  = pinStart;
            this.pinEnd    = pinEnd;
            this.notes     = (notes != null && !notes.isEmpty()) ? notes : "None";
            this.timestamp = java.time.LocalDateTime.now().toString();
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== ").append(COMPANY).append(" — New Booking ===\n");
            sb.append("Name     : ").append(name).append("\n");
            sb.append("Phone    : ").append(phone).append("\n");
            sb.append("Service  : ").append(service).append("\n");
            sb.append("Area     : ").append(area != null && !area.isEmpty() ? area : "N/A").append("\n");
            sb.append("Start PIN: ").append(pinStart).append("\n");
            sb.append("End PIN  : ").append(pinEnd).append("\n");
            sb.append("Notes    : ").append(notes).append("\n");
            sb.append("Time     : ").append(timestamp).append("\n");
            return sb.toString();
        }
    }

    // ==============================
    // PIN Helpers
    // ==============================

    /**
     * Generate a random 4-digit Start PIN.
     * Range: 1000 – 9999
     *
     * @return a 4-character digit string
     */
    public static String generateStartPIN() {
        return generateRandomPIN();
    }

    /**
     * Generate a random 4-digit End PIN (must be numerically >= start PIN if needed).
     *
     * @param startPin the assigned start PIN to reference
     * @return a 4-character digit string
     */
    public static String generateEndPIN(String startPin) {
        // Offset end PIN slightly above start for uniqueness
        int startVal = Integer.parseInt(startPin);
        int endVal = Math.min(startVal + (int)(Math.random() * 8000) + 1000, 9999);
        return String.format("%04d", endVal);
    }

    /**
     * Generate a standalone random 4-digit PIN.
     */
    public static String generateRandomPIN() {
        int val = 1000 + (int)(Math.random() * 9000);
        return String.format("%04d", val);
    }

    /**
     * Validate that a PIN is exactly 4 digits.
     *
     * @param pin the PIN string
     * @return true if valid
     */
    public static boolean isValidPIN(String pin) {
        if (pin == null || pin.length() != 4) return false;
        return pin.matches("\\d{4}");
    }

    /**
     * Track the status of a given PIN pair from a mock database.
     *
     * @param startPin start PIN
     * @param endPin   end PIN
     * @return a map describing the result, or empty description
     */
    public static TrackingResult trackPIN(String startPin, String endPin) {
        // In production this would query a real database / API
        return new TrackingResult(startPin, endPin, Status.ASSIGNED);
    }

    // ==============================
    // Tracking Result DTO
    // ==============================

    public static class TrackingResult {
        public String startPin;
        public String endPin;
        public Status status;
        public String message;

        public TrackingResult(String startPin, String endPin, Status status) {
            this.startPin = startPin;
            this.endPin   = endPin;
            this.status   = status;
            this.message  = String.format("Order %s → %s is currently %s.", startPin, endPin, status.getLabel());
        }

        @Override
        public String toString() {
            return message;
        }
    }

    // ==============================
    // Booking Creation
    // ==============================

    /**
     * Create a full Booking object with auto-generated PINs.
     *
     * @param name    customer name
     * @param phone   customer phone
     * @param service selected service
     * @param area    customer location
     * @param notes   optional additional info
     * @return a fully populated Booking instance
     */
    public static Booking createBooking(String name, String phone, String service,
                                         String area, String notes) {
        String startPIN = generateStartPIN();
        String endPIN   = generateEndPIN(startPIN);
        return new Booking(name, phone, service, area, startPIN, endPIN, notes);
    }

    // ==============================
    // WhatsApp URL Builder
    // ==============================

    /**
     * Build a pre-filled WhatsApp message URL for the given booking.
     *
     * @param booking the Booking to encode
     * @return a complete https://wa.me/... URL (percent-encoded)
     */
    public static String buildWhatsAppURL(Booking booking) {
        try {
            String msg = String.format(
                "*New Booking — %s*\n\n" +
                "👤 Name: %s\n" +
                "📞 Phone: %s\n" +
                "🛠️ Service: %s\n" +
                "📍 Area: %s\n" +
                "🔢 Start PIN: %s\n" +
                "🔢 End PIN: %s\n" +
                "📝 Notes: %s",
                COMPANY,
                booking.name,
                booking.phone,
                booking.service,
                booking.area != null && !booking.area.isEmpty() ? booking.area : "N/A",
                booking.pinStart,
                booking.pinEnd,
                booking.notes
            );
            java.net.URLEncoder enc = new java.net.URLEncoder();
            // Use legacy method since URLEncoder doesn't have a free instance method
            String encoded = java.net.URLEncoder.encode(msg, "UTF-8");
            return WHATSAPP_BASE + encoded;
        } catch (java.io.UnsupportedEncodingException e) {
            return WHATSAPP_BASE + "Hello";
        }
    }

    /**
     * Build a quick WhatsApp URL with a plain-text fallback.
     */
    public static String buildQuickWhatsApp(String text) {
        try {
            return WHATSAPP_BASE + java.net.URLEncoder.encode(text, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            return WHATSAPP_BASE + text;
        }
    }

    // ==============================
    // Demo / CLI Runner
    // ==============================

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║         " + COMPANY + " — Service Runner          ║");
        System.out.println("║   Created by " + OWNER + "            ║");
        System.out.println("║   " + LOCATION + "    ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println();

        // --- Demo 1: Generate PINs ---
        System.out.println("--- PIN Generation Demo ---");
        String startPin = generateStartPIN();
        String endPin   = generateEndPIN(startPin);
        System.out.println("Start PIN: " + startPin);
        System.out.println("End PIN  : " + endPin);
        System.out.println("Valid PIN: " + isValidPIN(startPin));
        System.out.println();

        // --- Demo 2: Create a Booking ---
        System.out.println("--- Booking Demo ---");
        Booking b = createBooking(
            "Demo Customer",
            "+91 98765 43210",
            "Website Build",
            "Patna, Bihar",
            "Need a portfolio site."
        );
        System.out.println(b);
        System.out.println("Tracking: " + trackPIN(b.pinStart, b.pinEnd));
        System.out.println("WhatsApp : " + buildWhatsAppURL(b));
        System.out.println();

        // --- Demo 3: Quick WhatsApp ---
        System.out.println("--- Quick WhatsApp Demo ---");
        System.out.println(buildQuickWhatsApp(
            "Hi MG Glomo, I need help with my order tracking."
        ));
        System.out.println();

        System.out.println("Done! All helpers are ready for use.");
    }
}
