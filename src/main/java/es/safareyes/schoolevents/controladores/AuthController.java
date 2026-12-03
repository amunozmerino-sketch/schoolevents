package es.safareyes.schoolevents.controladores;

import es.safareyes.schoolevents.dto.request.LoginRequest;
import es.safareyes.schoolevents.dto.request.RegistroRequest;
import es.safareyes.schoolevents.dto.response.TokenResponse;
import es.safareyes.schoolevents.dto.response.UsuarioResponse;
import es.safareyes.schoolevents.seguridad.JwtService;
import es.safareyes.schoolevents.seguridad.UsuarioDetails;
import es.safareyes.schoolevents.servicios.UsuarioServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioServiceImpl usuarioServiceImpl;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest peticion) {
        Authentication autenticacion = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        peticion.email(), peticion.contrasena()));

        UsuarioDetails detalles = (UsuarioDetails) autenticacion.getPrincipal();

        return new TokenResponse(
                jwtService.generar(detalles),
                "Bearer",
                detalles.usuario().getNombre(),
                detalles.usuario().getRol().name());
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest peticion) {
        return usuarioServiceImpl.registrar(peticion);
    }
}