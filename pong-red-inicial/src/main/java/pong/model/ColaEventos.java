package pong.model;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class ColaEventos<T> {
    private final Queue<T> cola;

    public ColaEventos() {
        cola = new LinkedList<>();
    }

    public synchronized void agregar(T evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento no puede ser nulo");
        }
        cola.offer(evento);
        notifyAll();
    }
    public synchronized T obtener() throws InterruptedException {
        while (cola.isEmpty()) {
            wait();
        }
        return cola.poll();
    }

    public synchronized T esperarYObtener() throws InterruptedException {
        while (cola.isEmpty()) {
            wait();
        }
        return cola.poll();
    }

    public synchronized List<T> obtenerTodos() {
        List<T> todos = new LinkedList<>(cola);
        cola.clear();
        return todos;
    }

    public synchronized T verSiguiente() {
        return cola.peek();
    }

    public synchronized boolean estaVacia() {
        return cola.isEmpty();
    }

    public synchronized int tamanio() {
        return cola.size();
    }
}
