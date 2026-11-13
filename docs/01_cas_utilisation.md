# Étape 1 : Diagramme de cas d'utilisation

> Les diagrammes sont écrits en **PlantUML**. Pour les voir : plugin *PlantUML Integration* d'IntelliJ, extension VS Code *PlantUML*, ou copier le bloc sur https://www.plantuml.com/plantuml.

## Pourquoi ce diagramme ?
Il montre **qui** utilise le système et **pour faire quoi**, sans parler de technique. C'est le premier diagramme du rapport. Chaque cas vient d'un ou plusieurs besoins `BF‑xx` du cahier des charges.

## Choix de modélisation
- **Héritage d'acteurs** : *Serveur*, *Caissier* et *Administrateur* sont tous des *Utilisateurs authentifiés*. On fait hériter les trois d'un acteur abstrait, ce qui évite de relier « S'authentifier » trois fois.
- **`<<include>>`** : le cas inclus est **toujours** exécuté. Exemple : *Saisir une commande* inclut toujours *Imprimer le reçu cuisine*.
- **`<<extend>>`** : le cas étendu est **optionnel**. Exemple : *Encaisser* est étendu par *Partager l'addition* et *Enregistrer un pourboire*.
- Le **Chef** et le **Client** n'apparaissent pas : ils n'utilisent pas l'application.

```plantuml
@startuml cas_utilisation
left to right direction
skinparam packageStyle rectangle
skinparam actorStyle awesome

actor "Utilisateur" as U
actor "Serveur" as S
actor "Caissier" as C
actor "Administrateur" as A
U <|-- S
U <|-- C
U <|-- A

rectangle "Gestion de caisse" {
  usecase "S'authentifier" as UC_AUTH
  usecase "Consulter l'écran\ndes commandes" as UC_ECRAN

  usecase "Consulter le plan des tables" as UC_TABLES
  usecase "Saisir une commande" as UC_SAISIR
  usecase "Modifier une commande" as UC_MODIF
  usecase "Annuler une commande" as UC_ANNUL
  usecase "Changer le statut\nd'une commande" as UC_STATUT
  usecase "Imprimer le reçu cuisine" as UC_RECU
  usecase "Imprimer le bon\nde modification" as UC_BON

  usecase "Encaisser une commande" as UC_ENC
  usecase "Partager l'addition" as UC_SPLIT
  usecase "Enregistrer un pourboire" as UC_TIP
  usecase "Calculer le rendu\nde monnaie" as UC_RENDU
  usecase "Imprimer le ticket client" as UC_TICKET
  usecase "Utiliser la calculatrice" as UC_CALC
  usecase "Clôturer la journée" as UC_CLOT

  usecase "Gérer les catégories" as UC_CAT
  usecase "Gérer les produits" as UC_PROD
  usecase "Gérer les tables" as UC_TAB
  usecase "Gérer les utilisateurs" as UC_USR
  usecase "Gérer le stock" as UC_STOCK
  usecase "Consulter l'historique" as UC_HIST
  usecase "Consulter les statistiques" as UC_STAT
}

U --> UC_AUTH
U --> UC_ECRAN

S --> UC_TABLES
S --> UC_SAISIR
S --> UC_MODIF
S --> UC_ANNUL
S --> UC_STATUT

UC_SAISIR ..> UC_RECU : <<include>>
UC_MODIF ..> UC_BON : <<include>>

C --> UC_ENC
C --> UC_CALC
C --> UC_CLOT
UC_SPLIT ..> UC_ENC : <<extend>>
UC_TIP ..> UC_ENC : <<extend>>
UC_RENDU ..> UC_ENC : <<extend>>
UC_ENC ..> UC_TICKET : <<include>>

A --> UC_CAT
A --> UC_PROD
A --> UC_TAB
A --> UC_USR
A --> UC_STOCK
A --> UC_HIST
A --> UC_STAT
@enduml
```

## Correspondance cas ↔ besoins

| Cas d'utilisation | Besoins |
|---|---|
| S'authentifier | BF‑01 → BF‑04 |
| Consulter le plan des tables | BF‑10 |
| Saisir une commande (+ reçu cuisine) | BF‑11, BF‑12, BF‑18, BF‑28 |
| Modifier une commande (+ bon) | BF‑13, BF‑14 |
| Annuler une commande | BF‑15 |
| Changer le statut | BF‑16, BF‑17 |
| Encaisser (+ partage, pourboire, rendu, ticket) | BF‑20 → BF‑25 |
| Utiliser la calculatrice | BF‑26 |
| Clôturer la journée | BF‑27 |
| Gérer catégories / produits / tables / utilisateurs | BF‑30 → BF‑33 |
| Gérer le stock | BF‑34, BF‑35 |
| Consulter l'historique | BF‑36 |
| Consulter les statistiques | BF‑37 → BF‑39 |
| Consulter l'écran des commandes | BF‑40 |

> **Mode dégradé (BF‑28)** : ce n'est pas un cas d'utilisation à part. C'est le **même** cas *Saisir une commande*, fait par le Serveur sur le PC de caisse au lieu de son téléphone. Le rapport le présente comme un **scénario alternatif** (voir l'étape 2).
