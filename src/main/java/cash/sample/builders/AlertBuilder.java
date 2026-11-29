package cash.sample.builders;

import javafx.scene.control.Alert;

public class AlertBuilder implements cash.sample.builders.interfaces.AlertBuilder {
    private Alert.AlertType alertType = Alert.AlertType.ERROR;
    private String alertTitle = "Ooops";
    private String alertHeaderText = "Something didn't go quite as expected.";
    private String alertContentText;

    @Override
    public void setAlertType(Alert.AlertType alertType) {
        this.alertType = alertType;
    }

    @Override
    public void setAlertTitle(String title) {
        this.alertTitle = title;
    }

    @Override
    public void setAlertHeaderText(String headerText) {
        this.alertHeaderText = headerText;
    }

    @Override
    public void setAlertContentText(String contentText) {
        this.alertContentText = contentText;
    }

    public Alert getCreatedAlert() {
        Alert newAlert = new Alert(this.alertType);
        newAlert.setTitle(this.alertTitle);
        newAlert.setHeaderText(this.alertHeaderText);
        newAlert.setContentText(this.alertContentText);

        return newAlert;
    }
}
