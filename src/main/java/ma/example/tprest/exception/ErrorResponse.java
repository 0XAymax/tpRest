package ma.example.tprest.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

@Schema(description = "Structure standardisée des messages d'erreur de l'API")
public class ErrorResponse {

    @Schema(description = "Date et heure de l'erreur au format ISO", example = "2026-11-30T12:30:00.000Z")
    private String timestamp;

    @Schema(description = "Code statut HTTP", example = "404")
    private int status;

    @Schema(description = "Libellé de l'erreur HTTP", example = "Not Found")
    private String error;

    @Schema(description = "Description détaillée du problème", example = "Produit introuvable avec l'id : 9999")
    private String message;

    public ErrorResponse() {
        this.timestamp = DateTimeFormatter.ISO_INSTANT.format(Instant.now());
    }

    public ErrorResponse(int status, String error, String message) {
        this.timestamp = DateTimeFormatter.ISO_INSTANT.format(Instant.now());
        this.status = status;
        this.error = error;
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
