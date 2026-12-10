package pong.model;

public class MovimientoInvalidoException extends RuntimeException {
    public MovimientoInvalidoException(String message) {
        super(message);
    }

    public MovimientoInvalidoException() {
        super();
    }
}
