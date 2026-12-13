package sk.football.dao.jdbc;

import org.springframework.jdbc.support.KeyHolder;

import java.util.List;
import java.util.Map;

final class JdbcGeneratedId {

    private JdbcGeneratedId() {
    }

    static Number from(KeyHolder keyHolder) {
        List<Map<String, Object>> keyRows = keyHolder.getKeyList();
        if (keyRows.isEmpty()) {
            throw new IllegalStateException("Databáza nevrátila vygenerované ID");
        }
        Object id = keyRows.get(0).entrySet().stream()
                .filter(entry -> "id".equalsIgnoreCase(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
        if (id instanceof Number number) {
            return number;
        }
        throw new IllegalStateException("Databáza nevrátila vygenerované ID");
    }
}
