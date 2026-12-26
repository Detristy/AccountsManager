package accounts.gui;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;


import java.util.Optional;

public class DialogHelper {
    private DialogHelper() {}

    /**
     * 删除确认并返回删除结果
     */
    public static boolean confirmDelete(Window owner, String title, String message, String confirmText){
        Alert deleteAlert = new Alert(Alert.AlertType.CONFIRMATION);
        deleteAlert.initOwner(owner);
        deleteAlert.setTitle(title);
        deleteAlert.setHeaderText(null);
        deleteAlert.setContentText(message);

        DialogPane pane = deleteAlert.getDialogPane();
        pane.getStylesheets().add(DialogHelper.class.getResource("/style.css").toExternalForm());
        pane.getStyleClass().add("delete-alert");

        Button okButton = (Button) pane.lookupButton(ButtonType.OK);
        okButton.setText(confirmText);
        okButton.getStyleClass().add("danger-button");

        Button cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancelButton.getStyleClass().add("cancel-button");

        Optional<ButtonType> result = deleteAlert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
