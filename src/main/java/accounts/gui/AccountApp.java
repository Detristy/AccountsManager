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
import javafx.stage.Stage;

import javax.swing.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.*;

public class AccountApp extends Application {
    private Stage primaryStage;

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

    //搜索框
    private TextField searchField;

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
                HBox card = RecordCard.create(
                        record,
                        isSelectionMode,
                        selectedRecords.contains(record),
                        checked -> {
                            if (checked){
                                selectedRecords.add(record);
                            }
                            else{
                                selectedRecords.remove(record);
                            }
                            updateButtonBar();
                        },
                        () -> {
                            RecordDialog.showRecordDialog(
                                    primaryStage,
                                    manager,
                                    record,
                                    () -> {
                                        updateFilterOptions();
                                        applyFilters();
                                    }
                            );
                        },
                        () -> {
                            boolean confirmed = DialogHelper.confirmDelete(
                                    primaryStage,
                                    "Delete Record",
                                    "Sure to delete \"" + record.getName() + "\" ?",
                                    "Delete"
                            );
                            if (confirmed && manager.deleteRecord(record)){
                                manager.saveRecords();
                                updateFilterOptions();
                                applyFilters();
                            }
                        }
                );
                cardList.getChildren().add(card);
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

            boolean isAllSelected = !selectedRecords.isEmpty() && selectedRecords.containsAll(currentRecords);
            selectAllButton.setText(isAllSelected ? "Clear All" : "Select All");
            selectAllButton.setDisable(currentRecords.isEmpty());

            buttonBar.getChildren().addAll(statusLabel, spacer, selectAllButton, selectModeButton, deleteSelectedButton);
        }
        else{
            statusLabel.setText("Total: " + currentRecords.size() + " record" + (currentRecords.size() == 1 ? "" : "s"));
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
        String key = searchField.getText();

        ArrayList<Record> filtered = new ArrayList<>();
        for (Record record : manager.getRecords()){
            boolean matchMonth = month == null || month.equals("All Months") || month.equals(YearMonth.from(record.getDate()).toString());
            boolean matchType = type == null || type.equals("All Types") || type.equals(record.getType().getDescription());
            boolean matchKey = key == null || record.getName().toLowerCase().contains(key.toLowerCase())
                    || (record.getRemark() != null && record.getRemark().toLowerCase().contains(key.toLowerCase()));
            if (matchMonth && matchType && matchKey) {
                filtered.add(record);
            }
        }

        refresh(filtered);
    }

    private Label createFilterLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("filter-label");
        return label;
    }

    @Override
    public void start(Stage stage){
        this.primaryStage = stage;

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

        /* ==== searchBar 搜索栏 ==== */
        searchField = new TextField();
        searchField.setPromptText("Search by name or remark...");
        searchField.getStyleClass().add("form-input");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            applyFilters();
        });

        HBox searchBar = new HBox(12,createFilterLabel("Search"),searchField);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(12,16,12,16));
        searchBar.getStyleClass().add("filter-bar");

        /* ==== filterBar 状态栏 ==== */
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
            searchField.clear();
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

        VBox headerArea = new VBox(0,topBar,searchBar,filterBar);

        /* ==== 底部状态栏 ==== */
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-bar");
        statusLabel.setPadding(new Insets(8,16,12,16));

        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);

        // 添加 Record 按钮
        addButton = new Button("+ Add");
        addButton.getStyleClass().add("add-button");
        addButton.setOnAction(event -> {
            RecordDialog.showRecordDialog(
                    stage,
                    manager,
                    null,
                    () -> {
                        updateFilterOptions();
                        applyFilters();
                    }
            );
        });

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
            boolean confirmed = DialogHelper.confirmDelete(
                    deleteSelectedButton.getScene().getWindow(),
                    "Delete Confirmation",
                    "Sure to delete " + count + " selected record" + (count == 1 ? "" : "s") + "?",
                    "Delete (" + count + ")"
            );
            if (confirmed){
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
