package accounts.gui;

import accounts.model.Record;
import accounts.model.RecordType;
import accounts.service.RecordManager;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javax.swing.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class AccountApp extends Application {
    private final RecordManager manager = new RecordManager();
    private VBox cardList;
    private Label balanceLabel;
    private Label statusLabel;
    private Label incomeLabel;
    private Label expenseLabel;
    private ComboBox<String> monthFilter;
    private ComboBox<String> typeFilter;

    //当前选择的所有 Record
    private ArrayList<Record> currentRecords = new ArrayList<>();

    private HBox buttonBar;
    private Button addButton;
    private Button selectModeButton;
    private Button selectAllButton;
    private Button deleteSelectedButton;

    //筛选更新状态检测
    private boolean isUpdatingFilter = false;

    //多选状态检测
    private boolean isSelectionMode = false;
    private final HashSet<Record> selectedRecords = new HashSet<Record>();

    /**
     * 刷新页面
     */
    private void refresh(ArrayList<Record> records){
        this.currentRecords = records;

        //刷新列表
        cardList.getChildren().clear();
        if (records.isEmpty()){
            cardList.getChildren().add(new Label("No records found"));
        }
        else{
            for (Record record : records){
                cardList.getChildren().add(createRecordCard(record));
            }
        }

        //刷新余额，总余额不随筛选而修改
        BigDecimal balance = manager.calculateBalance().setScale(2,RoundingMode.HALF_UP);
        balanceLabel.setText("Balance: " + balance.toPlainString());
        balanceLabel.getStyleClass().removeAll("price-income","price-expense");
        balanceLabel.getStyleClass().add(
                balance.compareTo(BigDecimal.ZERO) >= 0 ? "price-income" : "price-expense"
        );

        BigDecimal income = manager.calculateBalance(manager.getRecordsByType(RecordType.INCOME)).setScale(2,RoundingMode.HALF_UP);
        incomeLabel.setText("Income: " + income.toPlainString());

        BigDecimal expense = balance.subtract(income);
        expenseLabel.setText("Expense: " + expense.toPlainString());

        updateButtonBar();
    }

    /**
     * 根据不同模式对底部 buttonBar 进行更新
     */
    private void updateButtonBar(){
        buttonBar.getChildren().clear();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        if (isSelectionMode){
            statusLabel.setText("Selected: " + selectedRecords.size());

            //批量删除按钮
            deleteSelectedButton.setText("Delete (" + selectedRecords.size() + ")");
            deleteSelectedButton.setDisable(selectedRecords.isEmpty());

            selectModeButton.setText("Cancel");

            buttonBar.getChildren().addAll(statusLabel, spacer, selectAllButton, selectModeButton, deleteSelectedButton);
        }
        else{
            statusLabel.setText("Total: " + selectedRecords.size() + " record" + (selectedRecords.size() == 1 ? "" : "s"));
            selectModeButton.setText("Select");

            buttonBar.getChildren().addAll(statusLabel, spacer, selectModeButton, addButton);
        }
    }

    /**
     * 对所有的修改，更新所有的 Filter
     */
    private void updateFilterOptions(){
        isUpdatingFilter = true;
        try {
            String prevMonth = monthFilter.getValue();
            String prevType = typeFilter.getValue();

            TreeSet<String> months = new TreeSet<>(Comparator.reverseOrder());
            TreeSet<String> types = new TreeSet<>();

            for (Record r : manager.getRecords()){
                months.add(YearMonth.from(r.getDate()).toString());
                types.add(r.getType().getDescription());
            }

            monthFilter.getItems().setAll("All Months");
            monthFilter.getItems().addAll(months);
            monthFilter.setValue(prevMonth != null && months.contains(prevMonth) ? prevMonth : "All Months");

            typeFilter.getItems().setAll("All Types");
            typeFilter.getItems().addAll(types);
            typeFilter.setValue(prevType != null && types.contains(prevType) ? prevType : "All Types");
        }
        finally {
            isUpdatingFilter = false;
        }
    }

    /**
     * 应用 Filter 并进行刷新
     * 对于非筛选操作的刷新均需使用 applyFilters
     */
    private void applyFilters() {
        //防止多次刷新
        if (isUpdatingFilter){
            return;
        }

        String month = monthFilter.getValue();
        String type = typeFilter.getValue();

        ArrayList<Record> filtered = new ArrayList<>();
        for (Record record : manager.getRecords()){
            boolean matchMonth = month == null || month.equals("All Months") || month.equals(YearMonth.from(record.getDate()).toString());
            boolean matchType = type == null || type.equals("All Types") || type.equals(record.getType().getDescription());
            if (matchMonth && matchType) {
                filtered.add(record);
            }
        }

        refresh(filtered);
    }

    /**
     * 修改操作窗口
     * @param owner
     * @param record
     */
    private void showRecordDialog(Stage owner,Record record){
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
            updateFilterOptions();
            applyFilters();
            dialog.close();
        });

        HBox actions = new HBox(10, cancelButton, saveButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16, header, form, errorLabel, actions);
        root.setPadding(new Insets(22, 24, 20, 24));
        root.getStyleClass().add("dialog-root");

        Scene scene = new Scene(root, 380, 380);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private Label createFormLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("form-label");
        return label;
    }

    private Label createFilterLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("filter-label");
        return label;
    }

    /**
     * 每一个 Record 都封装成一个卡片
     * 包含 Record 的所有信息，删除按钮和编辑按钮
     * @param record
     * @return
     */
    private HBox createRecordCard(Record record){
        /* ====左侧区域==== */
        // 第一行显示 name，第二行显示 type+date+remark
        Label nameLabel = new Label(record.getName());
        String subtitle = record.getType().getDescription() + " · " +
                record.getDate() + " · " + record.getRemark();
        Label subLabel = new Label(subtitle);
        VBox left = new VBox(4,nameLabel,subLabel);
        nameLabel.getStyleClass().add("card-name");
        subLabel.getStyleClass().add("card-subtitle");

        /* ====中间区域==== */
        //显示该 record 的 price
        // 如果是 INCOME 则使用+号，否则为-号
        boolean isIncome = record.getType() == RecordType.INCOME;
        String prefix = isIncome ? "+" : "-";
        String priceText = prefix + record.getPrice().setScale(2, RoundingMode.HALF_UP).toPlainString();
        Label priceLabel = new Label(priceText);
        priceLabel.getStyleClass().add(isIncome ? "price-income" : "price-expense");

        /* ====右侧区域==== */
        //删除按钮
        Button deleteButton = new Button("×");
        deleteButton.getStyleClass().add("delete-button");
        deleteButton.setOnAction(event ->{
            Alert deleteAlert = new Alert(Alert.AlertType.CONFIRMATION);
            deleteAlert.initOwner(deleteButton.getScene().getWindow());
            deleteAlert.setTitle("Delete Record");
            deleteAlert.setHeaderText(null);
            deleteAlert.setContentText("Sure to delete \"" + record.getName() + "\" ?");

            DialogPane pane = deleteAlert.getDialogPane();
            pane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
            pane.getStyleClass().add("delete-alert");

            Button okButton = (Button) pane.lookupButton(ButtonType.OK);
            okButton.setText("Delete");
            okButton.getStyleClass().add("danger-button");

            Button cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);
            cancelButton.getStyleClass().add("cancel-button");

            //判断按钮事件
            Optional<ButtonType> result = deleteAlert.showAndWait();
            if(result.isPresent() && result.get() == ButtonType.OK){
                if(manager.deleteRecord(record)){
                    manager.saveRecords();
                    updateFilterOptions();
                    applyFilters();
                }
            }
        });

        //编辑按钮
        Button editButton = new Button("✎");
        editButton.getStyleClass().add("edit-button");
        editButton.setOnAction(event ->{
            showRecordDialog((Stage)editButton.getScene().getWindow(), record);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        //封装左右两侧
        HBox card = new HBox(8);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12,16,12,16));
        card.getStyleClass().add("record-card");

        //在多选状态下添加复选框
        if (isSelectionMode){
            CheckBox checkBox = new CheckBox();
            checkBox.setSelected(selectedRecords.contains(record));
            if (checkBox.isSelected()) {
                card.getStyleClass().add("record-card-selected");
            }
            checkBox.setOnAction(event -> {
                if (checkBox.isSelected()){
                    selectedRecords.add(record);
                    card.getStyleClass().add("record-card-selected");
                }
                else{
                    selectedRecords.remove(record);
                    card.getStyleClass().remove("record-card-selected");
                }
                updateButtonBar();
            });
            card.getChildren().addAll(checkBox,left,spacer,priceLabel);
        }
        else{
            card.getChildren().addAll(left,spacer,priceLabel,editButton,deleteButton);
        }

        return card;
    }

    @Override
    public void start(Stage stage){

        stage.setTitle("Accounts Manager");

        //将每个记录的 HBox 封装到一个大的 VBox 内
        cardList = new VBox(10);
        cardList.setAlignment(Pos.CENTER);
        cardList.setPadding(new Insets(16));
        cardList.getStyleClass().add("card-list");

        // 滚动界面
        ScrollPane scrollPane = new ScrollPane(cardList);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("card-scroll");

        /* ==== topBar状态栏 ==== */
        // 大标题
        Label titleLabel = new Label("Accounts Manager");
        titleLabel.getStyleClass().add("app-title");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        balanceLabel = new Label();
        incomeLabel = new Label();
        expenseLabel = new Label();
        incomeLabel.getStyleClass().add("price-subtitle");
        expenseLabel.getStyleClass().add("price-subtitle");

        VBox totalPriceVBox = new VBox(4,balanceLabel,new HBox(4,incomeLabel,expenseLabel));
        totalPriceVBox.setAlignment(Pos.CENTER_RIGHT);

        HBox topBar = new HBox(12,titleLabel,headerSpacer,totalPriceVBox);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12,16,12,16));
        topBar.getStyleClass().add("top-bar");

        /* ==== filterBar状态栏 ==== */
        //筛选月份和类别
        monthFilter = new ComboBox<>();
        typeFilter = new ComboBox<>();

        updateFilterOptions();

        monthFilter.setOnAction(event -> applyFilters());
        typeFilter.setOnAction(event -> applyFilters());

        monthFilter.getStyleClass().addAll("form-input","filter-combo");
        typeFilter.getStyleClass().addAll("form-input","filter-combo");

        //重置筛选按钮
        Button resetButton = new Button("Reset");
        resetButton.setOnAction(event ->{
            typeFilter.setValue("All Types");
            monthFilter.setValue("All Months");
            updateFilterOptions();
            applyFilters();
        });
        resetButton.getStyleClass().add("cancel-button");

        HBox filterBar = new HBox(10,
                createFilterLabel("Month:"),monthFilter,
                createFilterLabel("Type:"),typeFilter,
                resetButton);
        HBox.setMargin(resetButton,new Insets(0,0,0,5));
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(12,16,12,16));
        filterBar.getStyleClass().add("filter-bar");

        VBox headerArea = new VBox(0,topBar,filterBar);

        /* ==== 底部状态栏 ==== */
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-bar");
        statusLabel.setPadding(new Insets(8,16,12,16));

        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);

        // 添加 Record 按钮
        addButton = new Button("+ Add");
        addButton.getStyleClass().add("add-button");
        addButton.setOnAction(event -> showRecordDialog(stage,null));

        //筛选按钮
        selectModeButton = new Button("Select");
        selectModeButton.getStyleClass().add("cancel-button");
        selectModeButton.setOnAction(event -> {
            isSelectionMode = !isSelectionMode;
            if (isSelectionMode == false){
                selectedRecords.clear();
            }
            applyFilters();
        });

        //全选
        //如果全选了，则点击按钮退出全选状态
        //如果没全选，则点击按钮进入全选状态
        selectAllButton = new Button("Select All");
        selectAllButton.getStyleClass().add("cancel-button");
        selectAllButton.setOnAction(event -> {
            boolean isAllSelected = !selectedRecords.isEmpty() && selectedRecords.containsAll(currentRecords);
            selectAllButton.setText(isAllSelected ? "Clear All" : "Select All");
            selectAllButton.setDisable(currentRecords.isEmpty());
            if (isAllSelected){
                selectedRecords.removeAll(currentRecords);
            }
            else{
                selectedRecords.addAll(currentRecords);
            }
            applyFilters();
        });

        //删除 Selected 的记录
        deleteSelectedButton = new Button("Delete Selected");
        deleteSelectedButton.getStyleClass().add("danger-button");
        deleteSelectedButton.setOnAction(event -> {
            if (selectedRecords.isEmpty()){
                return;
            }
            int count = selectedRecords.size();

            //确认删除
            Alert deleteAlert = new Alert(Alert.AlertType.CONFIRMATION);
            deleteAlert.initOwner(deleteSelectedButton.getScene().getWindow());
            deleteAlert.setTitle("Delete Confirmation");
            deleteAlert.setHeaderText(null);
            deleteAlert.setContentText("Sure to delete " + count + " selected record" + (count == 1 ? "" : "s") + "?");

            DialogPane pane = deleteAlert.getDialogPane();
            pane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
            pane.getStyleClass().add("delete-alert");

            Button okButton = (Button) pane.lookupButton(ButtonType.OK);
            okButton.setText("Delete (" + count + ")");
            okButton.getStyleClass().add("danger-button");

            Button cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);
            cancelButton.getStyleClass().add("cancel-button");

            Optional<ButtonType> result = deleteAlert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK){
                if(manager.deleteRecord(selectedRecords)){
                    manager.saveRecords();
                }
                selectedRecords.clear();
                isSelectionMode = false;
                updateFilterOptions();
                applyFilters();
            }
        });

        // 按钮栏
        buttonBar = new HBox(12);
        buttonBar.setAlignment(Pos.CENTER_LEFT);
        buttonBar.setPadding(new Insets(12,16,12,16));
        buttonBar.getStyleClass().add("bottom-bar");

        applyFilters();

        // 使用 BorderPane 整合所有元素
        BorderPane root = new BorderPane();
        root.setTop(headerArea);
        root.setCenter(scrollPane);
        root.setBottom(buttonBar);

        Scene scene = new Scene(root,560,640);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }
}
