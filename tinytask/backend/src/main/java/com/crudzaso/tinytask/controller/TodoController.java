package com.crudzaso.tinytask.controller;

import com.crudzaso.tinytask.model.Todo;
import com.crudzaso.tinytask.service.TodoService;
import com.crudzaso.tinytask.exceptions.TodoNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    // HU-01: GET /api/todos
    @GetMapping
    public List<Todo> getAllTodos() {
        return todoService.getAllTodos();
    }

    // DTO para la solicitud de creación (HU-02)
    // Usamos 'record' aquí porque es perfecto para un DTO inmutable.
    public record CreateTodoRequest(
            @NotBlank(message = "Title is required")
            @Size(min = 3, message = "Title must be at least 3 characters long")
            String title
    ) {}

    // HU-02: POST /api/todos
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Todo createTodo(@Valid @RequestBody CreateTodoRequest request) {
        return todoService.createTodo(request.title());
    }

    // HU-03: PUT /api/todos/{id}/toggle
    @PutMapping("/{id}/toggle")
    public Todo toggleTodo(@PathVariable long id) {
        return todoService.toggleTodoStatus(id);
    }

    // HU-04: DELETE /api/todos/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTodo(@PathVariable long id) {
        todoService.deleteTodo(id);
    }

    // ---- Manejo de Errores ----

    // DTO para la respuesta de error
    public record ErrorResponse(String error) {}

    // Maneja errores 404 (Not Found)
    @ExceptionHandler(TodoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(TodoNotFoundException ex) {
        // Requerimiento: { "error": "Not found" }
        // Podríamos usar ex.getMessage() si quisiéramos ser más específicos.
        return new ErrorResponse("Not found");
    }

    // Maneja errores 400 (Bad Request) por validación (HU-02)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationErrors(MethodArgumentNotValidException ex) {
        // Tomamos el primer error de validación
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        // Requerimiento: { "error": "Title is required" }
        return new ErrorResponse(errorMessage);
    }
}