package view;

import model.Jogo;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de tabela para exibir jogos
 * @author Ryan
 * @version 1.0
 */
public class JogoTableModel extends AbstractTableModel {
    private List<Jogo> jogos = new ArrayList<>();
    private final String[] colunas = {"ID", "Título", "Gênero", "Plataforma", "Ano", "Status", "Nota"};

    public void setJogos(List<Jogo> jogos) {
        this.jogos = jogos;
        fireTableDataChanged();
    }

    public Jogo getJogo(int row) {
        return jogos.get(row);
    }

    @Override
    public int getRowCount() {
        return jogos.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int column) {
        return colunas[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Jogo jogo = jogos.get(row);
        switch (column) {
            case 0: return jogo.getId();
            case 1: return jogo.getTitulo();
            case 2: return jogo.getGenero();
            case 3: return jogo.getPlataforma();
            case 4: return jogo.getAnoLancamento();
            case 5: return jogo.getStatus();
            case 6: return jogo.getNota();
            default: return null;
        }
    }


    @Override
    public Class<?> getColumnClass(int column) {
        switch (column) {
            case 0:
            case 4: return Integer.class;
            case 6: return Double.class;
            default: return String.class;
        }
    }
}
