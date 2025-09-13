package view;

import controller.JogoController;
import model.Jogo;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Formulário para cadastro e edição de jogos
 * @author Ryan
 * @version 1.0
 */
public class FormularioJogo extends JDialog {
    private JTextField txtTitulo, txtAnoLancamento, txtNota;
    private JComboBox<String> cmbGenero, cmbPlataforma, cmbStatus;
    private JButton btnSalvar, btnCancelar;
    private JogoController controller;
    private Jogo jogoEdicao;
    private boolean sucesso = false;

    public FormularioJogo(Frame parent, JogoController controller, Jogo jogo) {
        super(parent, jogo == null ? "Novo Jogo" : "Editar Jogo", true);
        this.controller = controller;
        this.jogoEdicao = jogo;

        initComponents();
        setupLayout();
        setupEventos();

        if (jogo != null) {
            preencherFormulario(jogo);
        }

        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        txtTitulo = new JTextField(20);
        txtAnoLancamento = new JTextField(10);
        txtNota = new JTextField(5);
        txtNota.setText("0.0");

        cmbGenero = new JComboBox<>(new String[]{
                "Ação", "RPG", "Estratégia", "Aventura", "Esporte",
                "Corrida", "Simulação", "Puzzle", "Terror", "Plataforma"
        });

        cmbPlataforma = new JComboBox<>(new String[]{
                "PC", "PlayStation 5", "PlayStation 4", "Xbox Series",
                "Xbox One", "Nintendo Switch", "Mobile", "Steam Deck"
        });

        cmbStatus = new JComboBox<>(new String[]{
                "Wishlist", "Jogando", "Concluído", "Pausado", "Abandonado"
        });

        btnSalvar = new JButton("Salvar");
        btnCancelar = new JButton("Cancelar");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Título
        gbc.gridx = 0; gbc.gridy = 0;
        panelForm.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1;
        panelForm.add(txtTitulo, gbc);

        // Gênero
        gbc.gridx = 0; gbc.gridy = 1;
        panelForm.add(new JLabel("Gênero:"), gbc);
        gbc.gridx = 1;
        panelForm.add(cmbGenero, gbc);

        // Plataforma
        gbc.gridx = 0; gbc.gridy = 2;
        panelForm.add(new JLabel("Plataforma:"), gbc);
        gbc.gridx = 1;
        panelForm.add(cmbPlataforma, gbc);

        // Ano
        gbc.gridx = 0; gbc.gridy = 3;
        panelForm.add(new JLabel("Ano Lançamento:"), gbc);
        gbc.gridx = 1;
        panelForm.add(txtAnoLancamento, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 4;
        panelForm.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panelForm.add(cmbStatus, gbc);

        // Nota
        gbc.gridx = 0; gbc.gridy = 5;
        panelForm.add(new JLabel("Nota (0-10):"), gbc);
        gbc.gridx = 1;
        panelForm.add(txtNota, gbc);

        add(panelForm, BorderLayout.CENTER);

        // Botões
        JPanel panelBotoes = new JPanel(new FlowLayout());
        panelBotoes.add(btnSalvar);
        panelBotoes.add(btnCancelar);
        add(panelBotoes, BorderLayout.SOUTH);
    }

    private void setupEventos() {
        btnSalvar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvarJogo();
            }
        });

        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        // Enter para salvar
        getRootPane().setDefaultButton(btnSalvar);
    }

    private void preencherFormulario(Jogo jogo) {
        txtTitulo.setText(jogo.getTitulo());
        cmbGenero.setSelectedItem(jogo.getGenero());
        cmbPlataforma.setSelectedItem(jogo.getPlataforma());
        txtAnoLancamento.setText(String.valueOf(jogo.getAnoLancamento()));
        cmbStatus.setSelectedItem(jogo.getStatus());
        txtNota.setText(String.valueOf(jogo.getNota()));
    }

    private void salvarJogo() {
        try {
            // Criar objeto jogo
            Jogo jogo = new Jogo();

            if (jogoEdicao != null) {
                jogo.setId(jogoEdicao.getId());
            }

            jogo.setTitulo(txtTitulo.getText().trim());
            jogo.setGenero((String) cmbGenero.getSelectedItem());
            jogo.setPlataforma((String) cmbPlataforma.getSelectedItem());
            jogo.setAnoLancamento(Integer.parseInt(txtAnoLancamento.getText().trim()));
            jogo.setStatus((String) cmbStatus.getSelectedItem());
            jogo.setNota(Double.parseDouble(txtNota.getText().trim()));

            // Salvar
            if (jogoEdicao == null) {
                controller.adicionarJogo(jogo);
                JOptionPane.showMessageDialog(this, "Jogo cadastrado com sucesso!");
            } else {
                controller.atualizarJogo(jogo);
                JOptionPane.showMessageDialog(this, "Jogo atualizado com sucesso!");
            }

            sucesso = true;
            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Por favor, insira valores numéricos válidos para ano e nota!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSucesso() {
        return sucesso;
    }
}
