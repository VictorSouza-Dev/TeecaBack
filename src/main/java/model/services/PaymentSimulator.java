package model.services;

import jakarta.enterprise.context.ApplicationScoped;
import model.entity.PaymentEntity;
import model.entity.enums.PaymentMethod;
import model.entity.enums.PaymentStatus;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Faz o papel da instituição financeira. Nenhuma transação real é feita e nenhum dado de cartão
 * ou bancário é solicitado:
 * <ul>
 *   <li>cartão de crédito: responde na hora com o resultado escolhido para a simulação;</li>
 *   <li>PIX e boleto: nascem pendentes e são confirmados ou recusados depois.</li>
 * </ul>
 */
@ApplicationScoped
public class PaymentSimulator {

    /** Situação com que a cobrança é criada. */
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

    /** Resposta posterior a uma cobrança pendente: só pode aprovar ou recusar. */
    public PaymentStatus finalStatus(PaymentStatus result) {
        if (result != PaymentStatus.APROVADO && result != PaymentStatus.RECUSADO) {
            throw invalid("O resultado deve ser APROVADO ou RECUSADO.");
        }

        return result;
    }

    public String newTransactionReference() {
        return "SIM-" + UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
    }

    /** Código fictício exibido enquanto um PIX ou boleto aguarda pagamento; null nos demais casos. */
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
