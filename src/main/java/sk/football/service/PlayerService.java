package sk.football.service;

import sk.football.dao.PlayerDao;
import sk.football.factory.Factory;
import sk.football.model.Player;

import java.util.List;
import java.util.Optional;

public class PlayerService {

    private final PlayerDao playerDao;

    public PlayerService() {
        this(Factory.INSTANCE.getPlayerDao());
    }

    public PlayerService(PlayerDao playerDao) {
        if (playerDao == null) {
            throw new IllegalArgumentException("PlayerDao nesmie byť null");
        }
        this.playerDao = playerDao;
    }

    public List<Player> findAll() {
        return playerDao.findAll();
    }

    public Optional<Player> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID hráča musí byť kladné číslo");
        }
        return playerDao.findById(id);
    }

    public List<Player> findByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return playerDao.findByName(name.trim());
    }

    public List<Player> findByTeamId(long teamId) {
        if (teamId <= 0) {
            throw new IllegalArgumentException("ID tímu musí byť kladné číslo");
        }
        return playerDao.findByTeamId(teamId);
    }

    public Player create(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Hráč nesmie byť null");
        }
        return playerDao.create(player);
    }

    public Player update(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Hráč nesmie byť null");
        }
        if (player.id() == null || player.id() <= 0) {
            throw new IllegalArgumentException("Hráč musí mať platné ID");
        }
        return playerDao.update(player);
    }

    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID hráča musí byť kladné číslo");
        }
        return playerDao.deleteById(id);
    }
}
