package sk.football.service;

import sk.football.dao.TeamDao;
import sk.football.factory.Factory;
import sk.football.model.Team;

import java.util.List;
import java.util.Optional;

public class TeamService {

    private final TeamDao teamDao;

    public TeamService() {
        this(Factory.INSTANCE.getTeamDao());
    }

    public TeamService(TeamDao teamDao) {
        if (teamDao == null) {
            throw new IllegalArgumentException("TeamDao nesmie byť null");
        }
        this.teamDao = teamDao;
    }

    public List<Team> findAll() {
        return teamDao.findAll();
    }

    public Optional<Team> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID tímu musí byť kladné číslo");
        }
        return teamDao.findById(id);
    }

    public List<Team> findByName(String name) {
        if (name == null || name.isBlank()) {
            return List.of();
        }
        return teamDao.findByName(name.trim());
    }

    public Team create(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("Tím nesmie byť null");
        }
        return teamDao.create(team);
    }

    public Team update(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("Tím nesmie byť null");
        }
        if (team.id() == null || team.id() <= 0) {
            throw new IllegalArgumentException("Tím musí mať platné ID");
        }
        return teamDao.update(team);
    }

    public boolean deleteById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID tímu musí byť kladné číslo");
        }
        return teamDao.deleteById(id);
    }
}