package controller;

import exception.ContaBloqueadaException;
import exception.SaldoInsuficienteException;
import exception.ValorInvalidoException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import model.ContaCorrente;
import model.ContaPoupanca;
import util.Entrada;

/**
 * Controller da tela de investimentos (Felipe).
 * Faz o que o MenuInvestimentos do console faz: investir, resgatar e
 * render juros da poupança. As regras (saldo, bloqueio, taxas) ficam
 * em ContaCorrente e ContaPoupanca; a tela só chama e mostra o resultado.
 */
public class InvestimentosController {

    @FXML private Label valorSaldo;
    @FXML private Label valorInvestido;
    @FXML private Label valorRendimento;
    @FXML private TextField campoValor;
    @FXML private Label rotuloMensagem;
    @FXML private Label rotuloPoupanca;
    @FXML private Label rotuloMensagemPoupanca;
    @FXML private Button botaoRenderJuros;

    @FXML
    private void initialize() {
        atualizarResumo();
    }

    @FXML
    private void investir() {
        // 1) Formato do valor
        Double valor = lerValor();
        if (valor == null) {
            return;
        }

        // 2) Confirmação
        if (!Mensagem.confirmar("Investir", "Investir " + Formato.dinheiro(valor)
                + " do saldo da conta corrente?")) {
            return;
        }

        // 3) A regra fica na ContaCorrente
        ContaCorrente conta = Sessao.getCliente().getContaCorrente();
        try {
            conta.investir(valor);
            // 5) Deu certo
            Sessao.salvar();
            Mensagem.sucesso(rotuloMensagem, "Valor investido! " + Formato.ultimoComprovante(conta));
            campoValor.clear();
            atualizarResumo();
        // 4) Um catch para cada exceção
        } catch (ContaBloqueadaException e) {
            Mensagem.erro(rotuloMensagem, "Sua conta corrente está bloqueada. Desbloqueie em \"Bloquear conta\".");
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, "O valor precisa ser maior que zero.");
        } catch (SaldoInsuficienteException e) {
            Mensagem.erro(rotuloMensagem, "Saldo em conta insuficiente. O cheque especial não pode ser investido.");
        }
    }

    @FXML
    private void resgatar() {
        Double valor = lerValor();
        if (valor == null) {
            return;
        }

        if (!Mensagem.confirmar("Resgatar", "Resgatar " + Formato.dinheiro(valor)
                + " para o saldo da conta corrente?")) {
            return;
        }

        ContaCorrente conta = Sessao.getCliente().getContaCorrente();
        try {
            conta.resgatar(valor);
            Sessao.salvar();
            Mensagem.sucesso(rotuloMensagem, "Resgate feito! " + Formato.ultimoComprovante(conta));
            campoValor.clear();
            atualizarResumo();
        } catch (ContaBloqueadaException e) {
            Mensagem.erro(rotuloMensagem, "Sua conta corrente está bloqueada. Desbloqueie em \"Bloquear conta\".");
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, "O valor precisa ser maior que zero.");
        } catch (SaldoInsuficienteException e) {
            // Mesma exceção do investir, mas aqui quer dizer outra coisa
            Mensagem.erro(rotuloMensagem, "Você não tem esse valor investido para resgatar.");
        }
    }

    @FXML
    private void renderJuros() {
        ContaPoupanca poupanca = Sessao.getCliente().getContaPoupanca();

        // A taxa de 0,5% e a regra de não render com saldo zerado ficam na ContaPoupanca.
        // A tela só compara o saldo antes e depois para mostrar quanto rendeu.
        double saldoAntes = poupanca.getSaldo();
        poupanca.renderJuros();
        double rendeu = poupanca.getSaldo() - saldoAntes;

        if (rendeu == 0) {
            Mensagem.erro(rotuloMensagemPoupanca, "Sua poupança está sem saldo: não há o que render.");
            return;
        }
        Sessao.salvar();
        Mensagem.sucesso(rotuloMensagemPoupanca, "Rendimento de " + Formato.dinheiro(rendeu)
                + " creditado na poupança!");
        atualizarResumo();
    }

    // Lê o campo de valor. Devolve null quando o formato está errado
    // (a mensagem de erro já fica na tela). Double com D maiúsculo aceita null.
    private Double lerValor() {
        try {
            return Entrada.converterValor(campoValor.getText());
        } catch (NumberFormatException e) {
            Mensagem.erro(rotuloMensagem, "Valor inválido: digite um número, ex.: 150,90.");
            return null;
        }
    }

    // Preenche os cartões e o bloco da poupança com os valores atuais
    private void atualizarResumo() {
        ContaCorrente conta = Sessao.getCliente().getContaCorrente();
        valorSaldo.setText(Formato.dinheiro(conta.getSaldo()));
        valorInvestido.setText(Formato.dinheiro(conta.getSaldoInvestido()));
        valorRendimento.setText(Formato.dinheiro(conta.simularRendimentoInvestimento()));

        ContaPoupanca poupanca = Sessao.getCliente().getContaPoupanca();
        if (poupanca == null) {
            rotuloPoupanca.setText("Você não tem conta poupança. Abra uma em Perfil.");
            botaoRenderJuros.setDisable(true);
        } else {
            rotuloPoupanca.setText("Saldo da poupança: " + Formato.dinheiro(poupanca.getSaldo())
                    + " · rende 0,5% ao mês");
            botaoRenderJuros.setDisable(false);
        }
    }
}
