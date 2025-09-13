package view;

import controller.JogoController;
import model.Jogo;
import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Interface principal do sistema
 * @author Ryan
 * @version 1.0
 */
public class BibliotecaJogosGUI extends JFrame {
    private JogoController controller;
    private JTable tabelaJogos;
    private JogoTableModel tableModel;
    private TableRowSorter<JogoTableModel> sorter;
    private JComboBox<String> cmbFiltroGenero, cmbFiltroPlataforma, cmbFiltroStatus;
    private JButton btnNovo, btnEditar, btnRemover, btnRelatorio, btnLimparFiltros;

    public BibliotecaJogosGUI() {
        try {
            controller = new JogoController();
            initComponents();
            setupLayout();
            setupEventos();
            atualizarTabela();

            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setTitle("Sistema de Gerenciamento de Biblioteca de Jogos - FIAP");
            setSize(1000, 600);
            setLocationRelativeTo(null);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao inicializar sistema: " + e.getMessage(),
                    "Erro Fatal", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void initComponents() {
        // Tabela
        tableModel = new JogoTableModel();
        tabelaJogos = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        tabelaJogos.setRowSorter(sorter);
        tabelaJogos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Filtros
        cmbFiltroGenero = new JComboBox<>(new String[]{
                "Todos", "Ação", "RPG", "Estratégia", "Aventura", "Esporte",
                "Corrida", "Simulação", "Puzzle", "Terror", "Plataforma"
        });

        cmbFiltroPlataforma = new JComboBox<>(new String[]{
                "Todas", "PC", "PlayStation 5", "PlayStation 4", "Xbox Series",
                "Xbox One", "Nintendo Switch", "Mobile", "Steam Deck"
        });

        cmbFiltroStatus = new JComboBox<>(new String[]{
                "Todos", "Wishlist", "Jogando", "Concluído", "Pausado", "Abandonado"
        });

        // Botões
        btnNovo = new JButton("Novo Jogo");
        btnEditar = new JButton("Editar");
        btnRemover = new JButton("Remover");
        btnRelatorio = new JButton("Relatório");
        btnLimparFiltros = new JButton("Limpar Filtros");

        btnEditar.setEnabled(false);
        btnRemover.setEnabled(false);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        // Menu
        JMenuBar menuBar = new JMenuBar();

        JMenu menuJogo = new JMenu("Jogo");
        JMenuItem itemNovo = new JMenuItem("Novo");
        JMenuItem itemSair = new JMenuItem("Sair");
        menuJogo.add(itemNovo);
        menuJogo.addSeparator();
        menuJogo.add(itemSair);

        JMenu menuRelatorios = new JMenu("Relatórios");
        JMenuItem itemRelatorio = new JMenuItem("Jogos Concluídos");
        menuRelatorios.add(itemRelatorio);

        menuBar.add(menuJogo);
        menuBar.add(menuRelatorios);
        setJMenuBar(menuBar);

        // Painel de filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));
        panelFiltros.add(new JLabel("Gênero:"));
        panelFiltros.add(cmbFiltroGenero);
        panelFiltros.add(new JLabel("Plataforma:"));
        panelFiltros.add(cmbFiltroPlataforma);
        panelFiltros.add(new JLabel("Status:"));
        panelFiltros.add(cmbFiltroStatus);
        panelFiltros.add(btnLimparFiltros);

        add(panelFiltros, BorderLayout.NORTH);

        // Tabela com scroll
        JScrollPane scrollPane = new JScrollPane(tabelaJogos);
        add(scrollPane, BorderLayout.CENTER);

        // Painel de botões
        JPanel panelBotoes = new JPanel(new FlowLayout());
        panelBotoes.add(btnNovo);
        panelBotoes.add(btnEditar);
        panelBotoes.add(btnRemover);
        panelBotoes.add(btnRelatorio);
        add(panelBotoes, BorderLayout.SOUTH);

        // Eventos do menu
        itemNovo.addActionListener(e -> novoJogo());
        itemSair.addActionListener(e -> System.exit(0));
        itemRelatorio.addActionListener(e -> mostrarRelatorio());
    }

    private void setupEventos() {
        // Botões
        btnNovo.addActionListener(e -> novoJogo());
        btnEditar.addActionListener(e -> editarJogo());
        btnRemover.addActionListener(e -> removerJogo());
        btnRelatorio.addActionListener(e -> mostrarRelatorio());
        btnLimparFiltros.addActionListener(e -> limparFiltros());

        // Filtros
        ActionListener filtroListener = e -> aplicarFiltros();
        cmbFiltroGenero.addActionListener(filtroListener);
        cmbFiltroPlataforma.addActionListener(filtroListener);
        cmbFiltroStatus.addActionListener(filtroListener);

        // Seleção da tabela
        tabelaJogos.getSelectionModel().addListSelectionListener(e -> {
            boolean selecionado = tabelaJogos.getSelectedRow() != -1;
            btnEditar.setEnabled(selecionado);
            btnRemover.setEnabled(selecionado);
        });

        // Duplo clique para editar
        tabelaJogos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabelaJogos.getSelectedRow() != -1) {
                    editarJogo();
                }
            }
        });
    }

    /**
     * Abre formulário para novo jogo
     */
    private void novoJogo() {
        FormularioJogo form = new FormularioJogo(this, controller, null);
        form.setVisible(true);

        if (form.isSucesso()) {
            atualizarTabela();
        }
    }

    /**
     * Edita jogo selecionado
     */
    private void editarJogo() {
        int linha = tabelaJogos.getSelectedRow();
        if (linha == -1) return;

        int linhaModel = tabelaJogos.convertRowIndexToModel(linha);
        Jogo jogo = tableModel.getJogo(linhaModel);

        FormularioJogo form = new FormularioJogo(this, controller, jogo);
        form.setVisible(true);

        if (form.isSucesso()) {
            atualizarTabela();
        }
    }

    /**
     * Remove jogo selecionado
     */
    private void removerJogo() {
        int linha = tabelaJogos.getSelectedRow();
        if (linha == -1) return;

        int linhaModel = tabelaJogos.convertRowIndexToModel(linha);
        Jogo jogo = tableModel.getJogo(linhaModel);

        int opcao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente remover o jogo '" + jogo.getTitulo() + "'?",
                "Confirmar Remoção",
                JOptionPane.YES_NO_OPTION);

        if (opcao == JOptionPane.YES_OPTION) {
            try {
                controller.removerJogo(jogo.getId());
                JOptionPane.showMessageDialog(this, "Jogo removido com sucesso!");
                atualizarTabela();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erro ao remover jogo: " + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Aplica filtros na tabela
     */
    private void aplicarFiltros() {
        try {
            String genero = cmbFiltroGenero.getSelectedItem().toString();
            String plataforma = cmbFiltroPlataforma.getSelectedItem().toString();
            String status = cmbFiltroStatus.getSelectedItem().toString();

            if ("Todos".equals(genero)) genero = null;
            if ("Todas".equals(plataforma)) plataforma = null;
            if ("Todos".equals(status)) status = null;

            List<Jogo> jogos = controller.listarJogosComFiltro(genero, plataforma, status);
            tableModel.setJogos(jogos);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao aplicar filtros: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Limpa todos os filtros
     */
    private void limparFiltros() {
        cmbFiltroGenero.setSelectedIndex(0);
        cmbFiltroPlataforma.setSelectedIndex(0);
        cmbFiltroStatus.setSelectedIndex(0);
        atualizarTabela();
    }

    /**
     * Mostra relatório de jogos concluídos
     */
    private void mostrarRelatorio() {
        try {
            List<String> relatorio = controller.gerarRelatorio();

            JTextArea textArea = new JTextArea(20, 40);
            textArea.setEditable(false);
            textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

            StringBuilder sb = new StringBuilder();
            for (String linha : relatorio) {
                sb.append(linha).append("\n");
            }
            textArea.setText(sb.toString());

            JScrollPane scroll = new JScrollPane(textArea);

            JOptionPane.showMessageDialog(this, scroll, "Relatório de Jogos Concluídos",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao gerar relatório: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Atualiza dados da tabela
     */
    private void atualizarTabela() {
        try {
            List<Jogo> jogos = controller.listarJogos();
            tableModel.setJogos(jogos);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar jogos: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Método principal
     */
    public static void main(String[] args) {
        // Look and Feel do sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Usar look and feel padrão se der erro
            System.out.println("Usando Look and Feel padrão");
        }

        SwingUtilities.invokeLater(() -> {
            new BibliotecaJogosGUI().setVisible(true);
        });
    }
}