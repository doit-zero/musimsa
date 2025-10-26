package musimsa.ratingservice.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class JwtParser {
    private final JwtProvider jwtProvider = new JwtProvider();

    public Optional<Long> getUserIdFromToken(HttpServletRequest request){
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7); // "Bearer " 제거
            Long userId = jwtProvider.getUserIdFromToken(token);
            return Optional.of(userId);
        }

        return Optional.empty();

    }
}
