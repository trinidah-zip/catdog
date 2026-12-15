package cl.duoc.catdog;

import cl.duoc.catdog.controller.PrincipalController;
import cl.duoc.catdog.dao.MascotaDaoMysql;
import cl.duoc.catdog.dao.PropietarioDaoMysql;
import cl.duoc.catdog.repository.ClinicaRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl.duoc.catdog.view/principal.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 660);
        PrincipalController controlador = loader.getController();
        controlador.iniciar(new ClinicaRepository(new MascotaDaoMysql(), new PropietarioDaoMysql()));
        stage.setTitle("Clínica Veterinaria Catdog");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}