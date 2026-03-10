package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.ConsumoAPI;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/?search=";
    private final Scanner scanner = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("""
                    
                    ========================================
                         LITERALURA - CATÁLOGO DE LIBROS
                    ========================================
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    0 - Salir
                    ----------------------------------------
                    Elige una opción:\s""");

            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Opción inválida. Ingresa un número.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("\n ¡Hasta luego!");
                default -> System.out.println("⚠️  Opción no válida. Intenta de nuevo.");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.print("\nIngresa el título del libro a buscar: ");
        String tituloBuscado = scanner.nextLine().trim();

        if (tituloBuscado.isBlank()) {
            System.out.println("⚠️  El título no puede estar vacío.");
            return;
        }

        String url = URL_BASE + tituloBuscado.replace(" ", "+");
        DatosRespuestaAPI respuesta = consumoAPI.obtenerDatos(url, DatosRespuestaAPI.class);

        if (respuesta.resultados().isEmpty()) {
            System.out.println("\n❌ Libro no encontrado.");
            return;
        }

        DatosLibro datosLibro = respuesta.resultados().get(0);

        Optional<Libro> libroExistente = libroRepository.findByTituloIgnoreCase(datosLibro.titulo());
        if (libroExistente.isPresent()) {
            System.out.println("\n⚠️  El libro ya está registrado en la base de datos:");
            System.out.println(libroExistente.get());
            return;
        }

        DatosAutor datosAutor = datosLibro.autores().isEmpty() ? null : datosLibro.autores().get(0);
        Autor autor;

        if (datosAutor == null) {
            autor = autorRepository.findByNombre("Desconocido")
                    .orElseGet(() -> autorRepository.save(new Autor(new DatosAutor("Desconocido", null, null))));
        } else {
            autor = autorRepository.findByNombre(datosAutor.nombre())
                    .orElseGet(() -> autorRepository.save(new Autor(datosAutor)));
        }

        Libro libro = new Libro(datosLibro, autor);
        libroRepository.save(libro);

        System.out.println("\n✅ Libro registrado exitosamente:");
        System.out.println(libro);
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAllByOrderByTituloAsc();

        if (libros.isEmpty()) {
            System.out.println("\n No hay libros registrados aún.");
            return;
        }

        System.out.println("\n===== LIBROS REGISTRADOS =====");
        libros.forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("\n No hay autores registrados aún.");
            return;
        }

        System.out.println("\n===== AUTORES REGISTRADOS =====");
        autores.stream()
                .sorted((a, b) -> {
                    String primerLibroA = a.getLibros().stream().map(Libro::getTitulo).sorted().findFirst().orElse("");
                    String primerLibroB = b.getLibros().stream().map(Libro::getTitulo).sorted().findFirst().orElse("");
                    return primerLibroA.compareToIgnoreCase(primerLibroB);
                })
                .forEach(System.out::println);
    }

    private void listarAutoresVivosEnAnio() {
        System.out.print("\nIngresa el año: ");
        int anio;

        try {
            anio = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("⚠️  Año inválido. Ingresa solo números.");
            return;
        }

        List<Autor> autores = autorRepository.findAutoresVivosEnAnio(anio);

        if (autores.isEmpty()) {
            System.out.println("\n No se encontraron autores vivos en el año " + anio + ".");
            return;
        }

        System.out.println("\n===== AUTORES VIVOS EN " + anio + " =====");
        autores.forEach(System.out::println);
    }

    private void listarLibrosPorIdioma() {
        List<Libro> todosLosLibros = libroRepository.findAll();

        if (todosLosLibros.isEmpty()) {
            System.out.println("\n No hay libros registrados aún.");
            return;
        }

        List<String> idiomas = todosLosLibros.stream()
                .map(Libro::getIdioma)
                .distinct()
                .sorted()
                .toList();

        System.out.println("\n===== IDIOMAS DISPONIBLES =====");
        for (int i = 0; i < idiomas.size(); i++) {
            System.out.printf("[%d] %s%n", i + 1, idiomas.get(i));
        }

        System.out.print("\nElige el número del idioma: ");
        int opcion;

        try {
            opcion = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("⚠️  Opción inválida.");
            return;
        }

        if (opcion < 1 || opcion > idiomas.size()) {
            System.out.println("⚠️  Opción fuera de rango.");
            return;
        }

        String idiomaElegido = idiomas.get(opcion - 1);
        List<Libro> librosPorIdioma = libroRepository.findByIdiomaIgnoreCase(idiomaElegido);

        System.out.println("\n===== LIBROS EN IDIOMA: " + idiomaElegido.toUpperCase() + " =====");
        librosPorIdioma.forEach(System.out::println);
    }
}
