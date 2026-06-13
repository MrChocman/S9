package BTREE;

public class BTree<E extends Comparable<E>> {

    public BNode<E> root;
    protected int orden;
    protected boolean up;
    protected BNode<E> nododes;

    public BTree(int orden) {
        this.orden = orden;
        this.root = null;
        this.up = false;
    }

    public boolean isEmpty() {
        return this.root == null;
    }

    public void insert(E clave) {
        up = false;
        E mediana = push(this.root, clave); 
        
        if (up) {
            BNode<E> puntnew = new BNode<E>(this.orden); 
            puntnew.count = 1;                           
            puntnew.keys.set(0, mediana);                
            puntnew.childs.set(0, this.root);            
            puntnew.childs.set(1, nododes);              
            this.root = puntnew;                         
        }
    }

    private E push(BNode<E> actual, E clave) {
        int[] pos = new int[1];

        if (actual == null) {
            up = true;         
            nododes = null;    
            return clave;
        }
        
        if (actual.searchNode(clave, pos)) {
            System.out.println("Duplicado"); 
            up = false;                      
            return null;
        }
        
        E mediana = push(actual.childs.get(pos[0]), clave);
        
        if (up) {
            if (actual.nodeFull(this.orden - 1))
                mediana = dividedNode(actual, mediana, pos[0]);
            else {
                up = false; 
                putNode(actual, mediana, nododes, pos[0]);
            }
        }
        return mediana; 
    }

    private void putNode(BNode<E> actual, E clave, BNode<E> desder, int pos) {
        for (int i = actual.count - 1; i >= pos; i--) {
            actual.keys.set(i + 1, actual.keys.get(i));
            actual.childs.set(i + 2, actual.childs.get(i + 1));
        }
        actual.keys.set(pos, clave);          
        actual.childs.set(pos + 1, desder);    
        actual.count++;                        
    }

    
    private E dividedNode(BNode<E> actual, E clave, int pos) {
        BNode<E> desder = nododes; 
        
        int posmed = (pos <= this.orden / 2) ? this.orden / 2 : this.orden / 2 + 1;
        nododes = new BNode<E>(this.orden); 
        
        for (int i = posmed; i < this.orden - 1; i++) {
            nododes.keys.set(i - posmed, actual.keys.get(i));
            nododes.childs.set(i - posmed + 1, actual.childs.get(i + 1));
        }
        nododes.count = (this.orden - 1) - posmed; 
        actual.count = posmed;                      
        
        if (pos <= this.orden / 2)
            putNode(actual, clave, desder, pos);
        else
            putNode(nododes, clave, desder, pos - posmed);
        
        // Restamos 1 porque los índices empiezan en 0
        E media = actual.keys.get(actual.count - 1);
        nododes.childs.set(0, actual.childs.get(actual.count)); 
        
        // Limpiamos los punteros fantasmas
        actual.keys.set(actual.count - 1, null);
        actual.childs.set(actual.count, null);
        
        actual.count--; 
        
        return media; 
    }

    
    public boolean contains(E cl) {
        if (isEmpty()) return false;
        BNode<E> current = this.root; 
        int[] pos = new int[1];
        
        while (current != null) {
            if (current.searchNode(cl, pos)) return true;
            if (current.childs.get(pos[0]) == null) break;
            current = current.childs.get(pos[0]);
        }
        return false;
    }

    public boolean search(E cl) {
        if (isEmpty()) {
            System.out.println("El árbol está vacío.");
            return false;
        }
        BNode<E> current = this.root; 
        int[] pos = new int[1];
        
        while (current != null) {
            if (current.searchNode(cl, pos)) {
                return true;
            }
            if (current.childs.get(pos[0]) == null) break;
            
            current = current.childs.get(pos[0]);
        }
        System.out.println("Clave no encontrada en el árbol B.");
        return false;
    }

