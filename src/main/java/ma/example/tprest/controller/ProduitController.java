package ma.example.tprest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.example.tprest.exception.ErrorResponse;
import ma.example.tprest.exception.ProduitNotFoundException;
import ma.example.tprest.model.Produit;
import ma.example.tprest.repository.ProduitRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping({"/api/v1/produits", "/produits"})
@Tag(name = "Produits", description = "Gestion du catalogue de produits (CRUD)")
@SecurityRequirement(name = "bearerAuth")
public class ProduitController {

    private final ProduitRepository produitRepository;

    public ProduitController(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @GetMapping
    @Operation(summary = "Lister tous les produits", description = "Récupère la liste complète des produits enregistrés")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des produits retournée avec succès",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = Produit.class)))),
            @ApiResponse(responseCode = "401", description = "Non authentifié (jeton absent ou invalide)",
                    content = @Content(schema = @Schema(implementation = Void.class)))
    })
    public ResponseEntity<List<Produit>> getAllProduits() {
        return ResponseEntity.ok(produitRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un produit par son ID", description = "Recherche et renvoie les détails d'un produit spécifique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produit trouvé",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Produit.class))),
            @ApiResponse(responseCode = "401", description = "Non authentifié",
                    content = @Content(schema = @Schema(implementation = Void.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Produit> getProduitById(
            @Parameter(description = "Identifiant du produit", example = "1")
            @PathVariable Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new ProduitNotFoundException(id));
        return ResponseEntity.ok(produit);
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau produit", description = "Ajoute un nouveau produit au catalogue. Requiert le rôle write (admin)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Produit créé avec succès",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Produit.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides ou JSON mal formé",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Non authentifié",
                    content = @Content(schema = @Schema(implementation = Void.class))),
            @ApiResponse(responseCode = "403", description = "Droit insuffisant (lecture seule)",
                    content = @Content(schema = @Schema(implementation = Void.class)))
    })
    public ResponseEntity<Produit> createProduit(@Valid @RequestBody Produit produit) {
        // Enforce new entity
        produit.setId(null);
        Produit saved = produitRepository.save(produit);
        URI location = URI.create("/api/v1/produits/" + saved.getId());
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un produit existant", description = "Met à jour un produit existant par son ID. Requiert le rôle write (admin)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Produit modifié avec succès",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Produit.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides ou JSON mal formé",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Non authentifié",
                    content = @Content(schema = @Schema(implementation = Void.class))),
            @ApiResponse(responseCode = "403", description = "Droit insuffisant (lecture seule)",
                    content = @Content(schema = @Schema(implementation = Void.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Produit> updateProduit(
            @Parameter(description = "Identifiant du produit à modifier", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody Produit updated) {
        Produit existing = produitRepository.findById(id)
                .orElseThrow(() -> new ProduitNotFoundException(id));

        existing.setNom(updated.getNom());
        existing.setPrix(updated.getPrix());
        existing.setStock(updated.getStock());
        if (updated.getCodeInterne() != null) {
            existing.setCodeInterne(updated.getCodeInterne());
        }

        Produit saved = produitRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un produit", description = "Supprime définitivement un produit par son ID. Requiert le rôle write (admin)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Produit supprimé avec succès"),
            @ApiResponse(responseCode = "401", description = "Non authentifié",
                    content = @Content(schema = @Schema(implementation = Void.class))),
            @ApiResponse(responseCode = "403", description = "Droit insuffisant (lecture seule)",
                    content = @Content(schema = @Schema(implementation = Void.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteProduit(
            @Parameter(description = "Identifiant du produit à supprimer", example = "1")
            @PathVariable Long id) {
        if (!produitRepository.existsById(id)) {
            throw new ProduitNotFoundException(id);
        }
        produitRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
