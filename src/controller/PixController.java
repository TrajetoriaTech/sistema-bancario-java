package controller;

import exception.ContaBloqueadaException;
import exception.ContaNaoEncontradaException;
import exception.LimiteDiarioExcedidoException;
import exception.OperacaoNaoPermitidaException;
import exception.SaldoInsuficienteException;
import exception.ValorInvalidoException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import model.Cliente;
import model.Conta;
import util.Entrada;

/**
 * Controller da tela de Pix (Felipe).
 * Mesmo passo a passo do MenuPix do console: a tela só coleta os dados
 * (conta de origem, CPF, tipo de conta do destinatário e valor).
 * Quem faz o Pix é o Banco.pix(), com todas as regras da transferência
 * (saldo, limite diário, bloqueio) e a notificação para quem recebe.
 */
public class PixController {

    @FXML private ComboBox<Conta> comboOrigem;
    @FXML private TextField campoCpf;
    @FXML private RadioButton radioCorrente;
    @FXML private TextField campoValor;
    @FXML private Label rotuloMensagem;

    @FXML
    private void initialize() {
        Formato.preencherContas(comboOrigem, Sessao.getCliente());
    }

    @FXML
    private void enviarPix() {
        // 1) Formato do CPF: só validação de entrada, com if
        String cpf = Entrada.limparCpf(campoCpf.getText());
        if (!Entrada.cpfValido(cpf)) {
            Mensagem.erro(rotuloMensagem, "CPF inválido: digite os " + Entrada.TAMANHO_CPF + " números.");
            return;
        }

        // 1) Formato do valor: se é positivo, quem decide é o Banco
        double valor;
        try {
            valor = Entrada.converterValor(campoValor.getText());
        } catch (NumberFormatException e) {
            Mensagem.erro(rotuloMensagem, "Valor inválido: digite um número, ex.: 150,90.");
            return;
        }

        // O Banco.pix() recebe o tipo de conta como texto: "CORRENTE" ou "POUPANCA"
        String tipoConta = radioCorrente.isSelected() ? "CORRENTE" : "POUPANCA";
        Conta origem = comboOrigem.getValue();

        // Busca quem vai receber antes de confirmar, para mostrar o nome
        // (como os apps de banco fazem)
        Cliente destinatario;
        try {
            destinatario = Sessao.getBanco().buscarClientePorCpf(cpf);
        } catch (ContaNaoEncontradaException e) {
            Mensagem.erro(rotuloMensagem, "Não existe cliente com esse CPF.");
            return;
        }

        // 2) Confirmação
        String nomeTipo = radioCorrente.isSelected() ? "conta corrente" : "poupança";
        if (!Mensagem.confirmar("Enviar Pix", "Enviar " + Formato.dinheiro(valor) + " para "
                + destinatario.getNome() + " (" + nomeTipo + ")?")) {
            return;
        }

        try {
            // 3) Quem faz o Pix de verdade é o Banco
            Sessao.getBanco().pix(origem, cpf, tipoConta, valor);

            // 5) Deu certo: salva, mostra o comprovante e atualiza o saldo do combo
            Sessao.salvar();
            Mensagem.sucesso(rotuloMensagem, "Pix enviado para " + destinatario.getNome() + "! "
                    + Formato.ultimoComprovante(origem));
            campoCpf.clear();
            campoValor.clear();
            Formato.preencherContas(comboOrigem, Sessao.getCliente());
            comboOrigem.setValue(origem);

        // 4) Um catch para cada exceção
        } catch (ContaNaoEncontradaException e) {
            // O cliente existe (foi achado acima): o que falta é a conta do tipo escolhido
            Mensagem.erro(rotuloMensagem, destinatario.getNome() + " não tem " + nomeTipo
                    + ". Escolha outro tipo de conta.");
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, "O valor do Pix precisa ser maior que zero.");
        } catch (ContaBloqueadaException e) {
            Mensagem.erro(rotuloMensagem, "Esta conta está bloqueada. Desbloqueie em \"Bloquear conta\" para fazer Pix.");
        } catch (LimiteDiarioExcedidoException e) {
            Mensagem.erro(rotuloMensagem, "Esse Pix passa do seu limite diário de "
                    + Formato.dinheiro(origem.getLimiteDiario()) + ".");
        } catch (SaldoInsuficienteException e) {
            Mensagem.erro(rotuloMensagem, "Saldo insuficiente para esse Pix.");
        } catch (OperacaoNaoPermitidaException e) {
            Mensagem.erro(rotuloMensagem, "A conta de origem e a de destino são a mesma.");
        }
    }

    @FXML
    private void limpar() {
        campoCpf.clear();
        campoValor.clear();
        radioCorrente.setSelected(true);
        Mensagem.limpar(rotuloMensagem);
    }
}
