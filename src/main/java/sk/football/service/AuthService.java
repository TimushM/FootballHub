package sk.football.service;
 
import org.mindrot.jbcrypt.BCrypt;
import sk.football.dao.AppUserDao;
import sk.football.factory.Factory;
import sk.football.model.AppUser;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.NoSuchElementException;
 
public class AuthService {
    private final AppUserDao appUserDao;
    public AuthService() {
        this(Factory.INSTANCE.getAppUserDao());

    }
 
    public AuthService(AppUserDao appUserDao) {
        if (appUserDao == null) {
            throw new IllegalArgumentException("AppUserDao nesmie byť null");

        }

        this.appUserDao = appUserDao;

    }
 
    public AppUser register(String name, String email, String password) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Meno používateľa nemôže byť prázdne");

        }

        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Zadajte platnú e-mailovú adresu");

        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Heslo musí mať aspoň 8 znakov");

        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (appUserDao.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("Používateľ s týmto e-mailom už existuje");

        }
 
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        return appUserDao.create(new AppUser(
                null,
                name.trim(),
                normalizedEmail,
                passwordHash,
                BigDecimal.ZERO

        ));

    }
 
    public AppUser authenticate(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Zadajte e-mail a heslo");

        }

        AppUser user = appUserDao.findByEmail(email.trim())
                .orElseThrow(() -> new NoSuchElementException("Nesprávny e-mail alebo heslo"));
        if (!BCrypt.checkpw(password, user.passwordHash())) {
            throw new NoSuchElementException("Nesprávny e-mail alebo heslo");
        }
        return user;
    }
}

 