    public void searchRange(E min, E max) {
        if (isEmpty()) {
            System.out.println("El arbol esta vacio");
            return;
        }
        System.out.print("Rango [" + min + ", " + max + "]: ");
        pSearchRange(this.root, min, max); 
        System.out.println();
    }

    private void pSearchRange(BNode<E> current, E min, E max) {
        if (current == null) return;
        int i = 0;
        while (i < current.count && current.keys.get(i).compareTo(min) < 0) i++;
        while (i < current.count) {
            E currentKey = current.keys.get(i);
            if (currentKey.compareTo(max) > 0) {
                pSearchRange(current.childs.get(i), min, max);
                return; 
            }
            pSearchRange(current.childs.get(i), min, max); 
            System.out.print(currentKey + " ");            
            i++;
        }
        pSearchRange(current.childs.get(i), min, max);
    }

    public boolean remove(E cl) {
        if (isEmpty()) {
            System.out.println("El arbol esta vacio, no se puede eliminar.");
            return false;
        }
        boolean res = delete(this.root, cl); 
        if (this.root != null && this.root.count == 0)
            this.root = this.root.childs.get(0); 
        return res;
    }

    private boolean delete(BNode<E> node, E key) {
        int[] pos = new int[1];
        boolean found = node.searchNode(key, pos); 
        
        if (found) {
            if (node.childs.get(pos[0]) == null) {
                removeKey(node, pos[0]); 
            } else {
                E pred = getPredecessor(node, pos[0]); 
                node.keys.set(pos[0], pred);           
                delete(node.childs.get(pos[0]), pred); 
                fixUnderflow(node, pos[0]);            
            }
            return true;
        } else {
            if (node.childs.get(pos[0]) == null) {
                System.out.println("Clave no encontrada para borrar.");
                return false; 
            }
            boolean result = delete(node.childs.get(pos[0]), key); 
            if (result) fixUnderflow(node, pos[0]); 
            return result;
        }
    }

    private int minKeys() {
        return (this.orden - 1) / 2;
    }

    private void fixUnderflow(BNode<E> parent, int childIndex) {
        BNode<E> child = parent.childs.get(childIndex);
        if (child == null || child.count >= minKeys()) return;
        
        int leftIndex = childIndex - 1;
        int rightIndex = childIndex + 1;
        BNode<E> leftSibling = (leftIndex >= 0) ? parent.childs.get(leftIndex) : null;
        BNode<E> rightSibling = (rightIndex <= parent.count) ? parent.childs.get(rightIndex) : null;
        
        if (leftSibling != null && leftSibling.count > minKeys())
            redistributeFromLeft(parent, childIndex, leftSibling, child);
        else if (rightSibling != null && rightSibling.count > minKeys())
            redistributeFromRight(parent, childIndex, child, rightSibling);
        else if (leftSibling != null)
            merge(parent, leftIndex, leftSibling, child);
        else
            merge(parent, childIndex, child, rightSibling);
    }

    private void redistributeFromLeft(BNode<E> parent, int childIndex,BNode<E> leftSibling, BNode<E> child) {
        for (int i = child.count; i > 0; i--) {
            child.keys.set(i, child.keys.get(i - 1));
        }
        for (int i = child.count; i >= 1; i--) {
            child.childs.set(i + 1, child.childs.get(i));
        }
        child.childs.set(1, child.childs.get(0));
        
        child.keys.set(0, parent.keys.get(childIndex - 1));
        child.childs.set(0, leftSibling.childs.get(leftSibling.count));
        child.count++;
        
        parent.keys.set(childIndex - 1, leftSibling.keys.get(leftSibling.count - 1));
        leftSibling.keys.set(leftSibling.count - 1, null);
        leftSibling.childs.set(leftSibling.count, null);
        leftSibling.count--;
    }

