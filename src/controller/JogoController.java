package controller;

import model.Jogo;
import model.JogoDAO;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.List;

/**
 * Controller para gerenciar operações de jogos
 * @author Ryan
 * @version 1.0
 */
public class JogoController {
    private JogoDAO jogoDAO;

    public JogoController() {
        this.jogoDAO = new JogoDAO();
        try {
            jogoDAO.inicializarBanco();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar banco de dados: " + e.getMessage());
        }
    }

    /**
     * Valida os dados do jogo
     */
    public void validarJogo(Jogo jogo) throws IllegalArgumentException {
        if (jogo.getTitulo() == null || jogo.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("Título é obrigatório!");
        }

        if (jogo.getGenero() == null || jogo.getGenero().trim().isEmpty()) {
            throw new IllegalArgumentException("Gênero é obrigatório!");
        }

        if (jogo.getPlataforma() == null || jogo.getPlataforma().trim().isEmpty()) {
            throw new IllegalArgumentException("Plataforma é obrigatória!");
        }

        int anoAtual = Calendar.getInstance().get(Calendar.YEAR);
        if (jogo.getAnoLancamento() < 1970 || jogo.getAnoLancamento() > anoAtual + 5) {
            throw new IllegalArgumentException("Ano de lançamento inválido! Deve estar entre 1970 e " + (anoAtual + 5));
        }

        if (jogo.getStatus() == null || jogo.getStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("Status é obrigatório!");
        }

        if (jogo.getNota() < 0 || jogo.getNota() > 10) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10!");
        }
    }

    /**
     * Adiciona novo jogo
     */
    public void adicionarJogo(Jogo jogo) throws Exception {
        validarJogo(jogo);

        try {
            if (jogoDAO.existeJogoTituloPlataforma(jogo.getTitulo(), jogo.getPlataforma(), 0)) {
                throw new IllegalArgumentException("Já existe um jogo com este título nesta plataforma!");
            }
            jogoDAO.adicionarJogo(jogo);
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                throw new IllegalArgumentException("Já existe um jogo com este título nesta plataforma!");
            }
            throw new Exception("Erro ao adicionar jogo: " + e.getMessage());
        }
    }

    /**
     * Lista todos os jogos
     */
    public List<Jogo> listarJogos() throws Exception {
        try {
            return jogoDAO.listarJogos();
        } catch (SQLException e) {
            throw new Exception("Erro ao listar jogos: " + e.getMessage());
        }
    }

    /**
     * Lista jogos com filtros
     */
    public List<Jogo> listarJogosComFiltro(String genero, String plataforma, String status) throws Exception {
        try {
            return jogoDAO.listarJogosComFiltro(genero, plataforma, status);
        } catch (SQLException e) {
            throw new Exception("Erro ao filtrar jogos: " + e.getMessage());
        }
    }

    /**
     * Atualiza jogo existente
     */
    public void atualizarJogo(Jogo jogo) throws Exception {
        validarJogo(jogo);

        try {
            if (jogoDAO.existeJogoTituloPlataforma(jogo.getTitulo(), jogo.getPlataforma(), jogo.getId())) {
                throw new IllegalArgumentException("Já existe outro jogo com este título nesta plataforma!");
            }
            jogoDAO.atualizarJogo(jogo);
        } catch (SQLException e) {
            throw new Exception("Erro ao atualizar jogo: " + e.getMessage());
        }
    }

    /**
     * Remove jogo
     */
    public void removerJogo(int id) throws Exception {
        try {
            jogoDAO.removerJogo(id);
        } catch (SQLException e) {
            throw new Exception("Erro ao remover jogo: " + e.getMessage());
        }
    }

    /**
     * Busca jogo por ID
     */
    public Jogo buscarJogoPorId(int id) throws Exception {
        try {
            return jogoDAO.buscarJogoPorId(id);
        } catch (SQLException e) {
            throw new Exception("Erro ao buscar jogo: " + e.getMessage());
        }
    }

    /**
     * Gera relatório de jogos concluídos
     */
    public List<String> gerarRelatorio() throws Exception {
        try {
            return jogoDAO.relatorioJogosConcluidos();
        } catch (SQLException e) {
            throw new Exception("Erro ao gerar relatório: " + e.getMessage());
        }
    }
}