# Étape 1 : Diagramme de cas d'utilisation

> Ce fichier reproduit en **PlantUML** le diagramme du binôme (réalisé sous Astah). Le code de l'application a été aligné sur ce diagramme.

## Pourquoi ce diagramme ?
Il montre **qui** utilise le système et **pour faire quoi**, sans parler de technique. Chaque cas vient d'un ou plusieurs besoins `BF‑xx` du cahier des charges.

## Choix de modélisation
- **Héritage d'acteurs** : *Admin*, *Caissier* et *Serveur* sont tous du *Personnel*. Ils héritent donc de « S'authentifier ».
- **`<<include>>`** : le cas inclus est **toujours** exécuté. La flèche va **du cas de base vers le cas inclus**.
  - *Créer une commande* inclut *Sélectionner une table* et *Ajouter des produits*.
  - *Encaisser une commande* inclut *Vérifier le paiement* et *Générer un ticket*.
- **`<<extend>>`** : le cas qui étend est **optionnel**. La flèche va **du cas optionnel vers le cas de base**.
  - *Imprimer un ticket* étend *Générer un ticket* : le ticket est toujours généré, son impression est un choix.
- Le **Chef** et le **Client** n'apparaissent pas : ils n'utilisent pas l'application.

```plantuml
@startuml cas_utilisation
left to right direction
skinparam packageStyle rectangle

actor "Personnel" as P
actor "Admin" as A
actor "Caissier" as C
actor "Serveur" as S
P <|-- A
P <|-- C
P <|-- S

rectangle "Gestion de caisse d'un restaurant" {
  usecase "S'authentifier" as UC_AUTH
  usecase "Gérer les utilisateurs" as UC_USR
  usecase "Gérer les produits" as UC_PROD
  usecase "Gérer les catégories" as UC_CAT
  usecase "Consulter les statistiques" as UC_STAT
  usecase "Gérer les tables" as UC_TAB
  usecase "Consulter les commandes" as UC_CMD
  usecase "Consulter le menu" as UC_MENU
  usecase "Ouvrir / Fermer la caisse" as UC_CAISSE
  usecase "Encaisser une commande" as UC_ENC
  usecase "Vérifier le paiement" as UC_VERIF
  usecase "Générer un ticket" as UC_GEN
  usecase "Imprimer un ticket" as UC_IMP
  usecase "Créer une commande" as UC_CREER
  usecase "Sélectionner une table" as UC_SEL
  usecase "Ajouter des produits" as UC_AJOUT
  usecase "Modifier une commande" as UC_MODIF
  usecase "Annuler une commande" as UC_ANNUL
}

P --> UC_AUTH

A --> UC_USR
A --> UC_PROD
A --> UC_CAT
A --> UC_STAT
A --> UC_TAB
A --> UC_CMD

C --> UC_CMD
C --> UC_MENU
C --> UC_CAISSE
C --> UC_ENC
C --> UC_GEN
C --> UC_IMP

S --> UC_TAB
S --> UC_CMD
S --> UC_MENU
S --> UC_CREER
S --> UC_MODIF
S --> UC_ANNUL

UC_CREER ..> UC_SEL : <<include>>
UC_CREER ..> UC_AJOUT : <<include>>
UC_ENC ..> UC_VERIF : <<include>>
UC_ENC ..> UC_GEN : <<include>>
UC_IMP ..> UC_GEN : <<extend>>
@enduml
```

> ⚠️ **Correction à reporter dans le fichier Astah** : la flèche `<<extend>>` doit **partir de « Imprimer un ticket »** et pointer vers « Générer un ticket ». Sur la première version, elle était dessinée dans l'autre sens.

## Correspondance cas d'utilisation ↔ code

| Cas d'utilisation | Acteurs | Où dans l'application |
|---|---|---|
| S'authentifier | Personnel | `/login`, `AuthFilter` |
| Gérer les utilisateurs / produits / catégories | Admin | `/admin/utilisateurs`, `/admin/produits`, `/admin/categories` |
| Consulter les statistiques | Admin | `/admin` |
| Gérer les tables | Admin, Serveur | `/admin/tables` (le seul écran admin ouvert au Serveur) |
| Consulter les commandes | Admin, Caissier, Serveur | `/commandes` (écran par statut), `/admin/historique`, `/serveur/mes-commandes` |
| Consulter le menu | Caissier, Serveur | `/menu` |
| Ouvrir / Fermer la caisse | Caissier | `/caisse/session` (entité `SessionCaisse`) |
| Encaisser une commande ⟶ Vérifier le paiement | Caissier | `/caisse/encaisser`, `PaiementService.construire()` |
| Encaisser ⟶ Générer un ticket ⟵ Imprimer un ticket | Caissier | redirection automatique vers `/ticket/client`, bouton *Imprimer* |
| Créer une commande ⟶ Sélectionner une table, Ajouter des produits | Serveur | `/serveur/tables` puis `/serveur/commande?table=…` |
| Modifier / Annuler une commande | Serveur | `/serveur/commande?id=…` |

## Fonctionnalités du code non dessinées

Ces fonctions viennent du cahier des charges. Elles sont dans le code mais pas dans le diagramme. On peut les ajouter au diagramme, ou les présenter comme des détails des cas existants :

| Fonction | Rattachement proposé |
|---|---|
| Gérer le stock (Admin) | nouveau cas, ou détail de *Gérer les produits* |
| Calculatrice (Caissier) | nouveau cas *Utiliser la calculatrice* |
| Partager l'addition, pourboire, rendu de monnaie | `<<extend>>` de *Encaisser une commande* |
| Changer le statut d'une commande (Serveur) | détail de *Modifier une commande* |
| Reçu cuisine et bon de modification | `<<include>>` de *Créer* / *Modifier une commande* |
