package controller;

import java.time.format.DateTimeFormatter;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Conta;
import model.Transacao;

public class ExtratoController {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private ComboBox<Conta> comboConta;
    @FXML private Label rotuloSaldo;
    @FXML private TableView<Transacao> tabela;
    @FXML private TableColumn<Transacao, String> colunaData;
    @FXML private TableColumn<Transacao, String> colunaTipo;
    @FXML private TableColumn<Transacao, String> colunaValor;

    @FXML
    private void initialize() {
        Formato.preencherContas(comboConta, Sessao.getCliente());

        colunaData.setCellValueFactory(linha -> new SimpleStringProperty(
                linha.getValue().getData().format(FORMATO_DATA)));
        colunaTipo.setCellValueFactory(linha -> new SimpleStringProperty(linha.getValue().getTipo()));
        colunaValor.setCellValueFactory(linha -> new SimpleStringProperty(
                Formato.dinheiro(linha.getValue().getValor())));

        tabela.setPlaceholder(new Label("Nenhuma movimentação nesta conta."));
        mostrarExtrato();
    }

    @FXML
    private void mostrarExtrato() {
        Conta conta = comboConta.getValue();
        rotuloSaldo.setText("Saldo: " + Formato.dinheiro(conta.getSaldo()));
        tabela.getItems().setAll(conta.getTransacoes());
    }
}