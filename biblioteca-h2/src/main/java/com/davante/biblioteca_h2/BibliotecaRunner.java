package com.davante.biblioteca_h2;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BibliotecaRunner implements CommandLineRunner {
    private final JdbcTemplate jdbcTemplate;

    public BibliotecaRunner(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }
    private final RowMapper<Libro> libroMapper = (rs, rowNum) -> new Libro(
            rs.getInt("id"),
            rs.getString("titulo"),
            rs.getString("autor"),
            rs.getInt("anio"),
            rs.getBoolean("prestado"));
    @Override
    public void run(String... args) {
        System.out.println("=== Biblioteca (H2)");
        System.out.println("--- Todos los libros ---");
        List<Libro> libros = jdbcTemplate.query("SELECT * FROM libro ORDER BY id", libroMapper);
        for (Libro l : libros) {
            mostrar(l);


        }
        jdbcTemplate.update("INSERT INTO libro (titulo, autor, anio, prestado) VALUES (?, ?, ?, ?)","El nombre del viento", "Patrick Rothfuss", 2007, false);
    System.out.println("Libro añadido: El nombre del viento");

    prestar(1);
    prestar(99);

    System.out.println("--- Libros de Gabriel García Márquez ---");
    List<Libro> gabriel=jdbcTemplate.query(
            "SELECT * FROM libro WHERE autor = ? ORDER BY id",libroMapper,"Gabriel García Márquez"
    );

    for(Libro l:gabriel){
        mostrar(l);

        int TotalLibros=jdbcTemplate.queryForObject("SELECT COUNT(*) FROM libro", Integer.class);
        int Prestados=jdbcTemplate.queryForObject("SELECT COUNT(*) FROM libro WHERE prestado = ?", Integer.class,false);

        System.out.println("Total de libros: " + TotalLibros + " · Prestados: " + Prestados);

    }

    }
        private void mostrar(Libro l) {
            String estado = l.prestado() ? "PRESTADO" : "DISPONIBLE";
            System.out.println(l.id() + " - " + l.titulo() + " (" + l.autor() + ", " + l.anio() + ") [" + estado + "]");
        }

        public void prestar(int id) {
            int filas = jdbcTemplate.update("UPDATE libro SET prestado= TRUE WHERE id = ?", id);
            if (filas>0) {
                System.out.println("Libro " + id + " prestado");
            } else {
                System.err.println("No existe ningún libro con id " + id);
            }
        }
    }

