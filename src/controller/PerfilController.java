package controller;

import exception.LoginInvalidoException;
import exception.OperacaoNaoPermitidaException;
import exception.ValorInvalidoException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Cliente;

/**
 * Controller da tela de perfil (perfil.fxml).
 * Reúne as operações do menuPerfil() e encerrarConta() do console:
 * exibir dados, alterar nome, alterar senha, abrir poupança e encerrar conta.
 */
public class PerfilController {

    @FXML private Label rotuloNome;
    @FXML private Label rotuloCpf;
    @FXML private Label rotuloContas;

    @FXML private TextField campoNovoNome;
    @FXML private Label rotuloMensagemNome;

    @FXML private PasswordField campoSenhaAtual;
    @FXML private PasswordField campoNovaSenha;
    @FXML private Label rotuloMensagemSenha;

    @FXML private Label rotuloPoupanca;
    @FXML private Label rotuloMensagemPoupanca;
    @FXML private Button botaoAbrirPoupanca;

    @FXML private Label rotuloMensagemEncerrar;

    @FXML
    private void initialize() {
        atualizarDados();
    }

    @FXML
    private void alterarNome() {
        try {
            Sessao.getCliente().alterarNome(campoNovoNome.getText());
            Sessao.salvar();
            Navegador.atualizarCabecalho();
            atualizarDados();
            Mensagem.sucesso(rotuloMensagemNome, "Nome alterado com sucesso!");
            campoNovoNome.clear();
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagemNome, "Digite um nome válido.");
        }
    }

    @FXML
    private void alterarSenha() {
        try {
            Sessao.getCliente().alterarSenha(campoSenhaAtual.getText(), campoNovaSenha.getText());
            Sessao.salvar();
            Mensagem.sucesso(rotuloMensagemSenha, "Senha alterada com sucesso!");
            campoSenhaAtual.clear();
            campoNovaSenha.clear();
        } catch (LoginInvalidoException e) {
            Mensagem.erro(rotuloMensagemSenha, e.getMessage());
        }
    }

    @FXML
    private void abrirPoupanca() {
        if (!Mensagem.confirmar("Abrir poupança", "Abrir uma conta poupança?")) {
            return;
        }
        try {
            Sessao.getBanco().abrirPoupanca(Sessao.getCliente());
            Sessao.salvar();
            Mensagem.sucesso(rotuloMensagemPoupanca,
                    "Poupança aberta! Número: " + Sessao.getCliente().getContaPoupanca().getNumero());
            atualizarDados();
        } catch (OperacaoNaoPermitidaException e) {
            Mensagem.erro(rotuloMensagemPoupanca, e.getMessage());
        }
    }

    @FXML
    private void encerrarConta() {
        if (!Mensagem.confirmar("Encerrar conta", "Tem certeza? Essa ação não pode ser desfeita.")) {
            return;
        }
        try {
            Sessao.getBanco().encerrarConta(Sessao.getCliente());
            Sessao.salvar();
            Sessao.sair();
            Navegador.trocarJanela(Tela.LOGIN);
        } catch (OperacaoNaoPermitidaException e) {
            Mensagem.erro(rotuloMensagemEncerrar, e.getMessage());
        }
    }

    private void atualizarDados() {
        Cliente cliente = Sessao.getCliente();
        rotuloNome.setText("Nome: " + cliente.getNome());
        rotuloCpf.setText("CPF: " + cliente.getCpf());

        String contas = "Conta corrente " + cliente.getContaCorrente().getNumero();
        if (cliente.getContaPoupanca() != null) {
            contas += " · Poupança " + cliente.getContaPoupanca().getNumero();
            botaoAbrirPoupanca.setDisable(true);
            rotuloPoupanca.setText("Você já tem a poupança " + cliente.getContaPoupanca().getNumero() + ".");
        } else {
            contas += " · Sem poupança";
            botaoAbrirPoupanca.setDisable(false);
            rotuloPoupanca.setText("Você ainda não possui conta poupança.");
        }
        rotuloContas.setText(contas);
    }
}
