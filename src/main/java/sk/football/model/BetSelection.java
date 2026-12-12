package sk.football.model;

import java.math.BigDecimal;

public record BetSelection(
        Long id,
        Long betId,
        Long outcomeId,
        BigDecimal oddsAtPlacement,
        SelectionResult result
) {
    public BetSelection {
        if (betId == null || betId <= 0) {
            throw new IllegalArgumentException("ID tiketu musí byť kladné číslo");
        }
        if (outcomeId == null || outcomeId <= 0) {
            throw new IllegalArgumentException("ID možnosti stávky musí byť kladné číslo");
        }
        if (oddsAtPlacement == null || oddsAtPlacement.compareTo(BigDecimal.ONE) <= 0) {
            throw new IllegalArgumentException("Kurz pri podaní musí byť vyšší ako 1,00");
        }
        if (result == null) {
            result = SelectionResult.PENDING;
        }
    }

    public enum SelectionResult {
        PENDING,
        WON,
        LOST,
        VOID
    }
}
