package main.java.view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

public class GUIController {
    public TextField nicknameField;
    public ImageView image;
    @FXML
    private Label label;

    @FXML
    protected void onHelloButtonClick() {label.setText("Hello");}
}
