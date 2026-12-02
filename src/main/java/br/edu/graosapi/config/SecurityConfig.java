package br.edu.graosapi.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
// Centraliza autenticação, emissão/verificação de JWT e regras de acesso HTTP.
public class SecurityConfig {
    // BCrypt armazena senhas como hashes com salt em vez de texto puro.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Usuários em memória para estudo; uma aplicação real deve usar armazenamento apropriado.
    @Bean
    UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("admin").password(encoder.encode("Admin@123"))
                .authorities("SCOPE_produtores:read", "SCOPE_produtores:write", "SCOPE_lotes:read", "SCOPE_lotes:write").build(),
            User.withUsername("aluno").password(encoder.encode("Aluno@123"))
                .authorities("SCOPE_produtores:read", "SCOPE_lotes:read").build()
        );
    }

    // Combina busca de usuário e verificação da senha codificada.
    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    // Constrói a chave HMAC e falha cedo se o segredo configurado for curto demais.
    @Bean
    SecretKey jwtKey(@Value("${app.jwt.secret}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("app.jwt.secret precisa de ao menos 32 bytes");
        }
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    // Assinador usado pelo endpoint de login para emitir tokens HS256.
    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    // Verificador usado pelo Resource Server para validar tokens recebidos.
    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtKey) {
        return NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // Define API sem sessão: login é público e cada recurso exige o scope correspondente.
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // A API usa bearer token em vez de cookies de sessão; por isso não depende de CSRF.
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/produtores", "/api/produtores/**").hasAuthority("SCOPE_produtores:read")
                .requestMatchers(HttpMethod.POST, "/api/produtores").hasAuthority("SCOPE_produtores:write")
                .requestMatchers(HttpMethod.PUT, "/api/produtores/**").hasAuthority("SCOPE_produtores:write")
                .requestMatchers(HttpMethod.DELETE, "/api/produtores/**").hasAuthority("SCOPE_produtores:write")
                .requestMatchers(HttpMethod.GET, "/api/lotes", "/api/lotes/**").hasAuthority("SCOPE_lotes:read")
                .requestMatchers(HttpMethod.POST, "/api/lotes", "/api/lotes/*/movimentacoes").hasAuthority("SCOPE_lotes:write")
                .requestMatchers(HttpMethod.PUT, "/api/lotes/**").hasAuthority("SCOPE_lotes:write")
                .requestMatchers(HttpMethod.DELETE, "/api/lotes/**").hasAuthority("SCOPE_lotes:write")
                // Rotas não listadas explicitamente ficam bloqueadas por padrão.
                .anyRequest().denyAll())
            .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
            .build();
    }
}
