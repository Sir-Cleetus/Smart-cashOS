package cash.sample.data;

import cash.sample.builders.User;
import cash.sample.utils.SceneNavigator;

import javax.sql.DataSource;

public class AppContext {
    private User currentUser;
    private long startShift;
    private long endShift;
    private final DataSource dataSource;
    private SceneNavigator navigator;

    public AppContext(DataSource providedSource) {
        this.dataSource = providedSource;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public long getStartShift() {
        return startShift;
    }

    public void setStartShift(long startShift) {
        this.startShift = startShift;
    }

    public long getEndShift() {
        return endShift;
    }

    public void setEndShift(long endShift) {
        this.endShift = endShift;
    }

    public DataSource getAppContextDataSource() {
        return dataSource;
    }

    public SceneNavigator getNavigator() {
        return navigator;
    }

    public void setNavigator(SceneNavigator navigator) {
        this.navigator = navigator;
    }
}
