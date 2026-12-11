package sk.football.model;

import java.math.BigDecimal;

public record Outcome(
        Long id,
        Long marketId,
        String code,
        BigDecimal odds,
        OutcomeResult result
) {
    public Outcome {
        if (marketId == null || marketId <= 0) {
            throw new IllegalArgumentException("ID trhu musí byť kladné číslo");
        }
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Kód výsledku nemôže byť prázdny");
        }
        if (odds == null || odds.compareTo(BigDecimal.ONE) <= 0) {
            throw new IllegalArgumentException("Kurz musí byť vyšší ako 1,00");
        }
        if (result == null) {
            result = OutcomeResult.PENDING;
        }
    }

    public enum OutcomeResult {
        PENDING,
        WON,
        LOST,
        VOID
    }
}