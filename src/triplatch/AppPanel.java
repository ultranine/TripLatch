package triplatch;

import javax.swing.*;
import java.awt.*;

public class AppPanel extends JPanel {
    public AppPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1280, 800));
        setBackground(new Color(31, 31, 31));

        AppList appList = new AppList();
        add(appList, BorderLayout.WEST);


    }
}
