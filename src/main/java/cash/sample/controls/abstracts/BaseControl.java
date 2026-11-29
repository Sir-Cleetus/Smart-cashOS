package cash.sample.controls.abstracts;

import javax.sql.DataSource;

public abstract class BaseControl {
    protected final DataSource dataSource;

    public BaseControl(DataSource source) {
        this.dataSource = source;
    }
}