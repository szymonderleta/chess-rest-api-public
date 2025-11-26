package pl.derleta.chess.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.derleta.chess.service.token.TokenProvider;

/**
 * A REST controller for managing operations related to JWT tokens.
 * Provides endpoints to retrieve token details, validate tokens,
 * and access user-related information based on the token.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/token")
public final class TokenController {

    private final TokenProvider provider;

    /**
     * Validates the provided JWT token extracted from the "accessToken" cookie.
     *
     * @param accessToken the JWT token extracted from the "accessToken" cookie
     * @return a {@link ResponseEntity} containing a {@link Boolean} indicating whether the token is valid
     * or an HTTP 401 (Unauthorized) status if the token has expired with false as the response body.
     */
    @GetMapping(value = "/valid", produces = MediaTypes.HAL_JSON_VALUE)
    public ResponseEntity<Boolean> isValid(@CookieValue("accessToken") String accessToken) {
        var result = provider.isValid(accessToken);
        if (result) {
            return ResponseEntity.ok(true);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(false);
    }

}
