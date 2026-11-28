package com.example.banque;

import com.example.banque.repositories.CompteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureGraphQlTester
class BanqueGraphqlApplicationTests {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private CompteRepository compteRepository;

    @BeforeEach
    void clean() {
        compteRepository.deleteAll();
    }

    @Test
    void saveThenQueryCompte() {
        graphQlTester.document("""
                        mutation {
                          saveCompte(compte: {solde: 2000.0, dateCreation: "2024-11-18", type: EPARGNE}) {
                            id
                            solde
                            type
                          }
                        }
                        """)
                .execute()
                .path("saveCompte.solde").entity(Double.class).satisfies(solde -> assertThat(solde).isEqualTo(2000.0))
                .path("saveCompte.type").entity(String.class).isEqualTo("EPARGNE");

        graphQlTester.document("{ allComptes { id solde type } }")
                .execute()
                .path("allComptes").entityList(Object.class).hasSize(1);
    }

    @Test
    void totalSoldeAggregatesRows() {
        graphQlTester.document("""
                        mutation A { saveCompte(compte: {solde: 1000.0, type: COURANT}) { id } }
                        """).execute()                        .path("saveCompte.id").entity(String.class).satisfies(id -> assertThat(id).isNotBlank());
        graphQlTester.document("""
                        mutation B { saveCompte(compte: {solde: 3000.0, type: EPARGNE}) { id } }
                                """).execute().path("saveCompte.id").entity(String.class).satisfies(id -> assertThat(id).isNotBlank());

        graphQlTester.document("{ totalSolde { count sum average } }")
                .execute()
                .path("totalSolde.count").entity(Integer.class).isEqualTo(2)
                .path("totalSolde.sum").entity(Double.class).isEqualTo(4000.0)
                .path("totalSolde.average").entity(Double.class).isEqualTo(2000.0);
    }

    @Test
    void unknownCompteRaisesGraphQlError() {
        graphQlTester.document("{ compteById(id: 42) { id } }")
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).isNotEmpty()
                        .allSatisfy(error -> assertThat(error.getMessage()).contains("Compte 42 not found")));
    }
}
