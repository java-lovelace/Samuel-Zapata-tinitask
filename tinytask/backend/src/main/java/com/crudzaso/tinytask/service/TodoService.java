package com.crudzaso.tinytask.service;

import com.crudzaso.tinytask.model.Todo;
import com.crudzaso.tinytask.repository.TodoRepository;
import com.crudzaso.tinytask.exceptions.TodoNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    /**
     * Crea una nueva tarea. La validación del título (largo >= 3)
     * se maneja en el Controller/DTO, aquí solo creamos.
     */
    public Todo createTodo(String title) {
        Todo newTodo = new Todo(title);
        return todoRepository.save(newTodo);
    }

    /**
     * Alterna el estado 'done' de una tarea.
     */
    public Todo toggleTodoStatus(long id) {
        // Busca la tarea. Si no existe, lanza la excepción.
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException("Todo item with id " + id + " not found"));

        // Modifica el estado (lógica de negocio)
        todo.setDone(!todo.isDone());

        // Nota: Como es en memoria, el 'todo' del repositorio ya está modificado.
        // Solo lo devolvemos. En una DB real, aquí habría un 'repository.save(todo)'.
        return todo;
    }

    /**
     * Elimina una tarea.
     */
    public void deleteTodo(long id) {
        boolean deleted = todoRepository.deleteById(id);
        if (!deleted) {
            // Si no se borró, es porque no existía.
            throw new TodoNotFoundException("Todo item with id " + id + " not found");
        }
    }
}