package es.safareyes.parkcontrol.controladores;

import es.safareyes.parkcontrol.dtos.UsuarioDTO;
import es.safareyes.parkcontrol.dtos.request.ActualizarPerfilDTO;
import es.safareyes.parkcontrol.dtos.request.LoginRequest;
import es.safareyes.parkcontrol.dtos.response.LoginResponse;
import es.safareyes.parkcontrol.servicios.UsuarioService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/auth")
@Validated
public class UsuarioController {

    private UsuarioService service;

    @PostMapping("/registro")
    public void registrarUsuario(@RequestBody UsuarioDTO dto) {
        service.registroUsuario(dto);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest dto) {
        return service.login(dto);
    }

    @PatchMapping("/perfil")
    public ResponseEntity<LoginResponse> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody ActualizarPerfilDTO dto) {
        String nuevoToken = service.actualizarPerfil(authentication.getName(), dto);
        return ResponseEntity.ok(new LoginResponse(nuevoToken));
    }
}
