package cash.sample.config;

import io.github.cdimascio.dotenv.Dotenv;

public final class DatabaseLoader {
    private DatabaseLoader() {

    }

    public static DatabaseConfig loadEnvironment() {
        Dotenv dotenv = Dotenv.load();

        // Additional environment, config, or other checks can be done within the loader.
        // It's why they are saved in a variables, instead of instant pass to the function.

        String url = dotenv.get("DB_URL");
        String user = dotenv.get("DB_USER");
        String password = dotenv.get("DB_PASSWORD");

        return new DatabaseConfig(url, user, password);
    }
}
