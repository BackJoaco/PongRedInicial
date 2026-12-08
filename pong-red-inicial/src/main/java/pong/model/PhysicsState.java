package pong.model;

public record PhysicsState(
        int paddle1Y,
        int paddle2Y,
        int ballX,
        int ballY,
        int score1,
        int score2,
        boolean gameRunning
) {}