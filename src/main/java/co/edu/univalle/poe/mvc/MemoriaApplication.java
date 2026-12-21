package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MemoriaApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(MemoriaApplication.class.getResource("view/memoria.fxml"));
        Scene scene = new Scene(loader.load(), 640, 520);
        stage.setTitle("Bloques de memoria");
        stage.setScene(scene);
        stage.show();
    }
}
