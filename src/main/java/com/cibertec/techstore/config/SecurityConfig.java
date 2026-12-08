package com.cibertec.techstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;

import com.cibertec.techstore.model.Usuario;
import com.cibertec.techstore.repository.UsuarioRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Los usuarios ahora se leen de la tabla "usuarios"
    @Bean
    public UserDetailsService usuarios(UsuarioRepository repo) {
        return username -> {
            Usuario u = repo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
            return User.withUsername(u.getUsername())
                .password("{noop}" + u.getPassword())
                .roles(u.getTipoUsuario().getNombre())   // ADMIN o VENDEDOR
                .disabled(!u.getEstado())
                .build();
        };
    }

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // cualquier usuario logueado (el front lo usará para saber su rol)
                .requestMatchers("/api/auth/**").authenticated()
                // solo ADMIN
                .requestMatchers("/api/usuarios/**", "/api/categorias/**",
                        "/api/proveedores/**", "/api/compras/**",
                        "/api/tipos-usuario/**", "/api/tipos-movimiento/**").hasRole("ADMIN")
                // productos y kardex: ambos pueden ver, solo ADMIN modifica
                .requestMatchers(HttpMethod.GET, "/api/productos/**", "/api/kardex/**")
                        .hasAnyRole("ADMIN", "VENDEDOR")
                // clientes y ventas: ambos con todo
                .requestMatchers("/api/clientes/**", "/api/ventas/**")
                        .hasAnyRole("ADMIN", "VENDEDOR")
                .anyRequest().hasRole("ADMIN"))
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}