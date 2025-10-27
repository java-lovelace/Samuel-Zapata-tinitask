package com.crudzaso.tinytask.repository;

import com.crudzaso.tinytask.model.Todo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class TodoRepository {

    // Usamos ConcurrentHashMap para seguridad en hilos
    private final Map<Long, Todo> todoStore = new ConcurrentHashMap<>();

    // Usamos AtomicLong para IDs únicos y autoincrementales
    private final AtomicLong idCounter = new AtomicLong();

    /**
     * Devuelve todas las tareas.
     */
    public List<Todo> findAll() {
        return todoStore.values().stream()
                .collect(Collectors.toList());
    }

    /**
     * Busca una tarea por su ID.
     */
    public Optional<Todo> findById(long id) {
        // Optional.ofNullable maneja el caso de que todoStore.get(id) sea null
        return Optional.ofNullable(todoStore.get(id));
    }

    /**
     * Guarda una nueva tarea. Asigna un ID nuevo.
     */
    public Todo save(Todo todo) {
        // Genera el ID
        long newId = idCounter.incrementAndGet();

        // Asigna el ID al objeto
        todo.setId(newId);

        // Lo guarda en el mapa
        todoStore.put(newId, todo);
        return todo;
    }

    /**
     * Elimina una tarea por su ID.
     * Devuelve true si la encontró y eliminó, false si no existía.
     */
    public boolean deleteById(long id) {
        // remove(key) devuelve el objeto eliminado o null si no existía
        return todoStore.remove(id) != null;
    }

    /**
     * Limpia el repositorio (usado para pruebas)
     */
    public void clear() {
        todoStore.clear();
        idCounter.set(0);
    }
}