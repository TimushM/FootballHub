package sk.football.model;

import java.time.LocalDate;

public record Player(
        Long id,
        Long externalId,
        Long teamId,
        String displayName,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String country,
        String position,
        Integer shirtNumber,
        Integer heightCm,
        LocalDate contractStart,
        LocalDate contractUntil,
        int matchesPlayed,
        int goals,
        int assists,
        int yellowCards,
        int redCards
) {
    public Player {
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Zobrazované meno hráča nemôže byť prázdne");
        }
        if (firstName == null) {
            firstName = "";
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Priezvisko hráča nemôže byť prázdne");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Krajina hráča nemôže byť prázdna");
        }
        if (position == null || position.isBlank()) {
            throw new IllegalArgumentException("Pozícia hráča nemôže byť prázdna");
        }
        if (shirtNumber != null && shirtNumber < 0) {
            throw new IllegalArgumentException("Číslo dresu nemôže byť záporné");
        }
        if (heightCm != null && heightCm <= 0) {
            throw new IllegalArgumentException("Výška musí byť kladná");
        }
        if (contractStart != null && contractUntil != null && contractUntil.isBefore(contractStart)) {
            throw new IllegalArgumentException("Koniec zmluvy nemôže byť pred jej začiatkom");
        }
        if (matchesPlayed < 0 || goals < 0 || assists < 0 || yellowCards < 0 || redCards < 0) {
            throw new IllegalArgumentException("Štatistiky hráča nemôžu byť záporné");
        }
    }
}
