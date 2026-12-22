package cash.sample.controls.abstracts;

import cash.sample.data.AppContext;

public abstract class BaseControl {
    protected final AppContext appContext;

    public BaseControl(AppContext providedContext) {
        this.appContext = providedContext;
    }
}