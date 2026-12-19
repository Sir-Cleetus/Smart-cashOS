package cash.sample.factories;

import cash.sample.config.DatabaseConfig;
import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

public final class MySqlDataSourceFactory {
    private MySqlDataSourceFactory() {
        throw new UnsupportedOperationException("MySqlDataSourceFactory cannot be instantiated.");
    }

    public static DataSource createDataSource(DatabaseConfig config) {
        MysqlDataSource mysqlDataSource = new MysqlDataSource();
        mysqlDataSource.setURL(config.getUrl());
        mysqlDataSource.setUser(config.getUser());
        mysqlDataSource.setPassword(config.getPassword());

        return mysqlDataSource;
    }
}
