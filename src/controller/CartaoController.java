package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class CartaoController {

    @FXML private Button botaoSolicitar;
    @FXML private Label rotuloMensagem;

    @FXML
    private void solicitar() {
        boolean confirmou = Mensagem.confirmar(
                "Cartão de crédito",
                "Enviar a solicitação do cartão de crédito?"
        );

        if (!confirmou) {
            return;
        }

        Mensagem.sucesso(rotuloMensagem,
                "Sua solicitação de cartão de crédito foi enviada e será analisada.");
        botaoSolicitar.setDisable(true);
    }
}