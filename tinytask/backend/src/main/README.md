# Crudzaso TinyTasks

Este proyecto es una microaplicación full-stack que implementa un gestor de tareas simple (Todo list) usando Spring Boot en el backend y HTML/JS nativo en el frontend.

## Requerimientos

- Java 21
- Apache Maven 3.6+
- Un navegador web
- Un servidor web estático para el frontend (como la extensión "Live Server" de VSCode)

## 1. Ejecutar el Backend (Spring Boot)

1.  Navega a la carpeta `backend/`:
    ```sh
    cd backend
    ```

2.  Compila y ejecuta la aplicación Spring Boot usando el wrapper de Maven:

    (En Mac/Linux)
    ```sh
    ./mvnw spring-boot:run
    ```

    (En Windows)
    ```sh
    ./mvnw.cmd spring-boot:run
    ```

3.  La API REST estará disponible en `http://localhost:8080`.

1. Esto abrirá tu navegador en `http://localhost:5500` (o un puerto similar).

2. La aplicación frontend se conectará automáticamente al backend en `http://localhost:8080` (CORS ya está configurado para `localhost:5500`).

## 3. Ejecutar las Pruebas (Backend)

Para verificar que la lógica de negocio y el repositorio funcionan correctamente (HU-05):

1.  Asegúrate de estar en la carpeta `backend/`.
2.  Ejecuta el comando de test de Maven:

    ```sh
    ./mvnw test
    ```

3.  Todos los tests deben pasar exitosamente.