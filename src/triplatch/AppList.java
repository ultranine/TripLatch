package triplatch;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.stream.Stream;

public class AppList extends JScrollPane {
    record SteamApp(String name, String appID) {}

    public AppList() {
        DefaultListModel<String> steamAppListModel = new DefaultListModel<>();
        for (SteamApp s : getInstalledGames()) {
            steamAppListModel.addElement(s.name);
        }

        JList<String> list = new JList<>(steamAppListModel);

        super(list);

        setPreferredSize(new Dimension(400, 0));
        getViewport().setBackground(new Color(15, 15, 15));
        setBorder(null);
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
