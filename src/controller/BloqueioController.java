package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import model.Conta;

public class BloqueioController {

    @FXML private ComboBox<Conta> comboConta;
    @FXML private Label rotuloSituacao;
    @FXML private Button botaoAlternar;
    @FXML private Label rotuloMensagem;

    @FXML
    private void initialize() {
        Formato.preencherContas(comboConta, Sessao.getCliente());
        atualizarSituacao();
    }

    // Lê o estado da conta e mostra a ação disponível
    @FXML
    private void atualizarSituacao() {
        Mensagem.limpar(rotuloMensagem);
        Conta conta = comboConta.getValue();

        if (conta == null) {
            rotuloSituacao.setText("Selecione uma conta.");
            botaoAlternar.setText("Bloquear");
            botaoAlternar.setDisable(true);
            return;
        }

        botaoAlternar.setDisable(false);
        if (conta.isBloqueada()) {
            rotuloSituacao.setText("Situação: bloqueada");
            botaoAlternar.setText("Desbloquear");
        } else {
            rotuloSituacao.setText("Situação: ativa");
            botaoAlternar.setText("Bloquear");
        }
    }

    // Roda quando o usuário clica no botão
    @FXML
    private void alternar() {
        Conta conta = comboConta.getValue();
        String acao = conta.isBloqueada() ? "Desbloquear" : "Bloquear";
        String pergunta = acao + " a " + Formato.nomeDaConta(conta) + "?";

        if (!Mensagem.confirmar(acao, pergunta)) {
            return;
        }

        if (conta.isBloqueada()) {
            conta.desbloquear();
        } else {
            conta.bloquear();
        }

        Sessao.salvar();
        atualizarSituacao();

        String resultado = conta.isBloqueada() ? "Conta bloqueada." : "Conta desbloqueada.";
        Mensagem.sucesso(rotuloMensagem, resultado);
    }
}