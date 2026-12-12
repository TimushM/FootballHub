package sk.football.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Bet(
        Long id,
        Long userId,
        BetType type,
        BigDecimal stakeEur,
        BigDecimal totalOdds,
        BigDecimal potentialPayoutEur,
        BetStatus status,
        LocalDateTime placedAt,
        LocalDateTime settledAt
) {
    public Bet {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("ID používateľa musí byť kladné číslo");
        }
        if (type == null) {
            throw new IllegalArgumentException("Typ tiketu nemôže byť null");
        }
        if (stakeEur == null || stakeEur.signum() <= 0) {
            throw new IllegalArgumentException("Vklad musí byť kladné číslo");
        }
        if (totalOdds == null || totalOdds.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("Celkový kurz musí byť aspoň 1,00");
        }
        if (potentialPayoutEur == null || potentialPayoutEur.signum() < 0) {
            throw new IllegalArgumentException("Možná výhra nemôže byť záporná");
        }
        if (status == null) {
            status = BetStatus.PENDING;
        }
    }

    public enum BetType {
        SINGLE,
        EXPRESS
    }

    public enum BetStatus {
        PENDING,
        WON,
        LOST,
        VOID
    }
}
