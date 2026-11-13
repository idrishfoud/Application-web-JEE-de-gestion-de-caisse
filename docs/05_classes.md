# Étape 5 : Diagramme de classes (et modèle de données)

## Pourquoi ?
C'est le diagramme le plus important pour le code. Chaque classe devient une **entité Hibernate** (`@Entity`), et Hibernate **génère les tables automatiquement** (`hbm2ddl.auto=update`), comme le demande le sujet. L'étape 6 (« modèle de la base ») est donc **remplacée** par Hibernate : on ne fait pas de script SQL.

## Diagramme

```plantuml
@startuml classes
skinparam classAttributeIconSize 0
hide empty methods

enum Role { ADMIN\nCAISSIER\nSERVEUR }
enum StatutCommande { SAISIE\nEN_PREPARATION\nPRETE\nSERVIE\nPAYEE\nANNULEE\n--\n+peutPasserA(cible) : boolean\n+estOuverte() : boolean }
enum ModePaiement { ESPECES\nCARTE }
enum TypeMouvement { VENTE\nRETOUR\nREAPPRO\nAJUSTEMENT }

class Utilisateur {
  -id : Long
  -nom : String
  -login : String {unique}
  -motDePasseHash : String
  -role : Role
  -actif : boolean
}
class TableRestaurant {
  -id : Long
  -numero : int {unique}
  -capacite : int
  -active : boolean
}
class Categorie {
  -id : Long
  -nom : String {unique}
}
class Produit {
  -id : Long
  -nom : String
  -prix : BigDecimal
  -disponible : boolean
  -suiviStock : boolean
  -quantiteStock : int
  -seuilAlerte : int
  +enAlerte() : boolean
}
class Commande {
  -id : Long
  -statut : StatutCommande
  -dateCreation : LocalDateTime
  -remarque : String
  -motifAnnulation : String
  -version : int
  +getTotal() : BigDecimal
  +getTotalPaye() : BigDecimal
  +getResteAPayer() : BigDecimal
  +quantiteDe(produit) : int
}
class LigneCommande {
  -id : Long
  -quantite : int
  -prixUnitaire : BigDecimal
  +getSousTotal() : BigDecimal
}
class ModificationCommande {
  -id : Long
  -date : LocalDateTime
  -version : int
  -description : String
}
class Paiement {
  -id : Long
  -date : LocalDateTime
  -mode : ModePaiement
  -montant : BigDecimal
  -montantRecu : BigDecimal
  -renduMonnaie : BigDecimal
  -pourboire : BigDecimal
}
class MouvementStock {
  -id : Long
  -date : LocalDateTime
  -type : TypeMouvement
  -quantite : int
}
class SessionCaisse {
  -id : Long
  -jour : LocalDate {unique}
  -dateOuverture : LocalDateTime
  -fondDeCaisse : BigDecimal
  -dateFermeture : LocalDateTime [0..1]
  -nbCommandes : int
  -nbAnnulations : int
  -totalEspeces : BigDecimal
  -totalCarte : BigDecimal
  -totalPourboires : BigDecimal
  +getTotalVentes() : BigDecimal
  +getEspecesAttendues() : BigDecimal
  +isOuverte() : boolean
}

Utilisateur --> Role
Commande --> StatutCommande
Paiement --> ModePaiement
MouvementStock --> TypeMouvement

Categorie "1" -- "0..*" Produit : contient >
TableRestaurant "1" -- "0..*" Commande : < concerne
Utilisateur "1" -- "0..*" Commande : < prise par (serveur)
Commande "1" *-- "1..*" LigneCommande : lignes
Produit "1" -- "0..*" LigneCommande : < porte sur
Commande "1" *-- "0..*" ModificationCommande : historique
Utilisateur "1" -- "0..*" ModificationCommande : < auteur
Commande "1" *-- "0..*" Paiement : paiements
Utilisateur "1" -- "0..*" Paiement : < encaissé par
Produit "1" -- "0..*" MouvementStock
Utilisateur "1" -- "0..*" MouvementStock : < fait par
Utilisateur "1" -- "0..*" SessionCaisse : < ouverte par
Utilisateur "0..1" -- "0..*" SessionCaisse : < fermée par
@enduml
```

## Explications des choix

| Choix | Pourquoi |
|---|---|
| **Composition** (◆) Commande → Lignes / Modifications / Paiements | ces objets n'existent pas sans leur commande. En Hibernate : `@OneToMany(mappedBy="commande", cascade=ALL, orphanRemoval=true)` |
| `prixUnitaire` dans `LigneCommande` | RG‑06 : l'historique ne change pas si le prix du produit change |
| `version` dans `Commande` et `ModificationCommande` | chaque modification incrémente la version. Le **bon de modification** affiche les modifications d'**une** version, donc seulement les différences |
| `BigDecimal` pour l'argent | `double` fait des erreurs d'arrondi (0.1 + 0.2 ≠ 0.3). Jamais de `double` pour de l'argent |
| `getTotal()` calculé, pas stocké | une seule source de vérité : les lignes. Pas de risque d'incohérence |
| `MouvementStock` | trace chaque entrée et sortie de stock (qui, quand, pourquoi) au lieu de modifier une quantité sans trace |
| `SessionCaisse.jour` unique, `dateFermeture` vide tant que la caisse est ouverte | cas « Ouvrir / Fermer la caisse » : une session par jour (RG‑15, RG‑16) ; le fond de caisse permet de calculer les espèces attendues dans le tiroir |
| `TableRestaurant` et pas `Table` | `TABLE` est un mot réservé SQL |
| `actif` / `active` / `disponible` | on **désactive** au lieu de supprimer, pour ne pas casser l'historique (RG‑14) |

## Correspondance avec les annotations Hibernate

| UML | Hibernate |
|---|---|
| Classe | `@Entity @Table(name="...")` |
| `id` | `@Id @GeneratedValue(strategy = IDENTITY)` |
| `{unique}` | `@Column(unique = true)` |
| Énumération | `@Enumerated(EnumType.STRING)` (le nom est stocké, pas la position, plus robuste) |
| `"1" -- "0..*"` côté plusieurs | `@ManyToOne(optional = false) @JoinColumn(...)` |
| `"1" -- "0..*"` côté un | `@OneToMany(mappedBy = "...")` |

## Tables générées (étape 6)

`utilisateur`, `table_restaurant`, `categorie`, `produit`, `commande`, `ligne_commande`, `modification_commande`, `paiement`, `mouvement_stock`, `session_caisse`. Chaque `@ManyToOne` crée une **clé étrangère**.
