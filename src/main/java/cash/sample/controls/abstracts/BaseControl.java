package cash.sample.controls.abstracts;

import cash.sample.builders.User;

import javax.sql.DataSource;

public abstract class BaseControl {
    protected final DataSource dataSource;
    protected User currentUser;

    public BaseControl(DataSource source, User user) {
        this.dataSource = source;
        this.currentUser = user;
    }
}