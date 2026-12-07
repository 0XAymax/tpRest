package ma.example.tprest.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "produits")
@Schema(description = "Entité représentant un produit du catalogue")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identifiant unique du produit", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "Le nom ne doit pas être vide")
    @Schema(description = "Nom du produit (non vide)", example = "Clavier", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nom;

    @NotNull(message = "Le prix est obligatoire")
    @Positive(message = "Le prix doit être positif")
    @Schema(description = "Prix unitaire (positif)", example = "29.9", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double prix;

    @NotNull(message = "Le stock est obligatoire")
    @Min(value = 0, message = "Le stock doit être supérieur ou égal à 0")
    @Schema(description = "Quantité en stock (>= 0)", example = "15", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stock;

    @JsonIgnore
    @Schema(hidden = true)
    private String codeInterne;

    public Produit() {
    }

    public Produit(String nom, Double prix, Integer stock) {
        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
    }

    public Produit(String nom, Double prix, Integer stock, String codeInterne) {
        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
        this.codeInterne = codeInterne;
    }

    public Produit(Long id, String nom, Double prix, Integer stock, String codeInterne) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.stock = stock;
        this.codeInterne = codeInterne;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getCodeInterne() {
        return codeInterne;
    }

    public void setCodeInterne(String codeInterne) {
        this.codeInterne = codeInterne;
    }

    @Override
    public String toString() {
        return "Produit{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", prix=" + prix +
                ", stock=" + stock +
                ", codeInterne='" + codeInterne + '\'' +
                '}';
    }
}
