module mx.uv.fei.belempointofsale {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires java.xml;
    requires org.slf4j;
    requires com.fazecast.jSerialComm;

    opens mx.uv.fei.belempointofsale.presentation to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.icon to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.control to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.dialog to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.products to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.checkout to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.credit to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.cash to javafx.fxml;
    opens mx.uv.fei.belempointofsale.presentation.reports to javafx.fxml;
    exports mx.uv.fei.belempointofsale;
}
