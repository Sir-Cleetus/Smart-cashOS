package cash.sample.config;

public final class DatabaseConfig {
    private final String url;
    private final String user;
    private final String password;

    public DatabaseConfig(String url, String user, String password) {
        if(url == null) {
            throw new NullPointerException("url cannot be null for connection.");
        }

        if(url.isBlank()) {
            throw new IllegalArgumentException("url cannot be empty for connection.");
        }

        if(user == null) {
            throw new NullPointerException("user cannot be null for connection.");
        }

        if(user.isBlank()) {
            throw new IllegalArgumentException("user cannot be empty for connection.");
        }

        if(password == null) {
            throw new NullPointerException("password cannot be null for connection.");
        }

        if(password.isBlank()) {
            throw new IllegalArgumentException("password cannot be empty for connection.");
        }

        this.url = url;
        this.user = user;
        this.password = password;
    }

    public String getUrl() {
        return this.url;
    }

    public String getUser() {
        return this.user;
    }

    public String getPassword() {
        return this.password;
    }
}
