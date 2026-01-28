package galacticos_app_back.galacticos.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import galacticos_app_back.galacticos.dto.auth.AuthResponse;
import galacticos_app_back.galacticos.dto.auth.RegisterRequest;
import galacticos_app_back.galacticos.entity.Estudiante;
import galacticos_app_back.galacticos.entity.Membresia;
import galacticos_app_back.galacticos.repository.EstudianteRepository;
import galacticos_app_back.galacticos.repository.MembresiaRepository;
import galacticos_app_back.galacticos.repository.UsuarioRepository;

@Service
public class EstudianteService {
    
    @Autowired
    private EstudianteRepository estudianteRepository;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private MembresiaRepository membresiaRepository;
    
    // Obtener todos los estudiantes
    public List<Estudiante> obtenerTodos() {
        return estudianteRepository.findAll();
    }
    
    // Obtener estudiante por ID
    public Optional<Estudiante> obtenerPorId(Integer id) {
        return estudianteRepository.findById(id);
    }
    
    // Obtener estudiantes activos
    public List<Estudiante> obtenerActivos() {
        return estudianteRepository.findByEstado(true);
    }
    
    // Obtener estudiantes por nivel
    public List<Estudiante> obtenerPorNivel(Estudiante.NivelActual nivel) {
        return estudianteRepository.findByNivelActual(nivel);
    }
    
    // Obtener estudiantes por sede
    public List<Estudiante> obtenerPorSede(Integer idSede) {
        return estudianteRepository.findBySedeIdSede(idSede);
    }
    
    // Crear nuevo estudiante (método original para uso interno)
    public Estudiante crear(Estudiante estudiante) {
        return estudianteRepository.save(estudiante);
    }
    
    // Crear nuevo estudiante con usuario automático
    @Transactional
    public AuthResponse crearConUsuario(Estudiante estudiante) {
        // Validar que el correo no esté registrado como usuario
        if (usuarioRepository.findByEmail(estudiante.getCorreoEstudiante()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario registrado con el email: " + estudiante.getCorreoEstudiante());
        }
        
        // Crear el estudiante
        Estudiante estudianteGuardado = estudianteRepository.save(estudiante);
        System.out.println("Estudiante creado con ID: " + estudianteGuardado.getIdEstudiante());
        
        // Crear membresía automáticamente con estado PENDIENTE_PAGO ANTES del usuario
        Membresia membresia = new Membresia();
        membresia.setEstudiante(estudianteGuardado);
        membresia.setEquipo(null); // Se asignará después de seleccionar equipo
        membresia.setFechaInicio(LocalDate.now());
        membresia.setFechaFin(LocalDate.now().plusMonths(1)); // Membresía mensual
        membresia.setValorMensual(new BigDecimal("50000")); // Valor por defecto
        membresia.setEstado(false); // false = pendiente/inactivo, true = activo/pagado
        
        Membresia membresiaGuardada = membresiaRepository.save(membresia);
        System.out.println("Membresía creada con ID: " + membresiaGuardada.getIdMembresia());
        
        // Crear el registro de usuario automáticamente
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setNombre(estudianteGuardado.getCorreoEstudiante());
        registerRequest.setEmail(estudianteGuardado.getCorreoEstudiante());
        registerRequest.setPassword(estudianteGuardado.getNumeroDocumento());
        registerRequest.setFotoUrl(null);
        registerRequest.setFotoNombre(null);
        
        // Registrar usuario con rol STUDENT automático
        try {
            AuthResponse authResponse = authService.registerStudent(registerRequest);
            System.out.println("Usuario creado exitosamente");
            
            // Construir información de la membresía
            AuthResponse.MembresiaInfo membresiaInfo = AuthResponse.MembresiaInfo.builder()
                .id(membresiaGuardada.getIdMembresia())
                .estado(membresiaGuardada.getEstado() ? "ACTIVO" : "PENDIENTE")
                .fechaInicio(membresiaGuardada.getFechaInicio())
                .fechaFin(membresiaGuardada.getFechaFin())
                .valorMensual(membresiaGuardada.getValorMensual())
                .equipoNombre(membresiaGuardada.getEquipo() != null ? membresiaGuardada.getEquipo().getNombre() : null)
                .equipoId(membresiaGuardada.getEquipo() != null ? membresiaGuardada.getEquipo().getIdEquipo() : null)
                .build();
                
            // Construir UserInfo completo con membresía
            AuthResponse.UserInfo userInfoCompleto = AuthResponse.UserInfo.builder()
                .id(authResponse.getUser().getId())
                .nombre(authResponse.getUser().getNombre())
                .email(authResponse.getUser().getEmail())
                .fotoUrl(authResponse.getUser().getFotoUrl())
                .rol(authResponse.getUser().getRol())
                .membresia(membresiaInfo)
                .build();
                
            // Construir AuthResponse completa
            return AuthResponse.builder()
                .accessToken(authResponse.getAccessToken())
                .refreshToken(authResponse.getRefreshToken())
                .tokenType(authResponse.getTokenType())
                .expiresIn(authResponse.getExpiresIn())
                .user(userInfoCompleto)
                .build();
                
        } catch (Exception e) {
            System.out.println("Error creando usuario: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    // Actualizar estudiante
    public Estudiante actualizar(Integer id, Estudiante estudiante) {
        Optional<Estudiante> existente = estudianteRepository.findById(id);
        if (existente.isPresent()) {
            estudiante.setIdEstudiante(id);
            return estudianteRepository.save(estudiante);
        }
        return null;
    }
    
    // Eliminar estudiante
    public void eliminar(Integer id) {
        estudianteRepository.deleteById(id);
    }
    
    // Desactivar estudiante
    public Estudiante desactivar(Integer id) {
        Optional<Estudiante> estudiante = estudianteRepository.findById(id);
        if (estudiante.isPresent()) {
            estudiante.get().setEstado(false);
            return estudianteRepository.save(estudiante.get());
        }
        return null;
    }
}
