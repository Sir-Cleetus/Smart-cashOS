module cash.sample {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires io.github.cdimascio.dotenv.java;
    requires java.naming;

    opens cash.sample to javafx.fxml;
    exports cash.sample;
    exports cash.sample.controls;
    opens cash.sample.controls to javafx.fxml;
    opens cash.sample.factories to javafx.fxml;
    exports cash.sample.factories;
    exports cash.sample.builders.enums;
    exports cash.sample.builders;
    opens cash.sample.builders to javafx.fxml;
    exports cash.sample.data;
    opens cash.sample.data to javafx.fxml;
}