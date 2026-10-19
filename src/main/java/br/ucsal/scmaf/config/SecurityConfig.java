package br.ucsal.scmaf.config;

import br.ucsal.scmaf.acesso.service.UsuarioAutenticado;
import br.ucsal.scmaf.auditoria.service.AuditoriaService;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String COLABORADOR = "COLABORADOR";
    public static final String USUARIO = "USUARIO";

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http,
									@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver,
									SecurityContextRepository securityContextRepository, AuditoriaService auditoriaService) throws Exception {
        http
                .securityContext(ctx -> ctx.securityContextRepository(securityContextRepository))

                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))

                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                        .requestMatchers("/api/auth/**").authenticated()
                        .requestMatchers(
                                "/api/orgaos-gestores/**",
                                "/api/unidades-conservacao/**",
                                "/api/areas-manejo/**",
                                "/api/tipos-manejo/**",
                                "/api/fiscais/**",
                                "/api/usuarios/**",
                                "/api/auditoria/**",
                                "/api/relatorios/administrador/**"
                        ).hasRole(ADMINISTRADOR)
                        .requestMatchers(HttpMethod.GET, "/api/pontos/**").hasAnyRole(COLABORADOR, USUARIO)
                        .requestMatchers("/api/pontos/**").hasRole(COLABORADOR)
                        .requestMatchers("/api/relatorios/colaborador/**").hasRole(COLABORADOR)
                        .requestMatchers("/api/solicitacoes-uso/**", "/api/solicitacoes-instalacao/**")
                        .hasAnyRole(COLABORADOR, USUARIO)
                        .requestMatchers("/api/relatorios/usuario/**").hasRole(USUARIO)
                        .anyRequest().denyAll())

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> {
                            if (resolver.resolveException(req, res, null, e) == null) {
                                res.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                            }
                        })
                        .accessDeniedHandler((req, res, e) -> {
                            if (resolver.resolveException(req, res, null, e) == null) {
                                res.sendError(HttpServletResponse.SC_FORBIDDEN);
                            }
                        }))

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
						.addLogoutHandler((req, res, autenticacao) -> {
							if (autenticacao != null && autenticacao.getPrincipal() instanceof UsuarioAutenticado u) {
								auditoriaService.registrarLogout(u.getId());
							}
						})
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
                        .deleteCookies("JSESSIONID"))

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuracao) throws Exception {
        return configuracao.getAuthenticationManager();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}