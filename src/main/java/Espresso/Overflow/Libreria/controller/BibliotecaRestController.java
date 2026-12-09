package Espresso.Overflow.Libreria.controller;

import Espresso.Overflow.Libreria.model.Libro;
import Espresso.Overflow.Libreria.model.Prestamo;
import Espresso.Overflow.Libreria.model.Usuario;
import Espresso.Overflow.Libreria.repository.LibroRepository;
import Espresso.Overflow.Libreria.repository.PrestamoRepository;
import Espresso.Overflow.Libreria.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "2. Biblioteca REST API", description = "Endpoints públicos y securizados de Espresso Library")
public class BibliotecaRestController {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;

    public BibliotecaRestController(LibroRepository libroRepository,
                                    PrestamoRepository prestamoRepository,
                                    UsuarioRepository usuarioRepository) {
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // =========================================================================
    // ENDPOINTS PÚBLICOS (No securizados)
    // =========================================================================

    @Operation(summary = "[PÚBLICO] Listar todos los libros",
               description = "Devuelve el catálogo completo en JSON sin necesidad de token.")
    @GetMapping("/libros")
    public ResponseEntity<List<Libro>> listarLibros() {
        return ResponseEntity.ok(libroRepository.findAll());
    }

    @Operation(summary = "[PÚBLICO] Listar todos los préstamos",
               description = "Devuelve los préstamos registrados en JSON sin necesidad de token.")
    @GetMapping("/prestamos")
    public ResponseEntity<List<Prestamo>> listarPrestamos() {
        return ResponseEntity.ok(prestamoRepository.findAll());
    }

    // =========================================================================
    // ENDPOINTS SECURIZADOS CON JWT
    // =========================================================================

    @Operation(summary = "[SECURIZADO] Crear un nuevo libro",
               description = "Requiere cabecera Authorization: Bearer <token>.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/libros")
    public ResponseEntity<Libro> crearLibro(@RequestBody Libro nuevoLibro) {
        nuevoLibro.setId(null); // Asegura inserción nueva en MySQL
        if (nuevoLibro.getDisponible() == null) {
            nuevoLibro.setDisponible(true);
        }
        Libro guardado = libroRepository.save(nuevoLibro);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @Operation(summary = "[SECURIZADO] Actualizar disponibilidad de un libro",
               description = "Requiere cabecera Authorization: Bearer <token>.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/libros/{id}")
    public ResponseEntity<?> actualizarLibro(@PathVariable Long id, @RequestBody Libro datosLibro) {
        return libroRepository.findById(id)
                .map(libro -> {
                    libro.setTitulo(datosLibro.getTitulo());
                    libro.setAutor(datosLibro.getAutor());
                    libro.setDescripcion(datosLibro.getDescripcion());
                    libro.setLinkimagen(datosLibro.getLinkimagen());
                    if (datosLibro.getDisponible() != null) {
                        libro.setDisponible(datosLibro.getDisponible());
                    }
                    return ResponseEntity.ok(libroRepository.save(libro));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "[SECURIZADO] Eliminar un libro por ID",
               description = "Requiere cabecera Authorization: Bearer <token>.")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/libros/{id}")
    public ResponseEntity<?> eliminarLibro(@PathVariable Long id) {
        if (!libroRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        libroRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("mensaje", "Libro eliminado correctamente", "id", id));
    }

    @Operation(summary = "[SECURIZADO] Listar usuarios registrados",
               description = "Devuelve los usuarios sin exponer contraseñas. Requiere Bearer Token.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> listarUsuarios() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }
}