package pong.client;

import pong.model.GameState;
import static pong.model.GameConstants.*;

import javax.swing.*;
import java.awt.*;

public class PongCanvas extends JPanel {
    private final GameState state;

    public PongCanvas(GameState state) {
        this.state = state;
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(new Color(20, 20, 25));
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Línea central divisoria
        g2.setColor(new Color(60, 60, 75));
        Stroke dashed = new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{10, 8}, 0);
        g2.setStroke(dashed);
        g2.drawLine(SCREEN_WIDTH / 2, 0, SCREEN_WIDTH / 2, PLAY_AREA_HEIGHT);

        // Nombres sobre el marcador (leídos de GameState)
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics nameFm = g2.getFontMetrics();

        g2.setColor(new Color(100, 180, 255));
        g2.drawString(state.p1Name, (SCREEN_WIDTH / 4) - (nameFm.stringWidth(state.p1Name) / 2), 22);

        g2.setColor(new Color(255, 120, 120));
        g2.drawString(state.p2Name, (3 * SCREEN_WIDTH / 4) - (nameFm.stringWidth(state.p2Name) / 2), 22);

        // Marcador numérico
        g2.setFont(new Font("Monospaced", Font.BOLD, 36));
        g2.setColor(new Color(230, 230, 240));
        String scoreText = String.format("%02d   %02d", state.score1, state.score2);
        FontMetrics scoreFm = g2.getFontMetrics();
        g2.drawString(scoreText, (SCREEN_WIDTH - scoreFm.stringWidth(scoreText)) / 2, 58);

        // Estado en espera
        if (!state.gameRunning) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 17));
            g2.setColor(new Color(255, 205, 80));
            String waitingText = "ESPERANDO AMBOS JUGADORES...";
            FontMetrics wfm = g2.getFontMetrics();
            g2.drawString(waitingText, (SCREEN_WIDTH - wfm.stringWidth(waitingText)) / 2, PLAY_AREA_HEIGHT / 2 - 20);
        }

        // Paletas
        g2.setColor(new Color(70, 150, 255));
        g2.fillRoundRect(PADDLE_P1_X, state.paddle1Y, PADDLE_WIDTH, PADDLE_HEIGHT, PADDLE_ARC, PADDLE_ARC);

        g2.setColor(new Color(255, 80, 80));
        g2.fillRoundRect(PADDLE_P2_X, state.paddle2Y, PADDLE_WIDTH, PADDLE_HEIGHT, PADDLE_ARC, PADDLE_ARC);

        // Pelota
        g2.setColor(Color.WHITE);
        g2.fillOval(state.ballX, state.ballY, BALL_SIZE, BALL_SIZE);

        // Barra inferior (Footer)
        g2.setColor(new Color(30, 30, 40));
        g2.fillRect(0, PLAY_AREA_HEIGHT, SCREEN_WIDTH, FOOTER_HEIGHT);
        g2.setColor(new Color(50, 50, 65));
        g2.setStroke(new BasicStroke(1));
        g2.drawLine(0, PLAY_AREA_HEIGHT, SCREEN_WIDTH, PLAY_AREA_HEIGHT);

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        if (state.statusMessage != null) {
            g2.setColor(new Color(255, 100, 100));
            g2.drawString("⚠ " + state.statusMessage, 20, SCREEN_HEIGHT - 13);
        } else if (state.gameRunning) {
            g2.setColor(new Color(100, 255, 120));
            String p1Info = state.p1Name + " [" + state.p1KeyUp + "/" + state.p1KeyDown + "]";
            String p2Info = state.p2Name + " [" + state.p2KeyUp + "/" + state.p2KeyDown + "]";
            g2.drawString("● EN JUEGO | " + p1Info + "  vs  " + p2Info, 20, SCREEN_HEIGHT - 13);
        } else {
            g2.setColor(new Color(180, 180, 200));
            g2.drawString("Conectar ambos jugadores para iniciar la partida.", 20, SCREEN_HEIGHT - 13);
        }
    }
}