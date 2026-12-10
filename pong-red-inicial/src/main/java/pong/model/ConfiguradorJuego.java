package pong.model;

public class ConfiguradorJuego {
    public static JuegoConfig cargarConfiguracion(Class<?> claseAnotada) throws ConfiguracionJuegoException {
        if (claseAnotada == null) {
            throw new ConfiguracionJuegoException("La clase con la configuracion del juego no puede ser nula");
        }
        if (!claseAnotada.isAnnotationPresent(ConfiguracionJuego.class)) {
            throw new ConfiguracionJuegoException("La anotacion configuracion juego debe estar presente");
        }
        ConfiguracionJuego configuracion = claseAnotada.getAnnotation(ConfiguracionJuego.class);
        String host = configuracion.host();
        if (host == null || host.isBlank()) {
            throw new ConfiguracionJuegoException("La direccion de host debe estar presente");
        }
        int puerto = configuracion.puerto();
        if ((puerto < 1024) || (puerto > 65535)){
            throw new ConfiguracionJuegoException(
                    "Puerto inválido (" + puerto + "). Debe estar en el rango 1024-65535."
            );
        }
        int velocidadPelota = configuracion.velocidadPelota();
        if (velocidadPelota <= 0) {
            throw new ConfiguracionJuegoException(
                    "Velocidad de pelota inválida (" + velocidadPelota + "). Debe ser un valor positivo."
            );
        }
        return new JuegoConfig(host,puerto,velocidadPelota);
    }
}
