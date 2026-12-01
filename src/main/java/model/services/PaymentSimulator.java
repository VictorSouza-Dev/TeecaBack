package model.services;

import jakarta.enterprise.context.ApplicationScoped;
import model.entity.PaymentEntity;
import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;
import shared.exceptions.ErrorOnValidationException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@ApplicationScoped
public class PaymentSimulator {

    public PaymentStatus initialStatus(PaymentMethod method, PaymentStatus simulatedResult) {
        if (method == PaymentMethod.CARTAO_CREDITO) {
            if (simulatedResult == null || simulatedResult == PaymentStatus.CANCELADO) {
                throw invalid("Informe o resultado a simular no cartão: APROVADO, RECUSADO ou PENDENTE.");
            }

            return simulatedResult;
        }

        if (simulatedResult != null && simulatedResult != PaymentStatus.PENDENTE) {
            throw invalid("Pagamentos por PIX ou boleto começam pendentes e são confirmados depois.");
        }

        return PaymentStatus.PENDENTE;
    }

    public PaymentStatus finalStatus(PaymentStatus result) {
        if (result != PaymentStatus.APROVADO && result != PaymentStatus.RECUSADO) {
            throw invalid("O resultado deve ser APROVADO ou RECUSADO.");
        }

        return result;
    }

    public String newTransactionReference() {
        return "SIM-" + UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
    }

    public static String paymentCode(PaymentEntity payment) {
        if (payment.getStatus() != PaymentStatus.PENDENTE) return null;

        return switch (payment.getMethod()) {
            case PIX -> "PIX-SIMULADO." + payment.getTransactionReference();
            case BOLETO -> "BOLETO-SIMULADO." + payment.getTransactionReference();
            case CARTAO_CREDITO -> null;
        };
    }

    private static ErrorOnValidationException invalid(String message) {
        return new ErrorOnValidationException(List.of(message));
    }
}
