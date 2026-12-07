package ma.example.tprest.config;

import ma.example.tprest.model.Produit;
import ma.example.tprest.repository.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDatabase(ProduitRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Produit p1 = new Produit("PC Portable Gamer", 1299.99, 10, "INT-001");
                Produit p2 = new Produit("Souris Ergonomique", 49.90, 45, "INT-002");
                Produit p3 = new Produit("Ecran 4K 28 pouces", 349.50, 20, "INT-003");
                repository.saveAll(List.of(p1, p2, p3));
            }
        };
    }
}
