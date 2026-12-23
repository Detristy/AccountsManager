package accounts.gui;

import accounts.model.Record;
import accounts.model.RecordType;
import accounts.service.RecordManager;
import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AccountApp extends Application {
    @Override
    public void start(Stage stage){
        stage.setTitle("Accounts Test");

        RecordManager manager = new RecordManager();
        ObservableList<Record> records = FXCollections.observableArrayList(manager.getRecords());

        TableView<Record> table = new TableView<>();

        TableColumn<Record,String> nameCol = new TableColumn<>("Name");
        nameCol.setMinWidth(200);
        nameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));

        TableColumn<Record, BigDecimal> priceCol = new TableColumn<>("Price");
        priceCol.setMinWidth(100);
        priceCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getPrice()));

        TableColumn<Record, RecordType> typeCol = new TableColumn<>("Type");
        typeCol.setMinWidth(100);
        typeCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getType()));

        TableColumn<Record, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setMinWidth(150);
        dateCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getDate()));

        TableColumn<Record, String> remarkCol = new TableColumn<>("Remark");
        remarkCol.setMinWidth(400);
        remarkCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRemark()));

        table.getColumns().addAll(List.of(
                nameCol,
                priceCol,
                typeCol,
                dateCol,
                remarkCol
        ));

        table.setItems(records);

        Scene scene = new Scene(table,960,540);
        stage.setScene(scene);
        stage.show();
    }
}
