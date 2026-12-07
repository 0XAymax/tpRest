package ma.example.tprest;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.example.tprest.model.Produit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProduitJsonTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("Test 1 : Sérialisation - les champs nom, prix et stock sont sérialisés")
    void testSerialization() throws Exception {
        Produit produit = new Produit("Clavier", 29.9, 15, "SECRET-42");

        String json = objectMapper.writeValueAsString(produit);

        assertThat(json).contains("\"nom\":\"Clavier\"");
        assertThat(json).contains("\"prix\":29.9");
        assertThat(json).contains("\"stock\":15");
    }

    @Test
    @DisplayName("Test 2 : Champ caché - le champ codeInterne annoté avec @JsonIgnore n'est pas présent dans le JSON")
    void testHiddenField() throws Exception {
        Produit produit = new Produit("Clavier", 29.9, 15, "SECRET-CONFIDENTIEL");

        String json = objectMapper.writeValueAsString(produit);

        assertThat(json).doesNotContain("codeInterne");
        assertThat(json).doesNotContain("SECRET-CONFIDENTIEL");
    }

    @Test
    @DisplayName("Test 3 : Désérialisation - désérialise le JSON et ignore codeInterne")
    void testDeserialization() throws Exception {
        String json = "{\"nom\":\"Clavier\",\"prix\":29.9,\"stock\":15,\"codeInterne\":\"HACKED_VALUE\"}";

        Produit produit = objectMapper.readValue(json, Produit.class);

        assertThat(produit.getNom()).isEqualTo("Clavier");
        assertThat(produit.getPrix()).isEqualTo(29.9);
        assertThat(produit.getStock()).isEqualTo(15);
        assertThat(produit.getCodeInterne()).isNull();
    }
}
