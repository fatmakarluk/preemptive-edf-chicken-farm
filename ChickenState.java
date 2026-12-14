import java.awt.Color;

public enum ChickenState {
    TOK("TOK", new Color(212, 237, 218), new Color(25, 135, 84)),       // Canlı Yeşil
    ACIKTI("ACIKTI", new Color(255, 243, 205), new Color(211, 130, 0)), // Belirgin Kehribar/Turuncu
    YIYOR("YİYOR", new Color(204, 229, 255), new Color(13, 110, 253)),  // Canlı Mavi
    OLU("ÖLÜ", new Color(248, 215, 218), new Color(220, 53, 69));       // Keskin Kırmızı

    private final String displayName;
    private final Color backgroundColor;
    private final Color badgeColor;

    ChickenState(String displayName, Color backgroundColor, Color badgeColor) {
        this.displayName = displayName;
        this.backgroundColor = backgroundColor;
        this.badgeColor = badgeColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public Color getBadgeColor() {
        return badgeColor;
    }
}