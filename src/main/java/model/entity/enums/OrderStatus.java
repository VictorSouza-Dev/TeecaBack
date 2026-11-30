package model.entity.enums;

public enum OrderStatus {
    AGUARDANDO_PAGAMENTO,
    PAGO,
    CANCELADO,
    /** Estava pago e o valor foi devolvido (de forma simulada). */
    ESTORNADO
}
