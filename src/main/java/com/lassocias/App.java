package com.lassocias;

import com.lassocias.controller.MainController;
import com.lassocias.dao.MySqlLicorDao;
import com.lassocias.dao.MySqlProveedorDao;
import com.lassocias.repository.LicorRepository;
import com.lassocias.repository.ProveedorRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1180, 660);
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());

        ProveedorRepository proveedorRepository = new ProveedorRepository(new MySqlProveedorDao());
        LicorRepository licorRepository = new LicorRepository(new MySqlLicorDao());

        MainController controller = loader.getController();
        controller.setRepositorios(licorRepository, proveedorRepository);

        stage.setTitle("LasSocias - Botillería");
        stage.setMinWidth(940);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
