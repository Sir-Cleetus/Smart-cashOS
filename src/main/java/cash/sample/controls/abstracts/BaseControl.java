package cash.sample.controls.abstracts;

import cash.sample.builders.User;
import cash.sample.data.AppContext;

import javax.sql.DataSource;

public abstract class BaseControl {
    protected final AppContext appContext;

    public BaseControl(AppContext providedContext) {
        this.appContext = providedContext;
    }
}