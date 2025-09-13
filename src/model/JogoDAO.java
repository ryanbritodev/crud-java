package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO para operações CRUD com jogos
 * @author Ryan
 * @version 1.0
 */

public class JogoDAO {
    private static final String URL = "jdbc:sqlite:biblioteca_jogos.db";

    /**
     * Inicializa o banco de dados criando a tabela se necessário
     */
    public void inicializarBanco() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS jogos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                genero TEXT NOT NULL,
                plataforma TEXT NOT NULL,
                anoLancamento INTEGER NOT NULL,
                status TEXT NOT NULL,
                nota REAL DEFAULT 0.0,
                UNIQUE(titulo, plataforma)
            )
        """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    /**
     * Obtém conexão com o banco de dados
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    /**
     * Adiciona um novo jogo ao banco
     */
    public void adicionarJogo(Jogo jogo) throws SQLException {
        String sql = "INSERT INTO jogos (titulo, genero, plataforma, anoLancamento, status, nota) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, jogo.getTitulo());
            stmt.setString(2, jogo.getGenero());
            stmt.setString(3, jogo.getPlataforma());
            stmt.setInt(4, jogo.getAnoLancamento());
            stmt.setString(5, jogo.getStatus());
            stmt.setDouble(6, jogo.getNota());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                jogo.setId(rs.getInt(1));
            }
        }
    }

    /**
     * Lista todos os jogos
     */
    public List<Jogo> listarJogos() throws SQLException {
        return listarJogosComFiltro(null, null, null);
    }

    /**
     * Lista jogos com filtros opcionais
     */
    public List<Jogo> listarJogosComFiltro(String genero, String plataforma, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM jogos WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (genero != null && !genero.isEmpty()) {
            sql.append(" AND genero = ?");
            params.add(genero);
        }
        if (plataforma != null && !plataforma.isEmpty()) {
            sql.append(" AND plataforma = ?");
            params.add(plataforma);
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        sql.append(" ORDER BY titulo");

        List<Jogo> jogos = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                jogos.add(criarJogoDoResultSet(rs));
            }
        }
        return jogos;
    }

    /**
     * Atualiza um jogo existente
     */
    public void atualizarJogo(Jogo jogo) throws SQLException {
        String sql = "UPDATE jogos SET titulo=?, genero=?, plataforma=?, anoLancamento=?, status=?, nota=? WHERE id=?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, jogo.getTitulo());
            stmt.setString(2, jogo.getGenero());
            stmt.setString(3, jogo.getPlataforma());
            stmt.setInt(4, jogo.getAnoLancamento());
            stmt.setString(5, jogo.getStatus());
            stmt.setDouble(6, jogo.getNota());
            stmt.setInt(7, jogo.getId());

            stmt.executeUpdate();
        }
    }

    /**
     * Remove um jogo pelo ID
     */
    public void removerJogo(int id) throws SQLException {
        String sql = "DELETE FROM jogos WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    /**
     * Busca um jogo pelo ID
     */
    public Jogo buscarJogoPorId(int id) throws SQLException {
        String sql = "SELECT * FROM jogos WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return criarJogoDoResultSet(rs);
            }
        }
        return null;
    }

    /**
     * Gera relatório de jogos concluídos por plataforma
     */
    public List<String> relatorioJogosConcluidos() throws SQLException {
        String sql = """
            SELECT 
                CASE 
                    WHEN ? = 'plataforma' THEN plataforma
                    ELSE genero 
                END as categoria,
                COUNT(*) as total
            FROM jogos 
            WHERE status = 'Concluído' 
            GROUP BY categoria
            ORDER BY total DESC
        """;

        List<String> relatorio = new ArrayList<>();

        // Relatório por plataforma
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT plataforma, COUNT(*) as total FROM jogos WHERE status = 'Concluído' GROUP BY plataforma ORDER BY total DESC")) {

            ResultSet rs = stmt.executeQuery();
            relatorio.add("=== JOGOS CONCLUÍDOS POR PLATAFORMA ===");
            while (rs.next()) {
                relatorio.add(rs.getString("plataforma") + ": " + rs.getInt("total") + " jogos");
            }
        }

        relatorio.add("");

        // Relatório por gênero
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT genero, COUNT(*) as total FROM jogos WHERE status = 'Concluído' GROUP BY genero ORDER BY total DESC")) {

            ResultSet rs = stmt.executeQuery();
            relatorio.add("=== JOGOS CONCLUÍDOS POR GÊNERO ===");
            while (rs.next()) {
                relatorio.add(rs.getString("genero") + ": " + rs.getInt("total") + " jogos");
            }
        }

        return relatorio;
    }

    /**
     * Verifica se existe jogo com mesmo título e plataforma
     */
    public boolean existeJogoTituloPlataforma(String titulo, String plataforma, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM jogos WHERE titulo = ? AND plataforma = ? AND id != ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, titulo);
            stmt.setString(2, plataforma);
            stmt.setInt(3, idExcluir);

            ResultSet rs = stmt.executeQuery();
            return rs.getInt(1) > 0;
        }
    }

    /**
     * Cria objeto Jogo a partir do ResultSet
     */
    private Jogo criarJogoDoResultSet(ResultSet rs) throws SQLException {
        return new Jogo(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("genero"),
                rs.getString("plataforma"),
                rs.getInt("anoLancamento"),
                rs.getString("status"),
                rs.getDouble("nota")
        );
    }
}
