package triplatch;

import javax.swing.*;

public class MainLauncher {
    void main() {
        JFrame window = new JFrame("TripLatch");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        AppPanel appPanel = new AppPanel();
        window.add(appPanel);
        window.pack();

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
