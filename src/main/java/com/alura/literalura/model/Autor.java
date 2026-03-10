package com.alura.literalura.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "autores")
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String nombre;

    private Integer anioNacimiento;
    private Integer anioFallecimiento;

    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Libro> libros = new ArrayList<>();

    public Autor() {}

    public Autor(DatosAutor datosAutor) {
        this.nombre = datosAutor.nombre();
        this.anioNacimiento = datosAutor.anioNacimiento();
        this.anioFallecimiento = datosAutor.anioFallecimiento();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Integer getAnioNacimiento() { return anioNacimiento; }
    public Integer getAnioFallecimiento() { return anioFallecimiento; }
    public List<Libro> getLibros() { return libros; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setAnioNacimiento(Integer anioNacimiento) { this.anioNacimiento = anioNacimiento; }
    public void setAnioFallecimiento(Integer anioFallecimiento) { this.anioFallecimiento = anioFallecimiento; }
    public void setLibros(List<Libro> libros) { this.libros = libros; }

    @Override
    public String toString() {
        List<String> titulosLibros = libros.stream()
                .map(Libro::getTitulo)
                .sorted()
                .toList();

        return "\n----- AUTOR -----" +
                "\nNombre: " + nombre +
                "\nAño de nacimiento: " + (anioNacimiento != null ? anioNacimiento : "Desconocido") +
                "\nAño de fallecimiento: " + (anioFallecimiento != null ? anioFallecimiento : "Aún vivo") +
                "\nLibros: " + titulosLibros +
                "\n-----------------";
    }
}
