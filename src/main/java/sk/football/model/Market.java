package sk.football.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Market(
        Long id,
        Long matchId,
        MarketType type,
        BigDecimal line,
        MarketStatus status,
        LocalDateTime createdAt
) {
    public Market {
        if (matchId == null || matchId <= 0) {
            throw new IllegalArgumentException("ID zápasu musí byť kladné číslo");
        }
        if (type == null) {
            throw new IllegalArgumentException("Typ trhu nemôže byť null");
        }
        if (line != null && line.signum() < 0) {
            throw new IllegalArgumentException("Hranica trhu nemôže byť záporná");
        }
        if (status == null) {
            status = MarketStatus.OPEN;
        }
    }

    public enum MarketType {
        MATCH_RESULT,
        TOTAL_GOALS
    }

    public enum MarketStatus {
        OPEN,
        CLOSED,
        SETTLED
    }
}