package cl.duoc.turbowash;

import cl.duoc.turbowash.controller.MainViewController;
import cl.duoc.turbowash.dao.ClienteDAO;
import cl.duoc.turbowash.dao.OrdenLavadoDAOImpl;
import cl.duoc.turbowash.repository.OrdenLavadoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    private static final String VISTA_PRINCIPAL = "/cl/duoc/turbowash/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }

        OrdenLavadoRepository repository = new OrdenLavadoRepository(new OrdenLavadoDAOImpl(), new ClienteDAO());

        FXMLLoader loader = new FXMLLoader(vista);
        loader.setControllerFactory(clase -> new MainViewController(repository));
        Parent root = loader.load();

        stage.setTitle("TurboWash");
        stage.setScene(new Scene(root));
        stage.show();
    }
}
