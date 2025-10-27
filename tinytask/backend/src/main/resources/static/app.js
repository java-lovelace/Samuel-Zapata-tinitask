document.addEventListener('DOMContentLoaded', () => {

    const API_URL = 'http://localhost:8080/api/todos';

    // --- Selectores del DOM ---
    const taskList = document.getElementById('task-list');
    const taskForm = document.getElementById('task-form');
    const taskTitleInput = document.getElementById('task-title-input');
    const errorMessage = document.getElementById('error-message');

    /**
     * Muestra u oculta el mensaje de error de la API
     */
    const showApiError = (message) => {
        if (message) {
            errorMessage.textContent = message;
            errorMessage.classList.remove('d-none'); // d-none es "display: none" de Bootstrap
        } else {
            errorMessage.textContent = '';
            errorMessage.classList.add('d-none');
        }
    };

    /**
     * HU-01: Carga y renderiza todas las tareas
     */
    const fetchAndRenderTodos = async () => {
        try {
            const response = await fetch(API_URL);
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            const todos = await response.json();

            // Limpiamos la lista antes de renderizar
            taskList.innerHTML = '';

            if (todos.length === 0) {
                taskList.innerHTML = '<li class="list-group-item text-center text-muted">No tasks yet. Add one!</li>';
            } else {
                todos.forEach(todo => {
                    const taskElement = createTaskElement(todo);
                    taskList.appendChild(taskElement);
                });
            }
        } catch (error) {
            console.error('Failed to fetch todos:', error);
            showApiError('Failed to load tasks. Is the server running?');
        }
    };

    /**
     * Helper para crear el elemento <li> de una tarea
     */
    const createTaskElement = (todo) => {
        const li = document.createElement('li');
        li.className = `list-group-item d-flex justify-content-between align-items-center task-item ${todo.done ? 'done' : ''}`;
        li.dataset.id = todo.id;

        // Título (clicable para toggle)
        const titleSpan = document.createElement('span');
        titleSpan.className = 'task-title flex-grow-1 me-3';
        titleSpan.textContent = todo.title;
        titleSpan.dataset.action = 'toggle'; // Para el event listener

        // Contenedor de botones
        const buttonsDiv = document.createElement('div');

        // Botón Toggle (HU-03)
        const toggleButton = document.createElement('button');
        toggleButton.className = `btn btn-sm ${todo.done ? 'btn-outline-secondary' : 'btn-outline-success'} btn-toggle me-2`;
        toggleButton.textContent = todo.done ? 'Undo' : 'Done';
        toggleButton.dataset.action = 'toggle';

        // Botón Delete (HU-04)
        const deleteButton = document.createElement('button');
        deleteButton.className = 'btn btn-sm btn-outline-danger btn-delete';
        deleteButton.textContent = 'Delete';
        deleteButton.dataset.action = 'delete';

        buttonsDiv.appendChild(toggleButton);
        buttonsDiv.appendChild(deleteButton);

        li.appendChild(titleSpan);
        li.appendChild(buttonsDiv);

        return li;
    };

    /**
     * HU-02: Maneja el envío del formulario para crear una tarea
     */
    const handleCreateTask = async (event) => {
        event.preventDefault(); // Evita que la página recargue

        const title = taskTitleInput.value.trim();

        // Validación básica en el front (aunque el back ya la tiene)
        if (title.length < 3) {
            showApiError('Title must be at least 3 characters long.');
            return;
        }

        try {
            const response = await fetch(API_URL, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ title: title }),
            });

            if (response.status === 400) {
                // Error de validación del backend (HU-02 Criterio negativo)
                const errorData = await response.json();
                showApiError(errorData.error);
            } else if (!response.ok) {
                throw new Error('Failed to create task');
            } else {
                // Éxito
                showApiError(null); // Limpia errores previos
                taskTitleInput.value = ''; // Limpia el input
                await fetchAndRenderTodos(); // Recarga la lista
            }

        } catch (error) {
            console.error('Error creating task:', error);
            showApiError('Failed to create task. Check connection.');
        }
    };

    /**
     * Maneja clics en la lista de tareas (para Toggle y Delete)
     * Usamos delegación de eventos.
     */
    const handleTaskListClick = async (event) => {
        const target = event.target;
        const action = target.dataset.action;

        // Busca el <li> padre para obtener el ID
        const taskItem = target.closest('.task-item');
        if (!taskItem) return;

        const id = taskItem.dataset.id;

        if (action === 'toggle') {
            // HU-03: Alternar estado
            await toggleTask(id);
        } else if (action === 'delete') {
            // HU-04: Eliminar tarea
            await deleteTask(id);
        }
    };

    /**
     * Lógica de Toggle (HU-03)
     */
    const toggleTask = async (id) => {
        try {
            const response = await fetch(`${API_URL}/${id}/toggle`, {
                method: 'PUT',
            });

            if (response.status === 404) {
                showApiError('Task not found. It might have been deleted.');
            } else if (!response.ok) {
                throw new Error('Failed to toggle task');
            } else {
                await fetchAndRenderTodos(); // Recarga la lista
            }
        } catch (error) {
            console.error('Error toggling task:', error);
            showApiError('Failed to update task.');
        }
    };

    /**
     * Lógica de Delete (HU-04)
     */
    const deleteTask = async (id) => {
        // Opcional: Pedir confirmación
        // if (!confirm('Are you sure you want to delete this task?')) {
        //     return;
        // }

        try {
            const response = await fetch(`${API_URL}/${id}`, {
                method: 'DELETE',
            });

            if (response.status === 404) {
                showApiError('Task not found. It might have been deleted.');
            } else if (!response.ok) {
                throw new Error('Failed to delete task');
            } else {
                await fetchAndRenderTodos(); // Recarga la lista
            }
        } catch (error) {
            console.error('Error deleting task:', error);
            showApiError('Failed to delete task.');
        }
    };

    // --- Inicialización ---

    // Asignar listeners
    taskForm.addEventListener('submit', handleCreateTask);
    taskList.addEventListener('click', handleTaskListClick);

    // Carga inicial de tareas
    fetchAndRenderTodos();
});