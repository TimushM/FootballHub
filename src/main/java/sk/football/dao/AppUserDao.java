package sk.football.dao;

import sk.football.model.AppUser;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AppUserDao {

    List<AppUser> findAll();

    Optional<AppUser> findById(long id);

    Optional<AppUser> findByEmail(String email);

    AppUser create(AppUser user);

    AppUser update(AppUser user);

    boolean updateBalance(long id, BigDecimal balance);

    boolean debitBalance(long id, BigDecimal amount);

    boolean creditBalance(long id, BigDecimal amount);

    boolean deleteById(long id);
}