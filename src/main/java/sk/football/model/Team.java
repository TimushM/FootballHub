package sk.football.model;

public record Team(
        Long id,
        Long externalId,
        String name,
        String shortName,
        String tla,
        String crestUrl,
        TeamType type,
        String country,
        String stadium,
        Integer foundedYear
) {
    public Team {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Názov tímu nemôže byť prázdny");
        }
        if (type == null) {
            throw new IllegalArgumentException("Typ tímu nemôže byť null");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Krajina tímu nemôže byť prázdna");
        }
        if (foundedYear != null && (foundedYear < 1800 || foundedYear > 3000)) {
            throw new IllegalArgumentException("Rok založenia je mimo podporovaného rozsahu");
        }
    }

    public enum TeamType {
        CLUB,
        NATIONAL
    }
}
