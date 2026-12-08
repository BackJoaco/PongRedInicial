package pong.client;

import pong.model.GameConstants;
import pong.model.GameState;
import pong.client.PongCanvas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class PongUnifiedClient extends JFrame {
    private final String baseUrl = "http://" + GameConstants.SERVER_HOST + ":" + GameConstants.SERVER_PORT;
    private final GameState state = new GameState();
    private final PongCanvas canvas;
    private final HttpClient httpClient;

    private final JButton btnPlayer1 = new JButton();
    private final JButton btnPlayer2 = new JButton();

    private boolean p1Connected = false;
    private boolean p2Connected = false;

    // Códigos virtuales de teclado gestionados exclusivamente en la vista
    private int p1KeyUpCode;
    private int p1KeyDownCode;
    private int p2KeyUpCode;
    private int p2KeyDownCode;

    public PongUnifiedClient() {
        super("Pong en Red - Cliente Unificado");
        this.canvas = new PongCanvas(state);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(1000))
                .build();

        // Mapeo inicial de teclas según los valores por defecto del estado
        actualizarMapeoTeclas();

        setLayout(new BorderLayout());
        add(canvas, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(new Color(30, 30, 40));
        btnPlayer1.setFocusable(false);
        btnPlayer2.setFocusable(false);

        actualizarBotones();

        controlPanel.add(btnPlayer1);
        controlPanel.add(btnPlayer2);
        add(controlPanel, BorderLayout.NORTH);

        btnPlayer1.addActionListener(e -> togglePlayer(1));
        btnPlayer2.addActionListener(e -> togglePlayer(2));

        // Listener dinámico evaluado contra las variables locales de la UI
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();

                if (p1Connected) {
                    if (key == p1KeyUpCode) {
                        sendMove(1, state.paddle1Y - GameConstants.PADDLE_SPEED);
                    } else if (key == p1KeyDownCode) {
                        sendMove(1, state.paddle1Y + GameConstants.PADDLE_SPEED);
                    }
                }

                if (p2Connected) {
                    if (key == p2KeyUpCode) {
                        sendMove(2, state.paddle2Y - GameConstants.PADDLE_SPEED);
                    } else if (key == p2KeyDownCode) {
                        sendMove(2, state.paddle2Y + GameConstants.PADDLE_SPEED);
                    }
                }
            }
        });

        Timer refreshTimer = new Timer(25, e -> pollGameState());
        refreshTimer.start();

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void actualizarMapeoTeclas() {
        p1KeyUpCode = parseKeyCode(state.p1KeyUp);
        p1KeyDownCode = parseKeyCode(state.p1KeyDown);
        p2KeyUpCode = parseKeyCode(state.p2KeyUp);
        p2KeyDownCode = parseKeyCode(state.p2KeyDown);
    }

    private void actualizarBotones() {
        if (!p1Connected) {
            btnPlayer1.setText("Conectar " + state.p1Name + " (" + state.p1KeyUp + " / " + state.p1KeyDown + ")");
            btnPlayer1.setBackground(null);
            btnPlayer1.setForeground(Color.WHITE);
        } else {
            btnPlayer1.setText("Desconectar " + state.p1Name);
            btnPlayer1.setBackground(new Color(180, 60, 60));
            btnPlayer1.setForeground(Color.WHITE);
        }

        if (!p2Connected) {
            btnPlayer2.setText("Conectar " + state.p2Name + " (" + state.p2KeyUp + " / " + state.p2KeyDown + ")");
            btnPlayer2.setBackground(null);
            btnPlayer2.setForeground(Color.WHITE);
        } else {
            btnPlayer2.setText("Desconectar " + state.p2Name);
            btnPlayer2.setBackground(new Color(180, 60, 60));
            btnPlayer2.setForeground(Color.WHITE);
        }
    }

    private void togglePlayer(int playerId) {
        boolean isConnected = (playerId == 1) ? p1Connected : p2Connected;
        if (!isConnected) {
            connectPlayer(playerId);
        } else {
            disconnectPlayer(playerId);
        }
    }

    private void connectPlayer(int playerId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/connect?player=" + playerId))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(res -> SwingUtilities.invokeLater(() -> {
                        String body = res.body();
                        // Formato: INIT:<id>,<nombre>,<teclaArriba>,<teclaAbajo>
                        if (body != null && body.startsWith("INIT:")) {
                            String[] parts = body.substring(5).split(",");
                            if (parts.length >= 4) {
                                int id = Integer.parseInt(parts[0]);
                                String nombre = parts[1];
                                String upKeyStr = parts[2];
                                String downKeyStr = parts[3];

                                if (id == 1) {
                                    p1Connected = true;
                                    state.p1Id = id;
                                    state.p1Name = nombre;
                                    state.p1KeyUp = upKeyStr;
                                    state.p1KeyDown = downKeyStr;
                                } else {
                                    p2Connected = true;
                                    state.p2Id = id;
                                    state.p2Name = nombre;
                                    state.p2KeyUp = upKeyStr;
                                    state.p2KeyDown = downKeyStr;
                                }
                                actualizarMapeoTeclas();
                            }

                            state.statusMessage = null;
                            actualizarBotones();
                            canvas.requestFocusInWindow();
                            canvas.repaint();
                        } else {
                            state.statusMessage = "Error al conectar P" + playerId + ": " + body;
                            canvas.repaint();
                        }
                    }))
                    .exceptionally(ex -> {
                        SwingUtilities.invokeLater(() -> {
                            state.statusMessage = "Servidor no responde o bloqueado";
                            canvas.repaint();
                        });
                        return null;
                    });
        } catch (Exception e) {
            state.statusMessage = "Error de conexion: " + e.getMessage();
            canvas.repaint();
        }
    }

    private void disconnectPlayer(int playerId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/disconnect?player=" + playerId))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(res -> SwingUtilities.invokeLater(() -> {
                        if (playerId == 1) {
                            p1Connected = false;
                        } else {
                            p2Connected = false;
                        }
                        actualizarBotones();
                        canvas.requestFocusInWindow();
                        canvas.repaint();
                    }));
        } catch (Exception e) {
            state.statusMessage = "Error al desconectar: " + e.getMessage();
            canvas.repaint();
        }
    }

    private void sendMove(int playerId, int targetY) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/move?player=" + playerId + "&y=" + targetY))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception ignored) {}
    }

    private void pollGameState() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/state"))
                    .GET()
                    .build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(res -> {
                        String body = res.body();
                        if (body != null && body.startsWith("STATE:")) {
                            String[] d = body.substring(6).split(",");
                            state.paddle1Y = Integer.parseInt(d[0]);
                            state.paddle2Y = Integer.parseInt(d[1]);
                            state.ballX = Integer.parseInt(d[2]);
                            state.ballY = Integer.parseInt(d[3]);
                            state.score1 = Integer.parseInt(d[4]);
                            state.score2 = Integer.parseInt(d[5]);
                            if (d.length >= 7) {
                                state.gameRunning = Boolean.parseBoolean(d[6]);
                            }
                            canvas.repaint();
                        }
                    });
        } catch (Exception ignored) {}
    }

    private int parseKeyCode(String keyStr) {
        if (keyStr == null || keyStr.trim().isEmpty()) {
            return KeyEvent.VK_UNDEFINED;
        }
        String upper = keyStr.trim().toUpperCase();
        return switch (upper) {
            case "UP", "ARRIBA" -> KeyEvent.VK_UP;
            case "DOWN", "ABAJO" -> KeyEvent.VK_DOWN;
            case "LEFT", "IZQUIERDA" -> KeyEvent.VK_LEFT;
            case "RIGHT", "DERECHA" -> KeyEvent.VK_RIGHT;
            case "SPACE", "ESPACIO" -> KeyEvent.VK_SPACE;
            default -> {
                if (upper.length() == 1) {
                    yield KeyEvent.getExtendedKeyCodeForChar(upper.charAt(0));
                }
                yield KeyEvent.VK_UNDEFINED;
            }
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PongUnifiedClient().setVisible(true));
    }
}