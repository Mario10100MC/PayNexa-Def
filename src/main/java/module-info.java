module org.paynexa {
    requires transitive javafx.base;
    requires transitive javafx.controls;
    requires transitive javafx.graphics;
    requires transitive java.sql;
    requires transitive javafx.fxml;
    requires java.desktop;
    requires com.github.librepdf.openpdf;

    exports org.paynexa;
    opens org.paynexa to javafx.fxml;
}
