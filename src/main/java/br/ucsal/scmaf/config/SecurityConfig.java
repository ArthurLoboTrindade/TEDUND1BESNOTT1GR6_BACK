package br.ucsal.scmaf.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * CONFIGURACAO TEMPORARIA — criada pelo card INFRA-002.
 *
 * Libera todos os endpoints apenas para o esqueleto subir e o
 * /actuator/health responder enquanto a seguranca de verdade nao existe.
 *
 * O card de Seguranca (responsavel A) SUBSTITUI este arquivo por:
 *   - UserDetailsService lendo usuarios e perfis do PostgreSQL  (RNF07)
 *   - BCryptPasswordEncoder com fator 10 ou mais               (RNF08)
 *   - autorizacao por endpoint                                  (RNF09)
 *   - expiracao de sessao em 30 min                             (RNF12)
 *
 * NAO LEVE ESTE ARQUIVO PARA A ENTREGA COMO ESTA.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
