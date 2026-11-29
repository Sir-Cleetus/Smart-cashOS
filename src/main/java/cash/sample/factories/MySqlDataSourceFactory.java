package cash.sample.factories;

import cash.sample.config.DatabaseConfig;
import cash.sample.factories.interfaces.DataSourceFactory;
import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

public class MySqlDataSourceFactory implements DataSourceFactory {
    public MySqlDataSourceFactory() {

    }

    public DataSource createDataSource(DatabaseConfig config) {
        MysqlDataSource mysqlDataSource = new MysqlDataSource();
        mysqlDataSource.setURL(config.getUrl());
        mysqlDataSource.setUser(config.getUser());
        mysqlDataSource.setPassword(config.getPassword());

        return mysqlDataSource;
    }
}
