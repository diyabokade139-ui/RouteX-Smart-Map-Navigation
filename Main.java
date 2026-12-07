
package com.routex;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            MapWindow window = new MapWindow();

            window.setVisible(true);

        });
    }
}
