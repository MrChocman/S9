package BTREE;

import java.util.ArrayList;

public class BNode<E extends Comparable<E>> {
    protected ArrayList<E> keys;
    protected ArrayList<BNode<E>> childs;
    protected int count; // Número actual de claves en el nodo

    // Constructor
    public BNode(int n) {
        this.keys = new ArrayList<>(n);
        this.childs = new ArrayList<>(n + 1); // Capacidad para un hijo extra durante el split
        this.count = 0;
        
        // Inicializamos con nulos
        for (int i = 0; i < n; i++) {
            this.keys.add(null);
            this.childs.add(null);
        }
        // El espacio extra para el hijo
        this.childs.add(null);
    }

    // Verifica si el nodo actual está lleno
    public boolean nodeFull(int maxKeys) {
        return this.count >= maxKeys;
    }

    // Verifica si el nodo actual está vacío
    public boolean nodeEmpty() {
        return this.count == 0;
    }

    // Busca una clave en el nodo actual
    public boolean searchNode(E key, int[] pos) {
        int i = 0;
        
        while (i < this.count && key.compareTo(this.keys.get(i)) > 0) {
            i++;
        }
        
        pos[0] = i;
        
        if (i < this.count && key.compareTo(this.keys.get(i)) == 0) {
            return true;
        }
        
        return false;
    }

    @Override
    public String toString() {
        if (this.count == 0) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < this.count; i++) {
            sb.append(this.keys.get(i));
            if (i < this.count - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}