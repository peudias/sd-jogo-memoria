package com.sd.client.jogo_memoria.Fronts;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.UIManager;

public class CartaPanel extends JPanel {

    private final JButton botao;
    
    public CartaPanel() {
        
        setLayout(new BorderLayout());
        
        setPreferredSize(new Dimension(90, 90));
        
        botao = new JButton("*");
        
        botao.setFont(new Font("Arial", Font.BOLD, 24));
        botao.setFocusPainted(false);

        add(botao, BorderLayout.CENTER);
    }
    
     public JButton getBotao() {
        return botao;
    }

    public void mostrarValor(int valor) {
        botao.setText(String.valueOf(valor));
    }

    public void esconderValor() {
        botao.setText("*");
    }               
    
    public void marcarComoDescoberta() {
        botao.setBorder(BorderFactory.createLineBorder(Color.GREEN, 3));
    }
    
    public void marcarComoErrada() {
        botao.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
    }
    
    public void removerDestaque() {
        botao.setBorder(UIManager.getBorder("Button.border"));
    }
}

