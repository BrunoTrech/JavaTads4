package views;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Ajustes de disposição, preservando o Look and Feel padrão do Swing. */
public final class OrganizacaoTelas {
    private OrganizacaoTelas() {}

    public static void ajustar(JInternalFrame tela, JTable tabela, int largura, int altura) {
        tela.setSize(largura, altura);
        tela.setMinimumSize(new Dimension(Math.min(largura, 600), Math.min(altura, 430)));
        tabela.setRowHeight(25);
        tabela.setFillsViewportHeight(true);
        tabela.getTableHeader().setReorderingAllowed(false);
        if (tabela.getColumnCount() > 0) {
            tabela.getColumnModel().getColumn(0).setPreferredWidth(55);
            tabela.getColumnModel().getColumn(0).setMaxWidth(75);
        }
        if (tabela.getParent() instanceof JViewport viewport && viewport.getParent() instanceof JScrollPane scroll)
            scroll.setColumnHeaderView(tabela.getTableHeader());
    }

    public static JPanel campos(String[] rotulos, JComponent... entradas) {
        JPanel painel = new JPanel(new GridBagLayout());
        for (int i = 0; i < rotulos.length; i++) {
            GridBagConstraints label = new GridBagConstraints();
            label.gridx = 0; label.gridy = i; label.anchor = GridBagConstraints.LINE_END;
            label.insets = new Insets(5, 5, 5, 12);
            JLabel nome = new JLabel(rotulos[i]); nome.setLabelFor(entradas[i]); painel.add(nome, label);
            GridBagConstraints campo = new GridBagConstraints();
            campo.gridx = 1; campo.gridy = i; campo.weightx = 1; campo.fill = GridBagConstraints.HORIZONTAL;
            campo.insets = new Insets(5, 0, 5, 5);
            if (entradas[i] instanceof JScrollPane) entradas[i].setPreferredSize(new Dimension(240, 78));
            else entradas[i].setPreferredSize(new Dimension(240, 30));
            painel.add(entradas[i], campo);
        }
        return painel;
    }

    public static void montar(JInternalFrame tela, JPanel campos, JTable tabela, String orientacao, JButton... botoes) {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel formulario = new JPanel(new BorderLayout(0, 8));
        formulario.setBorder(BorderFactory.createTitledBorder("Formulário"));
        formulario.add(campos, BorderLayout.CENTER);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        for (JButton botao : botoes) acoes.add(botao);
        formulario.add(acoes, BorderLayout.SOUTH);
        raiz.add(formulario, BorderLayout.NORTH);
        JPanel lista = new JPanel(new BorderLayout(0, 6));
        lista.setBorder(BorderFactory.createTitledBorder("Registros cadastrados"));
        JScrollPane scroll = new JScrollPane(tabela); scroll.setColumnHeaderView(tabela.getTableHeader());
        lista.add(scroll, BorderLayout.CENTER);
        JLabel ajuda = new JLabel(orientacao); ajuda.setBorder(new EmptyBorder(4, 5, 5, 5));
        lista.add(ajuda, BorderLayout.SOUTH); raiz.add(lista, BorderLayout.CENTER);
        tela.setContentPane(raiz);
    }
}
