package controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import model.Conta;
import exception.ValorInvalidoException;
import util.Entrada;

public class DepositoController {

    @FXML private ComboBox<Conta> comboConta;
    @FXML private TextField campoValor;
    @FXML private Label rotuloMensagem;

    @FXML
    private void initialize() {
        Formato.preencherContas(comboConta, Sessao.getCliente());
    }

    @FXML
    private void depositar() {
        double valor;
        try {
            valor = Entrada.converterValor(campoValor.getText());
            if (!Double.isFinite(valor)) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            Mensagem.erro(rotuloMensagem, "Valor inválido: digite um número, ex.: 150,90.");
            return;
        }

        Conta conta = comboConta.getValue();
        String pergunta = "Depositar " + Formato.dinheiro(valor)
                + " na " + Formato.nomeDaConta(conta) + "?";

        if (!Mensagem.confirmar("Depositar", pergunta)) {
            return;
        }

        try {
            conta.depositar(valor); //credita o valor e registra a transação
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, "O valor precisa ser maior que zero.");
            return;
        }

        Sessao.salvar();
        Mensagem.sucesso(rotuloMensagem, "Depósito feito! " + Formato.ultimoComprovante(conta));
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