    private void redistributeFromRight(BNode<E> parent, int childIndex, BNode<E> child, BNode<E> rightSibling) {
        child.keys.set(child.count, parent.keys.get(childIndex));
        child.childs.set(child.count + 1, rightSibling.childs.get(0));
        child.count++;
        
        parent.keys.set(childIndex, rightSibling.keys.get(0));
        
        for (int i = 0; i < rightSibling.count - 1; i++) {
            rightSibling.keys.set(i, rightSibling.keys.get(i + 1));
            rightSibling.childs.set(i, rightSibling.childs.get(i + 1));
        }
        rightSibling.childs.set(rightSibling.count - 1, rightSibling.childs.get(rightSibling.count));
        rightSibling.keys.set(rightSibling.count - 1, null);
        rightSibling.childs.set(rightSibling.count, null);
        rightSibling.count--;
    }

    private void merge(BNode<E> parent, int leftIndex,BNode<E> leftChild, BNode<E> rightChild) {
        leftChild.keys.set(leftChild.count, parent.keys.get(leftIndex));
        leftChild.childs.set(leftChild.count, rightChild.childs.get(0));
        leftChild.count++;
        
        for (int i = 0; i < rightChild.count; i++) {
            leftChild.keys.set(leftChild.count, rightChild.keys.get(i));
            leftChild.childs.set(leftChild.count + 1, rightChild.childs.get(i + 1));
            leftChild.count++;
        }
        
        for (int i = leftIndex; i < parent.count - 1; i++) {
            parent.keys.set(i, parent.keys.get(i + 1));
            parent.childs.set(i + 1, parent.childs.get(i + 2));
        }
        parent.keys.set(parent.count - 1, null);
        parent.childs.set(parent.count, null);
        parent.count--; 
    }

    private void removeKey(BNode<E> node, int index) {
        for (int i = index; i < node.count - 1; i++) {
            node.keys.set(i, node.keys.get(i + 1));
            node.childs.set(i + 1, node.childs.get(i + 2));
        }
        node.keys.set(node.count - 1, null);
        node.childs.set(node.count, null);
        node.count--;
    }

    private E getPredecessor(BNode<E> node, int pos) {
        BNode<E> current = node.childs.get(pos); 
        while (current.childs.get(current.count) != null)
            current = current.childs.get(current.count); 
        return current.keys.get(current.count - 1); 
    }

    public int getHeight() {
        return getHeightHelper(this.root);
    }

    private int getHeightHelper(BNode<E> node) {
        if (node == null) return 0;
        if (node.childs.get(0) == null) return 1;
        return 1 + getHeightHelper(node.childs.get(0));
    }

    // --- MÉTODOS PARA LA BIBLIOTECA ---

    public void inOrder() {
        if (isEmpty()) {
            System.out.println("El árbol está vacío.");
        } else {
            inOrderHelper(this.root);
        }
    }

    private void inOrderHelper(BNode<E> node) {
        if (node == null) return;
        int i;
        for (i = 0; i < node.count; i++) {
            inOrderHelper(node.childs.get(i));
            if (node.keys.get(i) != null) {
                System.out.println(node.keys.get(i).toString());
            }
        }
        inOrderHelper(node.childs.get(i));
    }

    public int getSize() {
        return getSizeHelper(this.root);
    }

    private int getSizeHelper(BNode<E> node) {
        if (node == null) return 0;
        int total = node.count;
        for (int i = 0; i <= node.count; i++) {
            total += getSizeHelper(node.childs.get(i));
        }
        return total;
    }

    public boolean searchPath(E cl) {
        if (isEmpty()) return false;
        
        BNode<E> current = this.root;
        int[] pos = new int[1];
        System.out.print("Camino recorrido (Nodos visitados): ");
        
        while (current != null) {
            System.out.print(current.toString() + " -> ");
            if (current.searchNode(cl, pos)) {
                System.out.println("¡Libro Encontrado!");
                return true;
            }
            current = current.childs.get(pos[0]);
        }
        System.out.println("Fin del camino. Libro no encontrado.");
        return false;
    }
}