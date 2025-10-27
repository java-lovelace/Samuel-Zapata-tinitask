package com.crudzaso.tinytask.repository;

import com.crudzaso.tinytask.model.Todo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TodoRepositoryTest {

    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        // Creamos una instancia nueva para cada test
        todoRepository = new TodoRepository();
    }

    @Test
    void save_ShouldGenerateIncrementalAndUniqueIDs() {
        Todo todo1 = new Todo("Test 1");
        Todo todo2 = new Todo("Test 2");

        Todo saved1 = todoRepository.save(todo1);
        Todo saved2 = todoRepository.save(todo2);

        assertEquals(1L, saved1.getId());
        assertEquals(2L, saved2.getId());
        assertNotEquals(saved1.getId(), saved2.getId());
        assertEquals(2, todoRepository.findAll().size());
    }

    @Test
    void findById_ShouldReturnOptionalWithValue_WhenExists() {
        Todo savedTodo = todoRepository.save(new Todo("Find Me"));

        Optional<Todo> found = todoRepository.findById(savedTodo.getId());

        assertTrue(found.isPresent());
        assertEquals("Find Me", found.get().getTitle());
    }

    @Test
    void findById_ShouldReturnEmptyOptional_WhenNotExists() {
        Optional<Todo> found = todoRepository.findById(99L);

        assertTrue(found.isEmpty());
    }

    @Test
    void deleteById_ShouldRemoveElementAndReturnTrue_WhenExists() {
        Todo savedTodo = todoRepository.save(new Todo("Delete Me"));

        boolean deleted = todoRepository.deleteById(savedTodo.getId());

        assertTrue(deleted);
        assertEquals(0, todoRepository.findAll().size());
    }

    @Test
    void deleteById_ShouldReturnFalse_WhenNotExists() {
        boolean deleted = todoRepository.deleteById(99L);
        assertFalse(deleted);
    }
}