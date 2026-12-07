package sk.football.util;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import javax.sql.DataSource;

public final class Db {
    private static HikariDataSource dataSource;
    private Db() {

    }

    public static synchronized DataSource dataSource(){
        if (dataSource == null){
            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(Config.dbUrl());
            cfg.setUsername(Config.dbUser());
            cfg.setPassword(Config.dbPassword());
            cfg.setMaximumPoolSize(5);
            dataSource = new HikariDataSource(cfg);
        }
        return dataSource;
    }

    public static JdbcTemplate jdbcTemplate() {
        return new JdbcTemplate(dataSource());
    }

    public static TransactionTemplate transactionTemplate() {
        return new TransactionTemplate(new DataSourceTransactionManager(dataSource()));
    }

    public static synchronized void close(){
        if (dataSource != null){
            dataSource.close();
            dataSource = null;
        }
    }
}
