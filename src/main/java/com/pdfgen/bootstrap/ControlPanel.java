package com.pdfgen.bootstrap;

import com.pdfgen.adapters.desktop.InstanceRegistry;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/** Local desktop panel for starting, stopping, and inspecting the PDF Generator viewer. */
final class ControlPanel {
    private static final Path LOG = Path.of("logs/pdf-generator.log");
    private static final Path JAR = Path.of("app/pdf-generator.jar");

    private ControlPanel() {}

    static void launch(String[] args) {
        SwingUtilities.invokeLater(() -> new ControlPanel().show());
    }

    private final InstanceRegistry registry = new InstanceRegistry(ServeLauncher.RUN_DIR);
    private final JLabel status = new JLabel("Checking application status…");
    private final JTextArea logs = new JTextArea();
    private final JButton start = new JButton("Start application");
    private final JButton stop = new JButton("Stop application");
    private final JButton open = new JButton("Open application");

    private void show() {
        JFrame frame = new JFrame("PDF Generator — Control Panel");
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setSize(760, 520);
        frame.setLocationRelativeTo(null);
        JPanel top = new JPanel(new BorderLayout(12, 8));
        top.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        status.setFont(status.getFont().deriveFont(Font.BOLD, 15f));
        top.add(status, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton refresh = new JButton("Refresh logs");
        buttons.add(start); buttons.add(stop); buttons.add(open); buttons.add(refresh);
        top.add(buttons, BorderLayout.SOUTH);
        logs.setEditable(false);
        logs.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(logs), BorderLayout.CENTER);
        start.addActionListener(e -> startApp());
        stop.addActionListener(e -> stopApp());
        open.addActionListener(e -> instance().ifPresent(i -> com.pdfgen.adapters.desktop.Browser.open(i.url())));
        refresh.addActionListener(e -> refresh());
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { refresh(); }
        });
        frame.setVisible(true);
        new Timer(2000, e -> refresh()).start();
    }

    private Optional<InstanceRegistry.Instance> instance() {
        return registry.readPublished().filter(this::isAlive);
    }

    private boolean isAlive(InstanceRegistry.Instance instance) {
        try (var client = java.net.http.HttpClient.newHttpClient()) {
            var request = java.net.http.HttpRequest.newBuilder(java.net.URI.create(instance.url() + "api/ping"))
                    .timeout(Duration.ofSeconds(1)).GET().build();
            String body = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString()).body();
            return body.contains("\"instanceId\":\"" + instance.id() + "\"");
        } catch (Exception ignored) { return false; }
    }

    private void refresh() {
        Optional<InstanceRegistry.Instance> running = instance();
        status.setText(running.map(i -> "Running · http://127.0.0.1:" + i.port()).orElse("Stopped"));
        start.setEnabled(running.isEmpty());
        stop.setEnabled(running.isPresent());
        open.setEnabled(running.isPresent());
        try {
            List<String> lines = Files.exists(LOG) ? Files.readAllLines(LOG) : List.of("No log file yet.");
            logs.setText(String.join("\n", lines.subList(Math.max(0, lines.size() - 500), lines.size())));
            logs.setCaretPosition(logs.getDocument().getLength());
        } catch (IOException e) { logs.setText("Cannot read log: " + e.getMessage()); }
    }

    private void startApp() {
        try {
            Path javaw = Path.of(System.getProperty("java.home"), "bin", "javaw.exe");
            if (!Files.isRegularFile(javaw)) javaw = Path.of(System.getProperty("java.home"), "bin", "javaw");
            new ProcessBuilder(javaw.toString(), "-jar", JAR.toAbsolutePath().toString(), "serve")
                    .directory(Path.of(".").toAbsolutePath().toFile()).start();
            javax.swing.Timer timer = new javax.swing.Timer(500, e -> refresh());
            timer.setRepeats(true); timer.start();
            new Timer(20000, e -> timer.stop()).start();
        } catch (IOException e) { JOptionPane.showMessageDialog(null, "Could not start: " + e.getMessage()); }
    }

    private void stopApp() {
        instance().ifPresent(i -> {
            try {
                var request = java.net.http.HttpRequest.newBuilder(java.net.URI.create(i.url() + "api/shutdown"))
                        .header("X-Pdfgen-Action", "shutdown").POST(java.net.http.HttpRequest.BodyPublishers.noBody()).build();
                java.net.http.HttpClient.newHttpClient().send(request, java.net.http.HttpResponse.BodyHandlers.discarding());
            } catch (Exception e) { JOptionPane.showMessageDialog(null, "Could not stop: " + e.getMessage()); }
        });
        new Timer(500, e -> refresh()).start();
    }

}
