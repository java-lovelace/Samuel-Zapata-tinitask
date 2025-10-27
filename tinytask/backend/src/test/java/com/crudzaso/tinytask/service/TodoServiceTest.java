package com.crudzaso.tinytask.service;

import com.crudzaso.tinytask.model.Todo;
import com.crudzaso.tinytask.repository.TodoRepository;
import com.crudzaso.tinytask.exceptions.TodoNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks // Crea una instancia de TodoService e inyecta los @Mock
    private TodoService todoService;

    // Caso de prueba: Service (Crear tarea) - Escenario positivo
    @Test
    void createTodo_ValidTitle_CreatesTaskWithDoneFalse() {
        // Arrange
        String title = "Learn Mockito";
        Todo todoToSave = new Todo(title);
        // Simulamos que el repo le asigna ID 1
        Todo savedTodo = new Todo(1L, title, false);

        // Cuando el repo llame a save(CUALQUIER COSA)...
        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        // Act
        Todo result = todoService.createTodo(title);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(title, result.getTitle());
        assertFalse(result.isDone());

        // Verificamos que el método save del repo fue llamado 1 vez
        verify(todoRepository, times(1)).save(any(Todo.class));
    }

    // Caso de prueba: Service (Alternar estado) - Escenario positivo
    @Test
    void toggleTodoStatus_ExistingId_TogglesDoneState() {
        // Arrange
        long id = 1L;
        Todo existingTodo = new Todo(id, "Test Toggle", false);
        // Simulamos que el repo lo encuentra
        when(todoRepository.findById(id)).thenReturn(Optional.of(existingTodo));

        // Act
        Todo result = todoService.toggleTodoStatus(id);

        // Assert
        assertTrue(result.isDone()); // Debe cambiar de false a true

        // Act (toggle again)
        result = todoService.toggleTodoStatus(id);

        // Assert
        assertFalse(result.isDone()); // Debe cambiar de true a false
    }

    // Caso de prueba: Service (Alternar estado) - Escenario negativo
    @Test
    void toggleTodoStatus_NonExistingId_ThrowsTodoNotFoundException() {
        // Arrange
        long id = 99L;
        // Simulamos que el repo NO lo encuentra
        when(todoRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        // Verificamos que se lanza la excepción correcta
        assertThrows(TodoNotFoundException.class, () -> {
            todoService.toggleTodoStatus(id);
        });
    }

    // Caso de prueba: Service (Eliminar tarea) - Escenario positivo
    @Test
    void deleteTodo_ExistingId_CallsRepositoryDelete() {
        // Arrange
        long id = 1L;
        // Simulamos que el delete del repo fue exitoso
        when(todoRepository.deleteById(id)).thenReturn(true);

        // Act
        // deleteTodo devuelve void, solo verificamos que no lance excepción
        assertDoesNotThrow(() -> {
            todoService.deleteTodo(id);
        });

        // Assert
        // Verificamos que el método deleteById fue llamado
        verify(todoRepository, times(1)).deleteById(id);
    }

    // Caso de prueba: Service (Eliminar tarea) - Escenario negativo
    @Test
    void deleteTodo_NonExistingId_ThrowsTodoNotFoundException() {
        // Arrange
        long id = 99L;
        // Simulamos que el delete del repo falló (no encontró el ID)
        when(todoRepository.deleteById(id)).thenReturn(false);

        // Act & Assert
        assertThrows(TodoNotFoundException.class, () -> {
            todoService.deleteTodo(id);
        });
    }
}