package controller;

import exception.ContaBloqueadaException;
import exception.OperacaoNaoPermitidaException;
import exception.ValorInvalidoException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import model.ContaCorrente;
import model.Emprestimo;
import util.Entrada;

/**
 * Controller da tela de empréstimo (Felipe).
 * Faz o que o MenuEmprestimo do console faz: solicitar e ver as parcelas.
 * Toda a regra (prazos aceitos, juros, um por vez, aprovação) fica em
 * ContaCorrente.solicitarEmprestimo() e na classe Emprestimo.
 */
public class EmprestimoController {

    @FXML private Label valorEmprestimo;
    @FXML private Label detalheEmprestimo;
    @FXML private TextField campoValor;
    @FXML private ComboBox<Integer> comboPrazo;
    @FXML private Label rotuloMensagem;
    @FXML private Button botaoSolicitar;

    @FXML
    private void initialize() {
        // A caixa só oferece os prazos que existem: o usuário não consegue digitar um prazo errado
        comboPrazo.getItems().setAll(6, 12, 24);
        comboPrazo.getSelectionModel().select(Integer.valueOf(12));
        atualizarEmprestimo();
    }

    @FXML
    private void solicitar() {
        // 1) Formato do valor
        double valor;
        try {
            valor = Entrada.converterValor(campoValor.getText());
        } catch (NumberFormatException e) {
            Mensagem.erro(rotuloMensagem, "Valor inválido: digite um número, ex.: 1000,00.");
            return;
        }
        int prazo = comboPrazo.getValue();

        ContaCorrente conta = Sessao.getCliente().getContaCorrente();
        try {
            // 2) Confirmação com a parcela. Quem calcula é a classe Emprestimo
            //    (com os 10% de juros), não a tela: criamos um objeto só para simular.
            Emprestimo simulacao = new Emprestimo(valor, prazo);
            if (!Mensagem.confirmar("Solicitar empréstimo", "Solicitar " + Formato.dinheiro(valor)
                    + " em " + prazo + "x de " + Formato.dinheiro(simulacao.getValorParcela()) + "?")) {
                return;
            }

            // 3) A conta corrente decide se aprova e deposita o valor
            conta.solicitarEmprestimo(valor, prazo);

            // 5) Deu certo
            Sessao.salvar();
            Mensagem.sucesso(rotuloMensagem, "Empréstimo aprovado! "
                    + Formato.dinheiro(valor) + " já está na sua conta corrente.");
            campoValor.clear();
            atualizarEmprestimo();

        // 4) Um catch para cada exceção
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, "O valor precisa ser maior que zero.");
        } catch (ContaBloqueadaException e) {
            Mensagem.erro(rotuloMensagem, "Sua conta corrente está bloqueada. Desbloqueie em \"Bloquear conta\".");
        } catch (OperacaoNaoPermitidaException e) {
            // Duas causas: já existe empréstimo ativo, ou o valor não foi aprovado
            if (conta.getEmprestimo() != null) {
                Mensagem.erro(rotuloMensagem, "Você já tem um empréstimo ativo. Só é permitido um por vez.");
            } else {
                Mensagem.erro(rotuloMensagem, e.getMessage() + ". Tente um valor menor.");
            }
        }
    }

    // Mostra o empréstimo ativo. Com um ativo, o botão fica desabilitado
    // (mesmo assim a ContaCorrente também recusa, caso chegue lá).
    private void atualizarEmprestimo() {
        Emprestimo emprestimo = Sessao.getCliente().getContaCorrente().getEmprestimo();
        if (emprestimo == null) {
            valorEmprestimo.setText("—");
            detalheEmprestimo.setText("Nenhum empréstimo ativo.");
            botaoSolicitar.setDisable(false);
        } else {
            valorEmprestimo.setText(Formato.dinheiro(emprestimo.getValor()));
            detalheEmprestimo.setText(emprestimo.getPrazoMeses() + "x de "
                    + Formato.dinheiro(emprestimo.getValorParcela())
                    + " · total a pagar " + Formato.dinheiro(emprestimo.getValorParcela() * emprestimo.getPrazoMeses())
                    + ". Só é permitido um empréstimo por vez.");
            botaoSolicitar.setDisable(true);
        }
    }
}
