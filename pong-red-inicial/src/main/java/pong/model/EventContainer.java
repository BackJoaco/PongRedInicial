package pong.model;

import java.util.ArrayList;
import java.util.List;

/**
 * ESTRUCTURA INICIAL BASE PROVISTA.
 *
 * Limitaciones intencionales:
 * 1. NO ES GENÉRICA
 * 2. NO ES THREAD-SAFE
 *
 * Tarea: Reemplazar esta clase por una estructura genérica y thread-safe 'ColaEventos<T>'.
 */
public class EventContainer {
    private final List<Object> elements = new ArrayList<>();

    public void add(Object evento) {
        if (evento != null) {
            elements.add(evento);
        }
    }

    public Object next() {
        if (elements.isEmpty()) {
            return null;
        }
        return elements.remove(0);
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    public int size() {
        return elements.size();
    }
}