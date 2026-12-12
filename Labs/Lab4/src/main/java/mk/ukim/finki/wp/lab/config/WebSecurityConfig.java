package mk.ukim.finki.wp.lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    private final PasswordEncoder passwordEncoder;

    public WebSecurityConfig(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**", "/servlet/**"))
                .headers(headers -> headers.frameOptions(org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/workshops", "/login", "/error", "/access-denied", "/css/**").permitAll()
                        .requestMatchers("/workshops/workshop-form", "/workshops/add").hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers("/workshops/workshop-form/{id}", "/workshops/edit/{id}").hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers("/workshops/delete/{id}").hasRole("ADMIN")
                        .requestMatchers("/registration").hasRole("USER")
                        .requestMatchers("/my-registrations/**").hasRole("USER")
                        .requestMatchers("/my-workshops/**").hasRole("INSTRUCTOR")
                        .requestMatchers("/h2/**", "/servlet/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                        .failureUrl("/login?error")
                        .successHandler((request, response, authentication) -> {
                            boolean isInstructor = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));
                            response.sendRedirect(isInstructor ? "/my-workshops" : "/workshops");
                        })
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .clearAuthentication(true)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessUrl("/login?logout")
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // Admin
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin"))
                .roles("ADMIN")
                .build();

        // 3 Instructors - MUST MATCH DataHolder usernames exactly
        UserDetails instructor1 = User.builder()
                .username("markiplier.moo")
                .password(passwordEncoder.encode("mark"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails instructor2 = User.builder()
                .username("jacksepticeye.jack")
                .password(passwordEncoder.encode("jack"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails instructor3 = User.builder()
                .username("pewdiepie.pewds")
                .password(passwordEncoder.encode("pewds"))
                .roles("INSTRUCTOR")
                .build();

        // Regular users
        UserDetails user1 = User.builder()
                .username("user1")
                .password(passwordEncoder.encode("user1"))
                .roles("USER")
                .build();

        UserDetails user2 = User.builder()
                .username("user2")
                .password(passwordEncoder.encode("user2"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, instructor1, instructor2, instructor3, user1, user2);
    }
}