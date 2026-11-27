
package com.chatsd.sd.jogo.memoria;

import com.chatsd.sd.jogo.memoria.Front.TabuleiroScreen;
import javax.swing.SwingUtilities;

public class Application {

     public static void main(String[] args) {

         SwingUtilities.invokeLater(() -> {
            new TabuleiroScreen(4).setVisible(true);
        });

    }
}
