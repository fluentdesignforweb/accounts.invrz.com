package app.invrz.accounts.config;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import app.invrz.accounts.utils.Tokenizer.TokenVerificationResult;
import app.invrz.accounts.utils.Tokenizer.Tokenizer;
import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final Tokenizer tokenizer;

    public JwtAuthFilter(Tokenizer tokenizer) {
        this.tokenizer = tokenizer;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null) {
            TokenVerificationResult result = tokenizer.verifyAuthToken(authHeader);
            
            if (result.isSuccess()) {
                // System.out.println("token data - " + result.getToken() + ", " + result.getUsername()); // Working as expected
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                result, null, List.of()); // You can add roles here

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        filterChain.doFilter(request, response);
    }
}
