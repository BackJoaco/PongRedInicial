package pong.model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ConfiguracionJuego {
    String host() default "localhost";
    int puerto() default 12345;
    int velocidadPelota() default 3;
}
