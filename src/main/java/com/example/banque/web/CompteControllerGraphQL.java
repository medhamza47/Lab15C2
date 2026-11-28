package com.example.banque.web;

import com.example.banque.dto.CompteRequest;
import com.example.banque.entities.Compte;
import com.example.banque.repositories.CompteRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Controller
public class CompteControllerGraphQL {

    private final CompteRepository compteRepository;

    public CompteControllerGraphQL(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Compte %s not found", id)));
    }

    @MutationMapping
    public Compte saveCompte(@Argument CompteRequest compte) {
        Compte entity = new Compte(null, compte.solde(), parseDate(compte.dateCreation()), compte.type());
        return compteRepository.save(entity);
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;

        return Map.of("count", (int) count, "sum", sum, "average", average);
    }

    private Date parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return new Date();
        }
        for (String pattern : List.of("yyyy-MM-dd", "yyyy/MM/dd")) {
            try {
                return new SimpleDateFormat(pattern).parse(raw);
            } catch (Exception ignored) {
                // essai du format suivant
            }
        }
        return new Date();
    }
}
