package br.com.grupo1.delivery.infrastructure.swing;

import br.com.grupo1.delivery.adapters.atualizarstatus.AtualizarStatusController;
import br.com.grupo1.delivery.adapters.cancelarpedido.CancelarPedidoController;
import br.com.grupo1.delivery.adapters.fazerpedido.FazerPedidoController;
import br.com.grupo1.delivery.adapters.listarrestaurantes.ListarRestaurantesController;
import br.com.grupo1.delivery.application.atualizarstatus.AtualizarStatusEntrada;
import br.com.grupo1.delivery.application.cancelarpedido.CancelarPedidoEntrada;
import br.com.grupo1.delivery.application.fazerpedido.FazerPedidoEntrada;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Tela em Swing. Faz a mesma coisa que o MenuTerminal, só que com janela:
 * lê os campos, monta a Entrada e chama o controller. Regra de negócio não fica aqui.
 * Dupla C (Gustavo e Lukas).
 */
public class JanelaDelivery {

    private final FazerPedidoController fazerPedido;
    private final AtualizarStatusController atualizarStatus;
    private final CancelarPedidoController cancelarPedido;
    private final ListarRestaurantesController listarRestaurantes;

    private final JTextArea cardapio = areaDeTexto();
    private final JTextArea historico = areaDeTexto();

    // itens que o usuário foi adicionando antes de enviar o pedido
    private final List<FazerPedidoEntrada.Item> itens = new ArrayList<>();
    private final DefaultListModel<String> itensNaTela = new DefaultListModel<>();

    public JanelaDelivery(FazerPedidoController fazerPedido,
                          AtualizarStatusController atualizarStatus,
                          CancelarPedidoController cancelarPedido,
                          ListarRestaurantesController listarRestaurantes) {
        this.fazerPedido = fazerPedido;
        this.atualizarStatus = atualizarStatus;
        this.cancelarPedido = cancelarPedido;
        this.listarRestaurantes = listarRestaurantes;
    }

    // o Swing pede pra criar a tela na thread dele
    public void iniciar() {
        SwingUtilities.invokeLater(this::montarJanela);
    }

    private void montarJanela() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se der erro fica com o visual padrão do Swing
        }
        historico.setLineWrap(true); // quebra a linha nas mensagens grandes
        historico.setWrapStyleWord(true);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Fazer pedido", abaFazerPedido());
        abas.addTab("Atualizar status", abaPorIdDoPedido("Avançar status", this::atualizarStatus));
        abas.addTab("Cancelar pedido", abaPorIdDoPedido("Cancelar pedido", this::cancelarPedido));

        JPanel esquerda = new JPanel(new BorderLayout(0, 6));
        esquerda.add(abas, BorderLayout.NORTH);
        esquerda.add(comTitulo(new JScrollPane(historico), "Histórico"), BorderLayout.CENTER);

        JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                esquerda, comTitulo(new JScrollPane(cardapio), "Restaurantes e cardápios"));
        divisao.setResizeWeight(0.5);

        JFrame janela = new JFrame("Delivery - Grupo 1");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setContentPane(divisao);
        janela.setSize(new Dimension(980, 600));
        janela.setLocationRelativeTo(null);

        atualizarCardapio();
        janela.setVisible(true);
    }

    // ---------- Fazer pedido (Dupla A) ----------
    private JPanel abaFazerPedido() {
        JTextField restaurante = new JTextField(4);
        JTextField prato = new JTextField(4);
        JTextField quantidade = new JTextField("1", 4);

        JButton adicionar = new JButton("Adicionar item");
        adicionar.addActionListener(e -> {
            try {
                int numero = Integer.parseInt(prato.getText().trim());
                int qtd = Integer.parseInt(quantidade.getText().trim());
                itens.add(new FazerPedidoEntrada.Item(numero, qtd));
                itensNaTela.addElement(qtd + " x prato nº " + numero);
                prato.setText("");
                quantidade.setText("1");
                prato.requestFocusInWindow();
            } catch (NumberFormatException ex) {
                registrar("Digite só números no prato e na quantidade.");
            }
        });

        JButton enviar = new JButton("Enviar pedido");
        enviar.addActionListener(e -> {
            String resposta = fazerPedido.executar(
                    new FazerPedidoEntrada(restaurante.getText().trim(), List.copyOf(itens)));
            registrar(resposta);
            limparItens();
        });

        JButton limpar = new JButton("Limpar itens");
        limpar.addActionListener(e -> limparItens());

        JPanel linha1 = linha(new JLabel("Nº do restaurante:"), restaurante);
        JPanel linha2 = linha(new JLabel("Nº do prato:"), prato, new JLabel("Quantidade:"), quantidade, adicionar);
        JList<String> lista = new JList<>(itensNaTela);
        lista.setVisibleRowCount(4);
        JPanel linha3 = linha(enviar, limpar);

        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        painel.add(linha1);
        painel.add(linha2);
        painel.add(comTitulo(new JScrollPane(lista), "Itens do pedido"));
        painel.add(linha3);
        return painel;
    }

    private void limparItens() {
        itens.clear();
        itensNaTela.clear();
    }

    // ---------- Atualizar status (Dupla B) ----------
    private String atualizarStatus(String pedidoId) {
        return atualizarStatus.executar(new AtualizarStatusEntrada(pedidoId));
    }

    // ---------- Cancelar pedido (Dupla C) ----------
    private String cancelarPedido(String pedidoId) {
        return cancelarPedido.executar(new CancelarPedidoEntrada(pedidoId));
    }

    // Atualizar e Cancelar têm a mesma cara: campo do id + botão
    private JPanel abaPorIdDoPedido(String textoDoBotao, Function<String, String> acao) {
        JTextField pedidoId = new JTextField(6);
        JButton botao = new JButton(textoDoBotao);
        botao.addActionListener(e -> registrar(acao.apply(pedidoId.getText().trim())));
        pedidoId.addActionListener(e -> botao.doClick()); // apertar Enter também envia

        JPanel painel = linha(new JLabel("Id do pedido:"), pedidoId, botao);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return painel;
    }

    // ---------- Funções de apoio da tela ----------
    private void atualizarCardapio() {
        cardapio.setText(listarRestaurantes.executar());
        cardapio.setCaretPosition(0);
    }

    private void registrar(String mensagem) {
        historico.append("• " + mensagem + "\n");
    }

    private static JPanel linha(Component... componentes) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Component c : componentes) {
            painel.add(c);
        }
        return painel;
    }

    private static JPanel comTitulo(Component conteudo, String titulo) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createTitledBorder(titulo));
        painel.add(conteudo, BorderLayout.CENTER);
        return painel;
    }

    private static JTextArea areaDeTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }
}
