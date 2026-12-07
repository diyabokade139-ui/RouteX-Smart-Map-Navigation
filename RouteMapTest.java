

package com.routex;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class RouteMapTest {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception exception) {

                System.out.println(
                        "Using default application theme."
                );
            }

            RouteMapWindow window =
                    new RouteMapWindow();

            window.setVisible(true);
        });
    }
}
