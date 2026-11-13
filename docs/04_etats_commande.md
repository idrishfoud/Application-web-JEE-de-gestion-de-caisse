# Étape 4 : Diagramme d'états de la Commande

## Pourquoi ?
La Commande est l'objet central, et elle **change d'état** pendant sa vie. Ce diagramme fixe **quelles transitions sont autorisées**. Dans le code, ces règles sont la méthode `StatutCommande.peutPasserA(...)`, qui est testée unitairement.

```plantuml
@startuml etats_commande
[*] --> SAISIE : serveur valide la commande

SAISIE --> EN_PREPARATION : reçu remis au chef
EN_PREPARATION --> PRETE : chef appelle le serveur
PRETE --> SERVIE : servie à la table

PRETE --> EN_PREPARATION : modification avec ajout
SERVIE --> EN_PREPARATION : modification avec ajout

SAISIE --> PAYEE : Σ paiements ≥ total
EN_PREPARATION --> PAYEE : Σ paiements ≥ total
PRETE --> PAYEE : Σ paiements ≥ total
SERVIE --> PAYEE : Σ paiements ≥ total

SAISIE --> ANNULEE : annulation (motif)
EN_PREPARATION --> ANNULEE : annulation (motif)
PRETE --> ANNULEE : annulation (motif)
SERVIE --> ANNULEE : annulation (motif)

PAYEE --> [*]
ANNULEE --> [*]

note right of SAISIE
  Modification possible
  dans tous les états
  sauf PAYEE et ANNULEE (RG-04)
end note
note bottom of ANNULEE
  Le stock est remis (RG-11).
  Impossible après un paiement partiel.
end note
@enduml
```

## Remarques
- **On peut payer avant d'être servi** : un client pressé peut payer pendant la préparation. C'est pour ça que `PAYEE` est accessible depuis tous les états « ouverts ».
- **Pas d'annulation après un paiement partiel** : sinon il faudrait rembourser, ce qui est hors périmètre. On le précise comme limite dans le rapport.
- `PAYEE` et `ANNULEE` sont des **états finaux** : la table est libérée.
