package ar.com.barnies.advancedprogramingfinal.infrastructure.security;

import ar.com.barnies.advancedprogramingfinal.application.port.out.TokenProvider;
import ar.com.barnies.advancedprogramingfinal.application.port.out.UserRepository;
import ar.com.barnies.advancedprogramingfinal.domain.exception.InvalidTokenException;
import ar.com.barnies.advancedprogramingfinal.domain.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final TokenProvider tokenProvider;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(TokenProvider tokenProvider, UserRepository userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            chain.doFilter(request, response);
            return;
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        try {
            TokenProvider.AccessClaims claims = tokenProvider.parseAccessToken(token);
            User user = userRepository.findByUsername(claims.username())
                    .filter(User::active)
                    .orElseThrow(() -> new InvalidTokenException("User not found or inactive"));

            AuthenticatedUser principal = new AuthenticatedUser(user.username(), user.role());
            var authority = new SimpleGrantedAuthority("ROLE_" + user.role().name());
            var auth = new UsernamePasswordAuthenticationToken(principal, null, List.of(authority));
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (InvalidTokenException e) {
            SecurityContextHolder.clearContext();
        }
        chain.doFilter(request, response);
    }
}
