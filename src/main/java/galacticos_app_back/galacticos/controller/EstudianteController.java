package galacticos_app_back.galacticos.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import galacticos_app_back.galacticos.dto.auth.AuthResponse;
import galacticos_app_back.galacticos.entity.Estudiante;
import galacticos_app_back.galacticos.service.EstudianteService;

@RestController
@RequestMapping("/api/estudiantes")
@CrossOrigin(origins = "*", maxAge = 3600)
public class EstudianteController {
    
    @Autowired
    private EstudianteService estudianteService;
    
    @GetMapping
    public ResponseEntity<List<Estudiante>> obtenerTodos() {
        return ResponseEntity.ok(estudianteService.obtenerTodos());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Estudiante> obtenerPorId(@PathVariable Integer id) {
        Optional<Estudiante> estudiante = estudianteService.obtenerPorId(id);
        return estudiante.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @GetMapping("/activos/lista")
    public ResponseEntity<List<Estudiante>> obtenerActivos() {
        return ResponseEntity.ok(estudianteService.obtenerActivos());
    }
    
    @GetMapping("/nivel/{nivel}")
    public ResponseEntity<List<Estudiante>> obtenerPorNivel(@PathVariable Estudiante.NivelActual nivel) {
        return ResponseEntity.ok(estudianteService.obtenerPorNivel(nivel));
    }
    
    @GetMapping("/sede/{idSede}")
    public ResponseEntity<List<Estudiante>> obtenerPorSede(@PathVariable Integer idSede) {
        return ResponseEntity.ok(estudianteService.obtenerPorSede(idSede));
    }
    
    @PostMapping
    public ResponseEntity<Estudiante> crear(@RequestBody Estudiante estudiante) {
        return ResponseEntity.ok(estudianteService.crear(estudiante));
    }
    
    @PostMapping("/registro")
    public ResponseEntity<?> registrarEstudiante(@RequestBody Estudiante estudiante) {
        System.out.println("=== INICIANDO REGISTRO DE ESTUDIANTE ===");
        System.out.println("Email: " + estudiante.getCorreoEstudiante());
        try {
            // Validar campos requeridos para crear el usuario
            if (estudiante.getCorreoEstudiante() == null || estudiante.getCorreoEstudiante().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El correo del estudiante es obligatorio");
            }
            if (estudiante.getNombreCompleto() == null || estudiante.getNombreCompleto().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El nombre completo del estudiante es obligatorio");
            }
            if (estudiante.getNumeroDocumento() == null || estudiante.getNumeroDocumento().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El número de documento del estudiante es obligatorio");
            }
            
            AuthResponse response = estudianteService.crearConUsuario(estudiante);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Estudiante> actualizar(@PathVariable Integer id, @RequestBody Estudiante estudiante) {
        Estudiante actualizado = estudianteService.actualizar(id, estudiante);
        return actualizado != null ? ResponseEntity.ok(actualizado) : ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        estudianteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<Estudiante> desactivar(@PathVariable Integer id) {
        Estudiante desactivado = estudianteService.desactivar(id);
        return desactivado != null ? ResponseEntity.ok(desactivado) : ResponseEntity.notFound().build();
    }
}
