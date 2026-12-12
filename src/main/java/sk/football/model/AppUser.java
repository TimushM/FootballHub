package sk.football.model;

import java.math.BigDecimal;

public record AppUser(
        Long id,
        String name,
        String email,
        String passwordHash,
        BigDecimal balance
) {
    public AppUser {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Meno používateľa nemôže byť prázdne");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("E-mail používateľa nie je platný");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Hash hesla nemôže byť prázdny");
        }
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("Zostatok nemôže byť záporný");
        }
    }
}
