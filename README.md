# TP 15 : Service GraphQL avec Spring Boot

API GraphQL bancaire (requêtes + mutation) construite avec **Spring for GraphQL**, JPA,
GraphiQL intégré, H2 en développement et MySQL sous Docker Compose.

---

## 1. Schéma GraphQL

```graphql
type Query {
  allComptes: [Compte]
  compteById(id: ID): Compte
  totalSolde: SoldeStats
}

type Mutation {
  saveCompte(compte: CompteRequest): Compte
}

input CompteRequest {
  solde: Float
  dateCreation: String
  type: TypeCompte
}
```

Fichier source : [src/main/resources/graphql/schema.graphqls](src/main/resources/graphql/schema.graphqls).

## 2. Architecture

```text
GraphiQL / client HTTP  ──POST /graphql──▶  CompteControllerGraphQL
                                                  │
                                                  ▼
                                         CompteRepository (JPA)
                                                  │
                                    H2 (dev) / MySQL (Docker)
```

| Composant | Rôle |
| --- | --- |
| `CompteControllerGraphQL` | `@QueryMapping` / `@MutationMapping` |
| `GraphQLExceptionHandler` | Renvoie le message métier dans `errors[].message` |
| `CompteRepository#sumSoldes` | Agrégat JPQL pour `totalSolde` |
| `CompteRequest` | `input` GraphQL typé (record Java) |

## 3. Lancer

```bash
# Local (H2 en mémoire)
mvn spring-boot:run

# Docker (MySQL + phpMyAdmin)
docker compose up -d --build
docker compose ps
```

| URL | Description |
| --- | --- |
| http://localhost:8082/graphiql | Console GraphiQL |
| http://localhost:8082/graphql | Endpoint GraphQL (POST) |
| http://localhost:8081 | phpMyAdmin |

## 4. Exemples

```graphql
mutation {
  saveCompte(compte: {solde: 2000.0, dateCreation: "2024-11-18", type: EPARGNE}) {
    id
    solde
    type
  }
}

query {
  allComptes { id solde dateCreation type }
}

query {
  totalSolde { count sum average }
}
```

Exemple en ligne de commande :

```bash
curl -s http://localhost:8082/graphql \
  -H "Content-Type: application/json" \
  -d '{"query":"{ totalSolde { count sum average } }"}'
```

Un `id` inconnu renvoie une erreur GraphQL explicite :

```json
{ "errors": [ { "message": "Compte 42 not found" } ] }
```

## 5. Tests

```bash
mvn test
```

3 tests avec `GraphQlTester` : mutation + lecture, agrégat `totalSolde`, et gestion d'erreur
sur `compteById`.
