package pong.model;

public class GameState {
    public int paddle1Y = GameConstants.PADDLE_INITIAL_Y;
    public int paddle2Y = GameConstants.PADDLE_INITIAL_Y;
    public int ballX = GameConstants.BALL_INITIAL_X;
    public int ballY = GameConstants.BALL_INITIAL_Y;
    public int score1 = 0;
    public int score2 = 0;
    public boolean gameRunning = false;
    public String statusMessage = null;

    // Configuración del Jugador 1
    public int p1Id = 1;
    public String p1Name = "Jugador 1";
    public String p1KeyUp = "W";
    public String p1KeyDown = "S";

    // Configuración del Jugador 2
    public int p2Id = 2;
    public String p2Name = "Jugador 2";
    public String p2KeyUp = "UP";
    public String p2KeyDown = "DOWN";
}