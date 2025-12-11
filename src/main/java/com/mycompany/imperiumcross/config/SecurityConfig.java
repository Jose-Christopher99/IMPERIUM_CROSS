package com.mycompany.imperiumcross.config;

import com.mycompany.imperiumcross.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // 1. RECURSOS PÚBLICOS
                .requestMatchers("/", "/login", "/registro", "/registro/**", "/productos", "/productos/**", "/css/**", "/js/**", "/img/**", "/uploads/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/registro").permitAll()
                .requestMatchers(HttpMethod.POST, "/registro").permitAll()
                .requestMatchers("/api/clases/**").permitAll()

                // 2. CLIENTES
                .requestMatchers("/api/ventas/**").authenticated()
                .requestMatchers("/panel", "/perfil", "/horarios", "/mis-reservas", "/user/**").authenticated()

                // 3. MÓDULO REGISTRADOR (NUEVO)
                .requestMatchers("/registrador/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN", "REGISTRADOR", "ROLE_REGISTRADOR")

                // 4. ZONA ADMIN & REGISTRADOR (Panel Compartido)
                .requestMatchers("/admin/dashboard", "/admin/panel").hasAnyAuthority("ADMIN", "ROLE_ADMIN", "REGISTRADOR", "ROLE_REGISTRADOR")
                .requestMatchers("/admin/planes/**", "/admin/horarios/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN", "REGISTRADOR", "ROLE_REGISTRADOR")
                .requestMatchers("/admin/productos/**", "/admin/pedidos/**", "/admin/promociones/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN", "REGISTRADOR", "ROLE_REGISTRADOR")
                .requestMatchers("/admin/usuarios/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN", "REGISTRADOR", "ROLE_REGISTRADOR")

                // 5. ZONA EXCLUSIVA ADMIN (Lo que NO ve el registrador)
                .requestMatchers("/admin/clases/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN") 
                .requestMatchers("/admin/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN") 

                // 6. COACH
                .requestMatchers("/coach/**").hasAuthority("COACH")

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                .defaultSuccessUrl("/post-login", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/") 
                .permitAll()
            )
            .authenticationProvider(authenticationProvider());

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}