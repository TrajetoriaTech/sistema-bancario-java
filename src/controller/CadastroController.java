package controller;

import exception.OperacaoNaoPermitidaException;
import exception.ValorInvalidoException;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Cliente;
import util.Entrada;

/**
 * Controller da tela de cadastro (cadastro.fxml).
 * Faz o mesmo que o cadastrar() do Main do console: valida o formato da entrada,
 * chama Banco.cadastrarCliente() e trata as exceções mostrando o resultado na tela.
 */
public class CadastroController {

    @FXML private TextField campoNome;
    @FXML private TextField campoCpf;
    @FXML private PasswordField campoSenha;
    @FXML private PasswordField campoConfirmarSenha;
    @FXML private CheckBox checkPoupanca;
    @FXML private Label rotuloMensagem;

    @FXML
    private void criarConta() {
        String nome = campoNome.getText();
        String cpf = Entrada.limparCpf(campoCpf.getText());
        String senha = campoSenha.getText();
        String confirmarSenha = campoConfirmarSenha.getText();

        // 1) Validação de formato (com if, sem exceção)
        if (!Entrada.cpfValido(cpf)) {
            Mensagem.erro(rotuloMensagem, "CPF inválido: digite os 11 números.");
            return;
        }
        if (!senha.equals(confirmarSenha)) {
            Mensagem.erro(rotuloMensagem, "As senhas não conferem.");
            return;
        }

        // 2) Chamar o service: as regras de negócio ficam no Banco
        try {
            Cliente novo = Sessao.getBanco().cadastrarCliente(nome, cpf, senha, checkPoupanca.isSelected());
            Sessao.salvar();

            String msg = "Conta criada! Número da sua conta corrente: " + novo.getContaCorrente().getNumero();
            if (novo.getContaPoupanca() != null) {
                msg += " · Poupança: " + novo.getContaPoupanca().getNumero();
            }
            Mensagem.sucesso(rotuloMensagem, msg);

            // Limpar os campos após o cadastro
            campoNome.clear();
            campoCpf.clear();
            campoSenha.clear();
            campoConfirmarSenha.clear();
            checkPoupanca.setSelected(false);
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, e.getMessage());
        } catch (OperacaoNaoPermitidaException e) {
            Mensagem.erro(rotuloMensagem, "Já existe um cliente cadastrado com este CPF.");
        }
    }

    @FXML
    private void voltarAoLogin() {
        Navegador.trocarJanela(Tela.LOGIN);
    }
}
