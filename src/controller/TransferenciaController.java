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

public class TransferenciaController {

    @FXML private ComboBox<Conta> comboOrigem;
    @FXML private RadioButton radioMinhaConta;
    @FXML private RadioButton radioOutraPessoa;
    @FXML private TextField campoNumeroDestino;
    @FXML private TextField campoValor;
    @FXML private Label rotuloMensagem;

    @FXML
    private void initialize() {
        Formato.preencherContas(comboOrigem, Sessao.getCliente());
    }

    @FXML
    private void atualizarDestino() {
        campoNumeroDestino.setDisable(radioMinhaConta.isSelected());
    }

    @FXML
    private void transferir() {
        Cliente cliente = Sessao.getCliente();
        Conta origem = comboOrigem.getValue();

        double valor;
        try {
            valor = Entrada.converterValor(campoValor.getText());
        } catch (NumberFormatException e) {
            Mensagem.erro(rotuloMensagem, "Valor inválido: digite um número, ex.: 150,90.");
            return;
        }

        int numero = 0;
        if (radioOutraPessoa.isSelected()) {
            try {
                numero = Integer.parseInt(campoNumeroDestino.getText().trim());
            } catch (NumberFormatException e) {
                Mensagem.erro(rotuloMensagem, "Número da conta inválido: digite só números.");
                return;
            }
        }

        try {
            Conta destino;
            if (radioMinhaConta.isSelected()) {
                destino = (origem == cliente.getContaCorrente())
                        ? cliente.getContaPoupanca()
                        : cliente.getContaCorrente();
                if (destino == null) {
                    Mensagem.erro(rotuloMensagem, "Você não tem outra conta. Abra uma poupança em Perfil.");
                    return;
                }
            } else {
                destino = Sessao.getBanco().buscarClientePorNumero(numero).getContaCorrente();
            }

            if (!Mensagem.confirmar("Transferir", "Transferir " + Formato.dinheiro(valor)
                    + " para a " + Formato.nomeDaConta(destino) + "?")) {
                return;
            }

            Sessao.getBanco().transferir(origem, destino, valor);

            Sessao.salvar();
            Mensagem.sucesso(rotuloMensagem, "Transferência feita! " + Formato.ultimoComprovante(origem));
            campoNumeroDestino.clear();
            campoValor.clear();
            Formato.preencherContas(comboOrigem, Sessao.getCliente());
            comboOrigem.setValue(origem);

        } catch (ContaNaoEncontradaException e) {
            Mensagem.erro(rotuloMensagem, "Não existe conta corrente com esse número.");
        } catch (OperacaoNaoPermitidaException e) {
            Mensagem.erro(rotuloMensagem, "A origem e o destino não podem ser a mesma conta.");
        } catch (ContaBloqueadaException e) {
            Mensagem.erro(rotuloMensagem, "A conta de origem está bloqueada.");
        } catch (ValorInvalidoException e) {
            Mensagem.erro(rotuloMensagem, "O valor precisa ser maior que zero.");
        } catch (LimiteDiarioExcedidoException e) {
            Mensagem.erro(rotuloMensagem, "Essa transferência passa do limite diário de "
                    + Formato.dinheiro(origem.getLimiteDiario()) + ".");
        } catch (SaldoInsuficienteException e) {
            Mensagem.erro(rotuloMensagem, "Saldo insuficiente.");
        }
    }

    @FXML
    private void limpar() {
        campoNumeroDestino.clear();
        campoValor.clear();
        radioOutraPessoa.setSelected(true);
        atualizarDestino();
        Mensagem.limpar(rotuloMensagem);
    }
}