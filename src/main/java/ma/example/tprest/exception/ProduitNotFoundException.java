package ma.example.tprest.exception;

public class ProduitNotFoundException extends RuntimeException {
    public ProduitNotFoundException(Long id) {
        super("Produit introuvable avec l'id : " + id);
    }

    public ProduitNotFoundException(String message) {
        super(message);
    }
}
