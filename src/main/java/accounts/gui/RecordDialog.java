package accounts.gui;

import accounts.model.Record;
import accounts.model.RecordType;
import accounts.service.RecordManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class RecordDialog {
    private RecordDialog() {}

    /**
     * 修改操作窗口
     * @param owner
     * @param record
     */
    public static void showRecordDialog(Stage owner, RecordManager manager, Record record, Runnable onSaved){
        boolean isEdit = record != null;

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle(isEdit ? "Edit Record" : "Add Record");
        dialog.setResizable(false);

        // 弹窗标题区
        Label heading = new Label(isEdit ? "Edit Record" : "New Record");
        heading.getStyleClass().add("dialog-title");
        Label hint = new Label(isEdit
                ? "Update the details below and save your changes."
                : "Fill in the details below to log a transaction.");
        hint.getStyleClass().add("dialog-subtitle");
        VBox header = new VBox(4, heading, hint);

        // 填写控件
        TextField nameField = new TextField();
        nameField.setPromptText("e.g. Dinner / Coffee");
        nameField.getStyleClass().add("form-input");

        TextField priceField = new TextField();
        priceField.setPromptText("e.g. 10.00");
        priceField.getStyleClass().add("form-input");

        ComboBox<RecordType> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(RecordType.values());
        typeBox.setValue(RecordType.FOOD);
        typeBox.setMaxWidth(Double.MAX_VALUE);
        typeBox.getStyleClass().add("form-input");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.getStyleClass().add("form-input");

        TextField remarkField = new TextField();
        remarkField.setPromptText("Optional");
        remarkField.getStyleClass().add("form-input");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");

        //若处于编辑模式，则预填表单
        if (isEdit){
            nameField.setText(record.getName());
            priceField.setText(record.getPrice().setScale(2, RoundingMode.HALF_UP).toPlainString());
            datePicker.setValue(record.getDate());
            typeBox.setValue(record.getType());
            remarkField.setText(record.getRemark());
        }

        // 两列表单（标签列固定，输入列自动撑满）
        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(12);
        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(60);
        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(labelCol, fieldCol);

        form.addRow(0, createFormLabel("Name"), nameField);
        form.addRow(1, createFormLabel("Price"), priceField);
        form.addRow(2, createFormLabel("Type"), typeBox);
        form.addRow(3, createFormLabel("Date"), datePicker);
        form.addRow(4, createFormLabel("Remark"), remarkField);

        // 取消按钮
        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().add("cancel-button");
        cancelButton.setCancelButton(true);
        cancelButton.setOnAction(event -> dialog.close());

        // 保存按钮
        Button saveButton = new Button(isEdit ? "Save Changes" : "Save Record");
        saveButton.getStyleClass().add("add-button");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(event -> {
            //获取编辑信息
            String name = nameField.getText().trim();
            if (name.isEmpty()){
                errorLabel.setText("Please enter a name.");
                return;
            }

            BigDecimal price;
            try{
                price = new BigDecimal(priceField.getText().trim());
                if (price.compareTo(BigDecimal.ZERO) < 0){
                    errorLabel.setText("Price cannot be negative.");
                    return;
                }
            }
            catch (NumberFormatException e){
                errorLabel.setText("Please enter a valid number for price.");
                return;
            }

            RecordType type = typeBox.getValue();
            LocalDate date = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();
            String remark = remarkField.getText().trim();

            //如果是编辑模式，直接对record进行修改
            //否则使用 addRecord 添加
            if (isEdit){
                record.setName(name);
                record.setPrice(price);
                record.setDate(date);
                record.setType(type);
                record.setRemark(remark);
                manager.updateRecord(record);
            }
            else{
                if (remark.isEmpty()){
                    manager.addRecord(name,price,type,date);
                }
                else{
                    manager.addRecord(name,price,type,remark,date);
                }
            }

            manager.saveRecords();
            if (onSaved != null){
                onSaved.run();
            }
            dialog.close();
        });

        HBox actions = new HBox(10, cancelButton, saveButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16, header, form, errorLabel, actions);
        root.setPadding(new Insets(22, 24, 20, 24));
        root.getStyleClass().add("dialog-root");

        Scene scene = new Scene(root, 380, 380);
        scene.getStylesheets().add(RecordDialog.class.getResource("/style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private static Label createFormLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("form-label");
        return label;
    }
}
