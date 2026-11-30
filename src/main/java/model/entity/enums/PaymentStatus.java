package model.entity.enums;

public enum PaymentStatus {
    PENDENTE,
    APROVADO,
    RECUSADO,
    /** Cobrança pendente que deixou de valer: foi substituída por outra ou o pedido foi cancelado. */
    CANCELADO,
    /** Pagamento aprovado que foi devolvido. */
    ESTORNADO
}
