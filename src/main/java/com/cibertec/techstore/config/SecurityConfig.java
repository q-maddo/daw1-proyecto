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

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
	    return new BCryptPasswordEncoder();
	}

	
    // Los usuarios se leen de la tabla "usuarios" (roles: ADMIN o CLIENTE)
    @Bean
    public UserDetailsService usuarios(UsuarioRepository repo) {
        return username -> {
            Usuario u = repo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
            return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getTipoUsuario().getNombre())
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
                // Público: catálogo y registro de clientes
                .requestMatchers(HttpMethod.GET, "/api/catalogo/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/registro").permitAll()
                // Cualquier usuario logueado
                .requestMatchers("/api/auth/**").authenticated()
                // Pedidos: ver todos y entregar es solo ADMIN
                .requestMatchers(HttpMethod.GET, "/api/pedidos").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/pedidos/*/entregar").hasRole("ADMIN")
                // El resto de pedidos (crear, mis pedidos, pagar, cancelar): CLIENTE o ADMIN
                .requestMatchers("/api/pedidos/**").hasAnyRole("ADMIN", "CLIENTE")
                // Avisos de stock: solo el cliente
                .requestMatchers("/api/avisos/**").hasRole("CLIENTE")
                // Todo lo demás (usuarios, productos, compras, ventas, kardex...) es solo ADMIN
                .anyRequest().hasRole("ADMIN"))
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}