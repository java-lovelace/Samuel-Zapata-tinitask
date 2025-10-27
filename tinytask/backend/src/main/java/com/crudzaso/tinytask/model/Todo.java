package com.crudzaso.tinytask.model;

public class Todo {

        private long id;
        private String title;
        private boolean done;

        // Constructor para la creación (el ID se asignará en el repositorio)
        public Todo(String title) {
            this.title = title;
            this.done = false;
        }

        // Constructor completo (usado por el repositorio)
        public Todo(long id, String title, boolean done) {
            this.id = id;
            this.title = title;
            this.done = done;
        }

        // Getters
        public long getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }


        public boolean isDone() {
            return done;
        }

        // Setters (solo los necesarios)
        public void setDone(boolean done) {
            this.done = done;
        }

        // Setter para el ID (usado por el repositorio)
        public void setId(long id) {
            this.id = id;
        }
}
