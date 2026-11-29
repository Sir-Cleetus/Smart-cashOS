package cash.sample.builders.interfaces;

import javafx.scene.control.Alert;

public interface AlertBuilder {
    /* We are only creating a subsection of the methods for an alert.
    *  This is simply because there is no direct use-case at the current moment.
    *  The implementation can be extended upon if needed, or changed entirely as required.
    *                           - Stu
    */
    void setAlertType(Alert.AlertType alertType);
    void setAlertTitle(String title);
    void setAlertHeaderText(String headerText);
    void setAlertContentText(String contentText);
}
