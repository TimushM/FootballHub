package sk.football.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletTransaction(
        Long id,
        Long userId,
        Long betId,
        TransactionType type,
        BigDecimal amountEur,
        BigDecimal balanceAfter,
        LocalDateTime createdAt
) {
    public WalletTransaction {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID používateľa musí byť kladné číslo");
        }
        if (betId != null && betId <= 0) {
            throw new IllegalArgumentException("ID tiketu musí byť kladné číslo");
        }
        if (type == null) {
            throw new IllegalArgumentException("Typ transakcie nemôže byť null");
        }
        if (amountEur == null) {
            throw new IllegalArgumentException("Suma transakcie nemôže byť null");
        }
        if (balanceAfter == null || balanceAfter.signum() < 0) {
            throw new IllegalArgumentException("Zostatok po transakcii nemôže byť záporný ani prázdny");
        }
    }

    public enum TransactionType {
        DEPOSIT,
        BET_STAKE,
        BET_WIN,
        BET_REFUND
    }
}
