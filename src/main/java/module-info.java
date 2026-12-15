module cl.duoc.zeppeli {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.zeppeli to javafx.fxml;
    opens cl.duoc.zeppeli.controller to javafx.fxml;
    opens cl.duoc.zeppeli.model to javafx.base, javafx.fxml;

    exports cl.duoc.zeppeli;
    exports cl.duoc.zeppeli.controller;
    exports cl.duoc.zeppeli.model;
}
