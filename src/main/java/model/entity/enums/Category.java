package model.entity.enums;

public enum Category {
    TEXTEIS("Têxteis"),
    ILUMINACAO("Iluminação"),
    MOBILIARIO("Mobiliário"),
    DECORACAO_PAREDE("Decoração de Parede"),
    COZINHA("Cozinha"),
    ELETRONICOS("Eletronicos");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
