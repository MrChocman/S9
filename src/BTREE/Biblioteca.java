package BTREE;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Biblioteca {
    private BTree<Libro> arbolLibros;

    public Biblioteca() {
        this.arbolLibros = null; 
    }

    public void cargarDesdeArchivo(String rutaArchivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea = br.readLine();
            if (linea == null) {
                System.out.println("El archivo está vacío.");
                return;
            }
            
            int orden = Integer.parseInt(linea.trim());
            arbolLibros = new BTree<>(orden);
            System.out.println("Árbol B inicializado con orden: " + orden);

            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(",");
                if (partes.length == 4) {
                    String isbn = partes[0].trim();
                    String titulo = partes[1].trim();
                    String autor = partes[2].trim();
                    int anio = Integer.parseInt(partes[3].trim());

                    Libro nuevoLibro = new Libro(isbn, titulo, autor, anio);

                    // Utilizamos 'contains' para buscar silenciosamente
                    if (!arbolLibros.contains(nuevoLibro)) {
                        arbolLibros.insert(nuevoLibro);
                    } else {
                        System.out.println("Advertencia: ISBN duplicado omitido -> " + isbn);
                    }
                }
            }
            System.out.println("Archivo cargado y Árbol B construido exitosamente.");

        } catch (IOException e) {
            System.err.println("Error al acceder al archivo: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Error de formato numérico en el archivo.");
        }
    }

    public void agregarLibro(Libro libro) {
        if (arbolLibros == null) {
            System.out.println("El árbol no ha sido inicializado. Cargue el archivo primero.");
            return;
        }
        if (!arbolLibros.contains(libro)) {
            arbolLibros.insert(libro);
            System.out.println("Libro agregado exitosamente.");
        } else {
            System.out.println("El libro con ISBN " + libro.getIsbn() + " ya existe.");
        }
    }

    public void buscarLibro(String isbn) {
        if (arbolLibros == null) return;
        
        Libro libroBuscado = new Libro(isbn, "", "", 0);
        
        System.out.println("\nBuscando libro con ISBN: " + isbn);
        boolean encontrado = arbolLibros.searchPath(libroBuscado); 
        
        if (!encontrado) {
            System.out.println("El libro no se encuentra en la biblioteca.");
        }
    }

    public void eliminarLibro(String isbn) {
        if (arbolLibros != null) {
            Libro dummy = new Libro(isbn, "", "", 0);
            arbolLibros.remove(dummy); 
            System.out.println("Comando de eliminación ejecutado para ISBN: " + isbn);
        }
    }

    public void mostrarLibrosOrdenados() {
        if (arbolLibros != null) {
            System.out.println("\n--- Catálogo de Libros (Ordenado por ISBN) ---");
            arbolLibros.inOrder(); 
        }
    }

    public void mostrarAltura() {
        if (arbolLibros != null) {
            System.out.println("\nAltura actual del Árbol B: " + arbolLibros.getHeight());
        }
    }

    public void mostrarCantidad() {
        if (arbolLibros != null) {
            System.out.println("\nCantidad total de libros almacenados: " + arbolLibros.getSize());
        }
    }
}