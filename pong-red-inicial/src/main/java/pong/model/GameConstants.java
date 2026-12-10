package pong.model;

@ConfiguracionJuego(host = "localhost", puerto = 12345, velocidadPelota = 3)
public final class GameConstants {

    private GameConstants() {}

    // DIMENSIONES DE PANTALLA
    public static final int SCREEN_WIDTH = 600;
    public static final int SCREEN_HEIGHT = 400;
    public static final int FOOTER_HEIGHT = 35;
    public static final int PLAY_AREA_HEIGHT = SCREEN_HEIGHT - FOOTER_HEIGHT; // 365 px

    // PALETAS
    public static final int PADDLE_WIDTH = 12;
    public static final int PADDLE_HEIGHT = 70;
    public static final int PADDLE_ARC = 6;
    public static final int PADDLE_P1_X = 20;
    public static final int PADDLE_P2_X = SCREEN_WIDTH - PADDLE_WIDTH - 20; // 568 px
    public static final int PADDLE_MIN_Y = 0;
    public static final int PADDLE_MAX_Y = PLAY_AREA_HEIGHT - PADDLE_HEIGHT; // 295 px
    public static final int PADDLE_INITIAL_Y = (PLAY_AREA_HEIGHT - PADDLE_HEIGHT) / 2;
    public static final int PADDLE_SPEED = 20;

    // PELOTA
    public static final int BALL_SIZE = 12;
    public static final int BALL_INITIAL_X = (SCREEN_WIDTH - BALL_SIZE) / 2;
    public static final int BALL_INITIAL_Y = (PLAY_AREA_HEIGHT - BALL_SIZE) / 2;
    public static final int BALL_BASE_SPEED_X = 5;
    public static final int BALL_BASE_SPEED_Y = 3;
    public static final int BALL_MIN_Y = 0;
    public static final int BALL_MAX_Y = PLAY_AREA_HEIGHT - BALL_SIZE; // 353 px

    // RED Y SIMULACIÓN
    public static final String SERVER_HOST = "localhost";
    public static final int SERVER_PORT = 12345;
    public static final int TARGET_FPS = 60;
}