package pong.model;

public class ConfiguracionJuegoException extends Exception {
    public ConfiguracionJuegoException(String message) {
        super(message);
    }

    public ConfiguracionJuegoException() {
        super();
    }

    public ConfiguracionJuegoException(String message, Throwable cause) {
        super(message, cause);
    }
}
