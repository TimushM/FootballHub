package sk.football.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Transfer(
        Long id,
        String externalId,
        Long playerId,
        Long fromTeamId,
        Long toTeamId,
        String fromTeamName,
        String toTeamName,
        LocalDate transferDate,
        TransferType type,
        BigDecimal feeEur,
        String source,
        LocalDateTime fetchedAt
) {
    public Transfer {
        if (playerId == null || playerId <= 0) {
            throw new IllegalArgumentException("ID hráča musí byť kladné číslo");
        }
        if (fromTeamId != null && fromTeamId <= 0) {
            throw new IllegalArgumentException("ID pôvodného tímu musí byť kladné číslo");
        }
        if (toTeamId != null && toTeamId <= 0) {
            throw new IllegalArgumentException("ID nového tímu musí byť kladné číslo");
        }
        if (transferDate == null) {
            throw new IllegalArgumentException("Dátum prestupu nemôže byť null");
        }
        if (type == null) {
            type = TransferType.UNKNOWN;
        }
        if (feeEur != null && feeEur.signum() < 0) {
            throw new IllegalArgumentException("Poplatok za prestup nemôže byť záporný");
        }
        if (source == null || source.isBlank()) {
            source = "MANUAL";
        }
    }

    public enum TransferType {
        PERMANENT,
        LOAN,
        FREE,
        UNKNOWN
    }
}