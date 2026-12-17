package in.narmadasolar.model;

public enum EnquiryStatus {
    NEW("New", "नया"),
    CONTACTED("Contacted", "संपर्क किया गया"),
    VISIT_SCHEDULED("Visit scheduled", "साइट विज़िट तय"),
    DOCUMENTS_COLLECTED("Documents collected", "दस्तावेज़ प्राप्त"),
    APPLIED("Applied", "पोर्टल पर आवेदन किया"),
    INSTALLED("Installed", "इंस्टॉलेशन पूर्ण"),
    NET_METER_DONE("Net meter done", "नेट मीटर पूर्ण"),
    SUBSIDY_RECEIVED("Subsidy received", "सब्सिडी प्राप्त"),
    CLOSED("Closed", "बंद");

    private final String labelEn;
    private final String labelHi;

    EnquiryStatus(String labelEn, String labelHi) {
        this.labelEn = labelEn;
        this.labelHi = labelHi;
    }

    public String getLabelEn() {
        return labelEn;
    }

    public String getLabelHi() {
        return labelHi;
    }

    public String label(boolean hindi) {
        return hindi ? labelHi : labelEn;
    }

    public int stepIndex() {
        return switch (this) {
            case NEW, CONTACTED -> 0;
            case VISIT_SCHEDULED -> 1;
            case DOCUMENTS_COLLECTED, APPLIED -> 2;
            case INSTALLED -> 3;
            case NET_METER_DONE -> 4;
            case SUBSIDY_RECEIVED -> 5;
            case CLOSED -> 6;
        };
    }
}
