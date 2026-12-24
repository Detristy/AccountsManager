package accounts.gui;

import accounts.model.Record;
import accounts.model.RecordType;
import accounts.service.RecordManager;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class AccountApp extends Application {
    private HBox createRecordCard(Record record){
        /**
         * 左侧区域：第一行显示 name，第二行显示 type+date+remark
         */
        Label nameLabel = new Label(record.getName());
        String subtitle = record.getType().getDescription() + " · " +
                record.getDate() + " · " + record.getRemark();
        Label subLabel = new Label(subtitle);
        VBox left = new VBox(4,nameLabel,subLabel);
        nameLabel.getStyleClass().add("card-name");
        subLabel.getStyleClass().add("card-subtitle");

        /**
         * 右侧区域
         * 显示该 record 的 price
         * 如果是 INCOME 则使用+号，否则为-号
         */
        boolean isIncome = record.getType() == RecordType.INCOME;
        String prefix = isIncome ? "+" : "-";
        String priceText = prefix + record.getPrice().setScale(2, RoundingMode.HALF_UP).toPlainString();
        Label priceLabel = new Label(priceText);
        priceLabel.getStyleClass().add(isIncome ? "price-income" : "price-expense");

        /**
         * 排版弹簧
         */
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        /**
         * 封装左右两侧的内容
         */
        HBox card = new HBox(4,left,spacer,priceLabel);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(12,16,12,16));
        card.getStyleClass().add("record-card");

        return card;
    }

    @Override
    public void start(Stage stage){

        stage.setTitle("Accounts Test");

        RecordManager manager = new RecordManager();
        ObservableList<Record> records = FXCollections.observableArrayList(manager.getRecords());

        /**
         * 将每个记录的 HBox 封装到一个大的 VBox 内
         */
        VBox cardList = new VBox(10);
        cardList.setAlignment(Pos.CENTER);
        cardList.setPadding(new Insets(16));
        if (records.isEmpty()){
            cardList.getChildren().add(new Label("No records found!"));
        }
        else {
            for (Record record : records) {
                cardList.getChildren().add(createRecordCard(record));
            }
        }
        cardList.getStyleClass().add("card-list");

        /**
         * 新建一个滚动界面
         */
        ScrollPane scrollPane = new ScrollPane(cardList);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("card-scroll");

        /**
         * 大标题
         */
        Label titleLabel = new Label("Accounts Manager");
        titleLabel.getStyleClass().add("app-title");

        /**
         * 计算余额
         * 如果余额 >0 则使用 Income 的样式，否则使用 Expense 的样式
         */
        BigDecimal balance = manager.calculateBalance();
        Label balanceLabel = new Label("Balance: " + balance.toPlainString());
        balanceLabel.getStyleClass().add(balance.compareTo(BigDecimal.ZERO) >= 0 ?
                "balance-income" : "balance-expense");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox topBar = new HBox(12,titleLabel,headerSpacer,balanceLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(12,16,12,16));
        topBar.getStyleClass().add("top-bar");

        /**
         * 底部状态栏
         */
        Label statusLabel = new Label("Total: " + records.size() + " record" + (records.size() == 1 ? "" : "s"));
        statusLabel.getStyleClass().add("status-bar");
        statusLabel.setPadding(new Insets(8,16,12,16));

        /**
         * 使用 BorderPane 整合所有元素
         */
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(scrollPane);
        root.setBottom(statusLabel);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }
}
