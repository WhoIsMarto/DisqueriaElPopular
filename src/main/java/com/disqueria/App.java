package com.disqueria;

import com.disqueria.controller.MainController;
import com.disqueria.dao.MySqlClienteDao;
import com.disqueria.dao.MySqlLanzamientoDao;
import com.disqueria.repository.ClienteRepository;
import com.disqueria.repository.LanzamientoRepository;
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

        ClienteRepository clienteRepository = new ClienteRepository(new MySqlClienteDao());
        LanzamientoRepository lanzamientoRepository = new LanzamientoRepository(new MySqlLanzamientoDao());

        MainController controller = loader.getController();
        controller.setRepositorios(lanzamientoRepository, clienteRepository);

        stage.setTitle("Disquería El Popular - Arriendo de lanzamientos musicales");
        stage.setMinWidth(980);
        stage.setMinHeight(520);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
