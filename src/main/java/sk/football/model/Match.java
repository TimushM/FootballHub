package sk.football.model;

import java.time.LocalDateTime;

public record Match(
        Long id,
        Long externalId,
        Long homeTeamId,
        Long awayTeamId,
        String competition,
        String competitionCode,
        String season,
        LocalDateTime kickoffAt,
        Integer homeScore,
        Integer awayScore,
        MatchStatus status
) {
    public Match {
        if (homeTeamId == null || awayTeamId == null) {
            throw new IllegalArgumentException("Obe ID tímov sú povinné");
        }
        if (homeTeamId.equals(awayTeamId)) {
            throw new IllegalArgumentException("Domáci a hosťujúci tím musia byť rozdielne");
        }
        if (competition == null || competition.isBlank()) {
            throw new IllegalArgumentException("Súťaž nemôže byť prázdna");
        }
        if (season == null || season.isBlank()) {
            throw new IllegalArgumentException("Sezóna nemôže byť prázdna");
        }
        if (kickoffAt == null) {
            throw new IllegalArgumentException("Čas začiatku zápasu nemôže byť null");
        }
        if (status == null) {
            status = MatchStatus.SCHEDULED;
        }
        if ((homeScore != null && homeScore < 0) || (awayScore != null && awayScore < 0)) {
            throw new IllegalArgumentException("Skóre nemôže byť záporné");
        }
    }

    public enum MatchStatus {
        SCHEDULED,
        LIVE,
        FINISHED,
        POSTPONED,
        CANCELLED
    }
}
