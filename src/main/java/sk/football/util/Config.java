package sk.football.util;

public class Config {
    private Config(){

    }
     private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value != null && !value.isBlank() ? value : defaultValue;
    }

    public static String dbUrl() {
        return env("DB_URL", "jdbc:postgresql://localhost:5432/football");
    }

    public static String dbUser() {
        return env("DB_USER", "football");
    }

    public static String dbPassword() {
        return env("DB_PASSWORD", "football");
    }
    
}
