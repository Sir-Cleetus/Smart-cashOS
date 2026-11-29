package cash.sample.factories.interfaces;

import cash.sample.config.DatabaseConfig;

import javax.sql.DataSource;

public interface DataSourceFactory {
    DataSource createDataSource(DatabaseConfig config);
}
