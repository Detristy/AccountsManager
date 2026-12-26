package accounts.gui;

import accounts.model.Record;

import accounts.model.RecordType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.RoundingMode;
import java.util.function.Consumer;

public class RecordCard {
    public static HBox create(Record record, boolean isSelectionMode, boolean isSelected,
                              Consumer<Boolean> onToggleSelect, Runnable onEdit, Runnable onDelete)
    {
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
            checkBox.setSelected(isSelected);
            if (checkBox.isSelected()) {
                card.getStyleClass().add("record-card-selected");
            }
            checkBox.setOnAction(event -> {
                if (checkBox.isSelected()){
                    card.getStyleClass().add("record-card-selected");
                }
                else{
                    card.getStyleClass().remove("record-card-selected");
                }
                if (onToggleSelect != null) {
                    onToggleSelect.accept(checkBox.isSelected());
                }
            });
            card.getChildren().addAll(checkBox,left,spacer,priceLabel);
        }
        else{
            Button deleteButton = new Button("×");
            deleteButton.getStyleClass().add("delete-button");
            deleteButton.setOnAction(event ->{
                if (onDelete!=null){
                    onDelete.run();
                }
            });

            Button editButton = new Button("✎");
            editButton.getStyleClass().add("edit-button");
            editButton.setOnAction(event ->{
                if (onEdit!=null){
                    onEdit.run();
                }
            });
            card.getChildren().addAll(left,spacer,priceLabel,editButton,deleteButton);
        }

        return card;
    }
}
