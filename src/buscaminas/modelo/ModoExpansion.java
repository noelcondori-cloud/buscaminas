package buscaminas.modelo;

/**
 * Algoritmo usado para descubrir automáticamente las casillas vecinas
 * cuando se revela una casilla sin minas alrededor.
 */
public enum ModoExpansion {
    /** Búsqueda en profundidad recursiva (DFS). */
    RECURSIVO("Recursivo (DFS)"),
    /** Búsqueda en anchura iterativa usando una Cola (BFS). */
    COLA("Iterativo con Cola (BFS)");

    private final String descripcion;

    ModoExpansion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
