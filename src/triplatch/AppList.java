package triplatch;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Objects;
import java.util.stream.Stream;

public class AppList extends JScrollPane {
    private static final Font listFont = new Font(Font.SANS_SERIF, Font.PLAIN, 20);

    record SteamApp(String name, String appID) {}

    public AppList() {
        super();
        DefaultListModel<String> steamAppListModel = new DefaultListModel<>();
        SteamApp[] appList = getInstalledGames();
        Arrays.sort(appList, Comparator.comparing(o -> o.name));
        for (SteamApp s : appList) {
            steamAppListModel.addElement(s.name);
        }

        JList<String> list = new JList<>(steamAppListModel);
        list.setBackground(new Color(63, 63, 63));
        list.setFont(listFont);
        list.setForeground(Color.WHITE);
        list.setSelectionBackground(new Color(127, 127, 127));
        list.setSelectionForeground(Color.WHITE);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(BorderFactory.createEmptyBorder());
                return this;
            }
        });
        setViewportView(list);

        setPreferredSize(new Dimension(400, 0));
        setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        setBorder(null);

        JScrollBar scrollBar = getVerticalScrollBar();
        scrollBar.setBackground(new Color(63, 63, 63));
        scrollBar.setPreferredSize(new Dimension(16, 0));
        scrollBar.setUI(new BasicScrollBarUI() {
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}

            @Override
            protected JButton createDecreaseButton(int orientation) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Color drawColor = new Color(255, 255, 255, 127);
                g.setColor(drawColor);
                ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int barSpan = isDragging ? r.width * 3 / 5 : r.width / 2;
                int barOffset = isDragging ? r.width / 5 : r.width / 4;
                g.fillRoundRect(r.x + barOffset, r.y + barOffset, r.width - barOffset * 2, r.height - barOffset * 2, barSpan, barSpan);
            }
        });
    }

    private static SteamApp[] getInstalledGames() {
        Path appRoot = switch (System.getProperty("os.name").split(" ")[0]) {
            // I have not tested anything here but the Linux version, so this may not work on Windows/Mac
            case "Windows" -> Paths.get(System.getenv("ProgramFiles(x86)"))
                    .resolve("Steam")
                    .resolve("steamapps");
            case "Mac" -> Paths.get(System.getProperty("user.home"))
                    .resolve("Library")
                    .resolve("Application Support")
                    .resolve("Steam")
                    .resolve("steamapps");
            case "Linux" -> Paths.get(System.getProperty("user.home"))
                        .resolve(".steam")
                        .resolve("steam")
                        .resolve("steamapps");
            default -> throw new UnsupportedOperationException("Unsupported Operating System.");
        };


        LinkedList<SteamApp> steamApps = new LinkedList<>();
        try (Stream<Path> files = Files.list(appRoot)) {
            for (Path p : files.toList()) {
                if (p.getFileName().toString().endsWith(".acf")) {
                    String[] data = Files.readString(p).split("\n");
                    String appID = null;
                    String name = null;
                    for (String s : data) {
                        if (s.contains("\"appid\"")) {
                            appID = s.split("\t")[3].replaceAll("\"", "");
                        } else if (s.contains("\"name\"")) {
                            name = s.split("\t")[3].replaceAll("\"", "");
                        }
                    }

                    if (name != null && appID != null) {
                        steamApps.add(new SteamApp(name, appID));
                    }
                }
            }
            return steamApps.toArray(new SteamApp[0]);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
