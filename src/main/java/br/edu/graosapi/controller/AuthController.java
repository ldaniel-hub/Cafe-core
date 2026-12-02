package br.edu.graosapi.controller;

import br.edu.graosapi.dto.LoginRequest;
import br.edu.graosapi.dto.LoginResponse;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
// Expõe o endpoint de autenticação que troca credenciais por um token de acesso.
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;

    // Os dois componentes são fornecidos pelo Spring Security.
    public AuthController(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
    }

    // Confere usuário e senha; em caso de sucesso emite JWT com validade e permissões.
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (BadCredentialsException ex) {
            // Credenciais incorretas geram 401 sem expor qual dado falhou.
            return ResponseEntity.status(401).build();
        }
        // Instante de emissão e duração do token são usados nas claims temporais.
        Instant now = Instant.now();
        long duration = 3600;
        // Authorities da conta são serializadas como scopes para autorização posterior.
        String scopes = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(authority -> authority.startsWith("SCOPE_"))
            .map(authority -> authority.substring(6))
            .collect(Collectors.joining(" "));
        // Claims identificam emissor, usuário, validade e permissões do token.
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("graosapi-local")
            .subject(authentication.getName())
            .issuedAt(now)
            .expiresAt(now.plusSeconds(duration))
            .claim("scope", scopes)
            .build();
        // O token é assinado com HS256 e retornado no formato esperado pelo cliente.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return ResponseEntity.ok(new LoginResponse(token, "Bearer", duration));
    }
}
