package pong.model;

import static pong.model.GameConstants.*;

public class PhysicsEngine {
    private int paddle1Y = PADDLE_INITIAL_Y;
    private int paddle2Y = PADDLE_INITIAL_Y;
    private int ballX = BALL_INITIAL_X;
    private int ballY = BALL_INITIAL_Y;
    private int ballSpeedX = BALL_BASE_SPEED_X;
    private int ballSpeedY = BALL_BASE_SPEED_Y;
    private int score1 = 0;
    private int score2 = 0;
    private boolean gameRunning = false;

    public PhysicsEngine(int velocidadPelota) {
        if (velocidadPelota <= 0) {
            throw new IllegalArgumentException("La velocidad de la pelota debe ser positiva.");
        }
        this.ballSpeedY = velocidadPelota;
        resetGame();
    }

    public PhysicsEngine() {
    }

    public void setGameRunning(boolean running) {
        this.gameRunning = running;
        if (!running) {
            resetBall(1);
        }
    }

    public boolean isGameRunning() {
        return gameRunning;
    }

    public void movePaddle(int playerId, int targetY) throws MovimientoInvalidoException {
        if (targetY < PADDLE_MIN_Y || targetY > PADDLE_MAX_Y) {
            throw new MovimientoInvalidoException(
                    "Movimiento fuera de rango para jugador " + playerId + ": Y=" + targetY +
                            " (rango válido: " + PADDLE_MIN_Y + ".." + PADDLE_MAX_Y + ")"
            );
        }

        if (playerId == 1) {
            this.paddle1Y = targetY;
        } else if (playerId == 2) {
            this.paddle2Y = targetY;
        }
    }

    public PhysicsState tick() {
        if (gameRunning) {
            ballX += ballSpeedX;
            ballY += ballSpeedY;

            // Rebote vertical
            if (ballY <= BALL_MIN_Y) {
                ballY = BALL_MIN_Y;
                ballSpeedY = Math.abs(ballSpeedY);
            } else if (ballY >= BALL_MAX_Y) {
                ballY = BALL_MAX_Y;
                ballSpeedY = -Math.abs(ballSpeedY);
            }

            // Colisión con Paleta 1 (Izquierda)
            if (ballX <= PADDLE_P1_X + PADDLE_WIDTH && ballX >= PADDLE_P1_X
                    && ballY + BALL_SIZE >= paddle1Y && ballY <= paddle1Y + PADDLE_HEIGHT) {
                ballSpeedX = Math.abs(ballSpeedX);
            }

            // Colisión con Paleta 2 (Derecha)
            if (ballX + BALL_SIZE >= PADDLE_P2_X && ballX <= PADDLE_P2_X + PADDLE_WIDTH
                    && ballY + BALL_SIZE >= paddle2Y && ballY <= paddle2Y + PADDLE_HEIGHT) {
                ballSpeedX = -Math.abs(ballSpeedX);
            }

            // Goles y reinicio de pelota
            if (ballX < 0) {
                score2++;
                resetBall(-1);
            } else if (ballX > SCREEN_WIDTH) {
                score1++;
                resetBall(1);
            }
        }

        return new PhysicsState(paddle1Y, paddle2Y, ballX, ballY, score1, score2, gameRunning);
    }

    public void resetGame() {
        this.paddle1Y = PADDLE_INITIAL_Y;
        this.paddle2Y = PADDLE_INITIAL_Y;
        this.score1 = 0;
        this.score2 = 0;
        this.gameRunning = false;
        resetBall(1);
    }

    private void resetBall(int directionX) {
        this.ballX = BALL_INITIAL_X;
        this.ballY = BALL_INITIAL_Y;
        this.ballSpeedX = BALL_BASE_SPEED_X * directionX;
        this.ballSpeedY = (Math.random() > 0.5 ? BALL_BASE_SPEED_Y : -BALL_BASE_SPEED_Y);
    }
}