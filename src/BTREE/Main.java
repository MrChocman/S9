package BTREE;

public class Main {
    public static void main(String[] args) {
        System.out.println("Iniciando Sistema de Biblioteca Digital...\n");
        
        Biblioteca miBiblioteca = new Biblioteca();

        // 2. Ruta del archivo
        miBiblioteca.cargarDesdeArchivo("D://Java2026//S9//src//BTREE//biblioteca.txt");

        // 3. Mostramos todos los libros para verificar
        miBiblioteca.mostrarLibrosOrdenados();

        // 4. Estadísticas del árbol
        miBiblioteca.mostrarCantidad();
        miBiblioteca.mostrarAltura();

        // 5. Búsqueda de un libro existente 
        miBiblioteca.buscarLibro("9780132350884");

        // 6. Probamos buscar un libro que no existe
        miBiblioteca.buscarLibro("9780000000000");

        // 7. Agregamos un libro nuevo manualmente
        System.out.println("\n--- Agregando un libro nuevo ---");
        Libro nuevoLibro = new Libro("9780135957059", "The Pragmatic Programmer", "David Thomas", 2019);
        miBiblioteca.agregarLibro(nuevoLibro);

        // 8. Intentamos agregar un duplicado para probar la validación
        System.out.println("\n--- Intentando agregar un duplicado ---");
        miBiblioteca.agregarLibro(nuevoLibro);

        // 9. Eliminamos un libro 
        System.out.println("\n--- Eliminando un libro ---");
        miBiblioteca.eliminarLibro("9780596009205");

        // 10. Catálogo final
        miBiblioteca.mostrarLibrosOrdenados();
        miBiblioteca.mostrarCantidad();
    }
}