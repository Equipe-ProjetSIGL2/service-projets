package E5a.groupe.SIGL.projets.service.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration(proxyBeanMethods = false)
public class SecuriteProjetsConfiguration {

    @Bean
    SecurityFilterChain securiteProjets(HttpSecurity http, ObjectProvider<JwtDecoder> decodageJwt) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(erreurs -> erreurs.authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint()))
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers(HttpMethod.POST, "/api/projets").hasRole("CP")
                        .requestMatchers(HttpMethod.GET, "/api/projets", "/api/projets/*")
                        .hasAnyRole("CP", "COL", "DIR", "RH", "MA", "AP", "APPRENTI", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/projets/*/visibilite").hasRole("CP")
                        .requestMatchers("/api/projets/*/equipes", "/api/projets/*/equipes/**").hasRole("CP")
                        .requestMatchers(HttpMethod.GET, "/api/projets/*/affectations/apercu").hasAnyRole("CP", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/projets/*/affectations").hasAnyRole("CP", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/projets/*/affectations/*/decision").hasRole("MA")
                        .anyRequest().denyAll());

        JwtDecoder decodeur = decodageJwt.getIfAvailable();
        if (decodeur != null) {
            JwtAuthenticationConverter conversion = new JwtAuthenticationConverter();
            conversion.setJwtGrantedAuthoritiesConverter(SecuriteProjetsConfiguration::rolesKeycloak);
            http.oauth2ResourceServer(resource -> resource.jwt(
                    jwt -> jwt.decoder(decodeur).jwtAuthenticationConverter(conversion)));
        }

        // Sans émetteur JWT configuré, les routes protégées restent fermées.
        return http.build();
    }

    private static Collection<GrantedAuthority> rolesKeycloak(Jwt jeton) {
        if (jeton.getClaims().get("realm_access") instanceof Map<?, ?> acces
                && acces.get("roles") instanceof Collection<?> roles) {
            return roles.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
        }
        return List.of();
    }
}
