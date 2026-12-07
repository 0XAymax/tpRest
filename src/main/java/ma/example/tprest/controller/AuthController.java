package ma.example.tprest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import ma.example.tprest.exception.ErrorResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/oauth/token")
@Tag(name = "Authentification OAuth 2.0", description = "Point de terminaison d'émission de jetons JWT")
public class AuthController {

    private final JwtEncoder jwtEncoder;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Configured client credentials and scopes
    private static final Map<String, ClientInfo> CLIENTS = new HashMap<>();

    static {
        CLIENTS.put("admin-client", new ClientInfo(
                Set.of("admin-secret", "admin123", "secret"),
                "read write"
        ));
        CLIENTS.put("reader-client", new ClientInfo(
                Set.of("reader-secret", "reader123", "secret"),
                "read"
        ));
    }

    public AuthController(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    @PostMapping
    @Operation(summary = "Obtenir un jeton d'accès JWT", description = "Génère un jeton JWT valable 300 secondes via le flux client_credentials")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Jeton JWT généré avec succès"),
            @ApiResponse(responseCode = "400", description = "Type de grant non supporté (grant_type != client_credentials)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Client invalide (client_id ou client_secret erroné)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<?> token(
            @RequestParam Map<String, String> params,
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            HttpServletRequest request
    ) {
        String grantType = params.get("grant_type");
        String clientId = params.get("client_id");
        String clientSecret = params.get("client_secret");

        // Fallback to JSON body if provided and parameters were not already present
        String contentType = request.getContentType();
        if ((grantType == null || clientId == null || clientSecret == null)
                && contentType != null && contentType.toLowerCase().contains("application/json")) {
            try {
                Map<?, ?> jsonBody = objectMapper.readValue(request.getInputStream(), Map.class);
                if (grantType == null && jsonBody.get("grant_type") != null) {
                    grantType = jsonBody.get("grant_type").toString();
                }
                if (clientId == null && jsonBody.get("client_id") != null) {
                    clientId = jsonBody.get("client_id").toString();
                }
                if (clientSecret == null && jsonBody.get("client_secret") != null) {
                    clientSecret = jsonBody.get("client_secret").toString();
                }
            } catch (Exception ignored) {
            }
        }

        // Fallback to HTTP Basic Auth if provided
        if ((clientId == null || clientSecret == null) && authHeader != null && authHeader.startsWith("Basic ")) {
            try {
                String base64Credentials = authHeader.substring("Basic ".length()).trim();
                byte[] credDecoded = Base64.getDecoder().decode(base64Credentials);
                String credentials = new String(credDecoded, StandardCharsets.UTF_8);
                String[] values = credentials.split(":", 2);
                if (values.length == 2) {
                    if (clientId == null) clientId = values[0];
                    if (clientSecret == null) clientSecret = values[1];
                }
            } catch (Exception ignored) {
            }
        }

        // 1 - Validate grant_type: must be client_credentials
        if (grantType == null || !grantType.equalsIgnoreCase("client_credentials")) {
            ErrorResponse error = new ErrorResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    "unsupported_grant_type",
                    "Type de grant non supporté : " + (grantType != null ? grantType : "aucun") + ". Utilisez grant_type=client_credentials"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        // 2 - Validate client_id & client_secret
        if (clientId == null || clientSecret == null || !CLIENTS.containsKey(clientId)) {
            ErrorResponse error = new ErrorResponse(
                    HttpStatus.UNAUTHORIZED.value(),
                    "invalid_client",
                    "Client invalide : identifiants client inconnus ou absents"
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        ClientInfo clientInfo = CLIENTS.get(clientId);
        if (!clientInfo.validSecrets.contains(clientSecret)) {
            ErrorResponse error = new ErrorResponse(
                    HttpStatus.UNAUTHORIZED.value(),
                    "invalid_client",
                    "Client invalide : client_secret incorrect"
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

        // 3 - Generate JWT valid for 300 seconds
        Instant now = Instant.now();
        long validitySeconds = 300L;
        Instant expiresAt = now.plusSeconds(validitySeconds);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("produits-api")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(clientId)
                .claim("client_id", clientId)
                .claim("scope", clientInfo.scope)
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("access_token", token);
        response.put("token_type", "Bearer");
        response.put("expires_in", validitySeconds);
        response.put("scope", clientInfo.scope);

        return ResponseEntity.ok(response);
    }

    private static class ClientInfo {
        final Set<String> validSecrets;
        final String scope;

        ClientInfo(Set<String> validSecrets, String scope) {
            this.validSecrets = validSecrets;
            this.scope = scope;
        }
    }
}
