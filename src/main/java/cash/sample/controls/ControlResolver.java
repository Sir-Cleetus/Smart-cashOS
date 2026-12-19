package cash.sample.controls;

import cash.sample.builders.User;
import javafx.fxml.FXMLLoader;

import javax.sql.DataSource;

public final class ControlResolver {
    private ControlResolver() {
        throw new UnsupportedOperationException("ControlResolve cannot be instantiated.");
    }

    public static void resolveDeps(FXMLLoader loader, DataSource source) {
        loader.setControllerFactory(classType -> {

            /* This will extend over time if more types of controls are added.
             * For now, with only two, a simple if statement will suffice.
             * However, should more types of controls be required, this will need revamping.
             * Lest we want to spend time making an extremely large if statement.
             *                             - Stu
             */
            if (classType == Controls.class) {
                return new Controls(source, null);
            }

            if(classType == AdminControls.class) {
                return new AdminControls(source, null);
            }

            throw new IllegalArgumentException("Unknown control.");
        });
    }

    public static void resolveDeps(FXMLLoader loader, DataSource source, User user) {
        loader.setControllerFactory(classType -> {
            // Same rules as previous comment apply here. -Stu
            if (classType == Controls.class) {
                return new Controls(source, user);
            }

            if(classType == AdminControls.class) {
                return new AdminControls(source, user);
            }

            throw new IllegalArgumentException("Unknown control.");
        });
    }
}