package controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import model.Conta;
import exception.ContaBloqueadaException;
import exception.LimiteDiarioExcedidoException;
import exception.SaldoInsuficienteException;
import exception.ValorInvalidoException;
import util.Entrada;

public class SaqueController {

    @FXML private ComboBox<Conta> comboConta;
    @FXML private TextField campoValor;
    @FXML private Label rotuloMensagem;

    // carrega as contas do cliente
    @FXML
    private void initialize() {
        Formato.preencherContas(comboConta, Sessao.getCliente());
    }

    @FXML
    private void sacar() {
        double valor;
        try {
            valor = Entrada.converterValor(campoValor.getText());
            if (!Double.isFinite(valor)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Mensagem.erro(rotuloMensagem, "Valor inválido: digite um número, ex.: 10,50.");
            return;
        }

        Conta conta = comboConta.getValue();
        String pergunta = "Sacar " + Formato.dinheiro(valor)
                + " da " + Formato.nomeDaConta(conta) + "?";

        if (!Mensagem.confirmar("Sacar", pergunta)) {
            return;
        }

        try {
            conta.sacar(valor);
        } catch (ContaBloqueadaException e) {
            Mensagem.erro(rotuloMensagem, "Esta conta está bloqueada. Desbloqueie em \"Bloquear conta\".");
            return;
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, "O valor precisa ser maior que zero.");
            return;
        } catch (LimiteDiarioExcedidoException e) {
            Mensagem.erro(rotuloMensagem, "Esse saque passa do limite diário de "
                    + Formato.dinheiro(conta.getLimiteDiario()) + ".");
            return;
        } catch (SaldoInsuficienteException e) {
            Mensagem.erro(rotuloMensagem, "Saldo insuficiente.");
            return;
        }

        Sessao.salvar();
        Mensagem.sucesso(rotuloMensagem, "Saque feito! " + Formato.ultimoComprovante(conta));
        campoValor.clear();
        Formato.preencherContas(comboConta, Sessao.getCliente());
        comboConta.setValue(conta);
    }

    @FXML
    private void limpar() {
        campoValor.clear();
        Mensagem.limpar(rotuloMensagem);
    }
}