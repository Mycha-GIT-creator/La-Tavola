module com.restaurant {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;

    opens com.restaurant to javafx.fxml;
    opens com.restaurant.controller to javafx.fxml;
    opens com.restaurant.model to javafx.base, javafx.fxml;
    opens com.restaurant.util to javafx.fxml;

    exports com.restaurant;
    exports com.restaurant.controller;
    exports com.restaurant.model;
    exports com.restaurant.util;
}
