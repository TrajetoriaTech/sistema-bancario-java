package controller;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class NotificacoesController {

    @FXML private Label rotuloResumo;
    @FXML private ListView<String> listaNotificacoes;

    @FXML
    private void initialize() {
        List<String> notificacoes = Sessao.getCliente().getNotificacoes();

        listaNotificacoes.getItems().setAll(notificacoes);
        listaNotificacoes.setPlaceholder(new Label("Você não tem notificações."));

        rotuloResumo.setText(notificacoes.isEmpty()
                ? "Nenhuma notificação."
                : "Você tem " + notificacoes.size() + " notificação(ões).");
    }
}