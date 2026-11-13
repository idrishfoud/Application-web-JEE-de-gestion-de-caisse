# Étape 0 : Cahier des charges

**Projet** : Gestion de caisse pour café / restaurant
**Module** : J2EE, Architecture JEE 1, ENSA Agadir
**Version** : 1.0

---

## 1. Présentation

### 1.1 Contexte
Un café / restaurant d'environ **40 tables** gère aujourd'hui ses commandes de mémoire ou sur papier. Il n'y a ni historique fiable, ni suivi du stock, ni bilan automatique.

### 1.2 Problèmes actuels
- Commandes oubliées ou mal transmises à la cuisine
- Modifications de commande non tracées, ce qui crée des litiges et des pertes
- Calcul de l'addition et du rendu de monnaie fait à la main, donc des erreurs
- Aucune vision sur les ventes, les produits populaires ou le stock

### 1.3 Objectif
Fournir une **application web** qui couvre tout le cycle d'une commande, de la prise à table jusqu'à l'encaissement et à l'analyse, accessible depuis le PC de caisse et depuis le téléphone des serveurs.

## 2. Périmètre

### Inclus
Prise de commande, modification et annulation, reçus cuisine, suivi des statuts, encaissement (multi‑paiement, pourboire), stock simple, ouverture et fermeture de la caisse, statistiques, gestion du menu et des utilisateurs.

### Hors périmètre
- Paiement en ligne / connexion réelle à un terminal bancaire (on **enregistre** seulement qu'un paiement a été fait par carte)
- Réservation de tables
- Livraison et commande en ligne par le client
- Comptabilité et fiscalité avancées
- Écran pour la cuisine (le chef utilise le reçu papier)

## 3. Acteurs

| Acteur | Type | Description |
|---|---|---|
| **Administrateur** | principal | gère la configuration (menu, tables, utilisateurs, stock) et consulte les statistiques |
| **Caissier** | principal | ouvre et ferme la caisse, encaisse les commandes |
| **Serveur** | principal | saisit, modifie et suit les commandes |
| Chef (cuisine) | hors système | reçoit les reçus imprimés |
| Client | hors système | commande et paie, sans jamais utiliser l'application |

> 💡 **Pourquoi le Chef et le Client sont « hors système » ?** En UML, un acteur est quelqu'un qui **interagit directement** avec l'application. Le chef ne touche jamais au logiciel, il lit un papier. Il n'apparaîtra donc pas dans le diagramme de cas d'utilisation.

## 4. Besoins fonctionnels

Chaque besoin a un identifiant (`BF‑xx`), qu'on réutilisera dans les cas d'utilisation, les tests et le rapport.

### 4.1 Authentification (tous)
| ID | Besoin |
|---|---|
| BF‑01 | L'utilisateur se connecte avec un identifiant et un mot de passe |
| BF‑02 | Après connexion, il est redirigé vers l'espace de son rôle |
| BF‑03 | L'utilisateur se déconnecte |
| BF‑04 | Un utilisateur ne peut pas accéder aux pages d'un autre rôle |

### 4.2 Espace Serveur
| ID | Besoin |
|---|---|
| BF‑10 | Voir le plan des tables (libre / occupée) |
| BF‑11 | Créer une commande pour une table : produits, quantités, remarque (ex. « sans sucre ») |
| BF‑12 | Imprimer le **reçu cuisine** de la commande |
| BF‑13 | Modifier une commande (ajouter, retirer, changer une quantité), **même en préparation** |
| BF‑14 | Imprimer un **bon de modification** qui ne contient que les différences |
| BF‑15 | Annuler une commande avec un motif |
| BF‑16 | Changer le statut d'une commande (En préparation, Prête, Servie) |
| BF‑17 | Voir la liste de ses commandes en cours |
| BF‑18 | Utiliser l'espace depuis un téléphone (pages adaptées au mobile) |

### 4.3 Espace Caissier
| ID | Besoin |
|---|---|
| BF‑20 | Voir les commandes à encaisser |
| BF‑21 | Encaisser une commande en espèces ou par carte |
| BF‑22 | **Partager l'addition** en plusieurs paiements |
| BF‑23 | Calculer automatiquement le rendu de monnaie |
| BF‑24 | Enregistrer un pourboire |
| BF‑25 | Imprimer le ticket client |
| BF‑26 | Utiliser une calculatrice intégrée |
| BF‑27 | **Ouvrir la caisse** le matin avec un fond de caisse, et la **fermer** le soir : total des ventes, total par mode de paiement, espèces attendues, pourboires, nombre de commandes |
| BF‑29 | Consulter le **menu** (produits, prix, disponibilité) : caissier et serveur |
| BF‑28 | Saisir une commande à la place d'un serveur (**mode dégradé**), avec le compte du serveur |

### 4.4 Espace Admin
| ID | Besoin |
|---|---|
| BF‑30 | CRUD des **catégories** |
| BF‑31 | CRUD des **produits** (nom, prix, catégorie, disponible oui/non) |
| BF‑32 | CRUD des **tables** (numéro, capacité) : admin et serveur |
| BF‑33 | CRUD des **utilisateurs** (nom, identifiant, rôle, actif) |
| BF‑34 | Gérer le **stock** : quantité, seuil d'alerte, réapprovisionnement |
| BF‑35 | Voir les alertes de stock bas |
| BF‑36 | Consulter l'historique des commandes et de leurs modifications |
| BF‑37 | Statistiques : chiffre d'affaires par jour / semaine / mois et comparaison entre périodes |
| BF‑38 | Statistiques : produits les plus vendus, consommation par catégorie |
| BF‑39 | Statistiques : pourboires par serveur, nombre de modifications ou annulations par serveur |

### 4.5 Commun
| ID | Besoin |
|---|---|
| BF‑40 | Écran des commandes avec leurs statuts, rafraîchi automatiquement |

## 5. Règles de gestion

| ID | Règle |
|---|---|
| RG‑01 | Statuts d'une commande : `SAISIE → EN_PREPARATION → PRETE → SERVIE → PAYEE` |
| RG‑02 | Une commande peut passer à `ANNULEE` tant qu'elle n'est pas `PAYEE` et qu'aucun paiement partiel n'a été fait. Le motif est obligatoire |
| RG‑03 | Une table n'a qu'**une seule commande ouverte** (non payée, non annulée) à la fois |
| RG‑04 | Une commande `PAYEE` ou `ANNULEE` ne peut plus être modifiée |
| RG‑05 | Chaque modification enregistre : l'auteur, la date et heure, et le détail (avant / après) |
| RG‑06 | Le **prix unitaire est copié** dans la ligne de commande au moment de la saisie |
| RG‑07 | Total de la commande = Σ (quantité × prix unitaire) des lignes |
| RG‑08 | La commande devient `PAYEE` quand Σ des paiements ≥ total. Le pourboire n'entre **pas** dans ce calcul |
| RG‑09 | Rendu de monnaie = montant reçu − montant à payer (espèces uniquement) |
| RG‑10 | Le pourboire est attribué au **serveur** de la commande |
| RG‑11 | Le stock d'un produit suivi diminue quand la commande (ou un ajout) est enregistrée, et remonte si une ligne est retirée ou si la commande est annulée |
| RG‑12 | Un produit indisponible ou en rupture ne peut pas être commandé |
| RG‑13 | Seul l’admin modifie le menu, les prix et les utilisateurs. Les tables sont gérées par l’admin et le serveur |
| RG‑14 | Un utilisateur désactivé ne peut plus se connecter. On ne supprime jamais un utilisateur qui a des commandes |
| RG‑15 | Une session de caisse par jour. Une caisse fermée ne peut plus recevoir de paiements ni être rouverte. On ne peut fermer que s’il ne reste aucune commande ouverte |
| RG‑16 | Aucun paiement tant que la caisse du jour n’est pas ouverte |

## 6. Besoins non fonctionnels

| ID | Catégorie | Besoin |
|---|---|---|
| BNF‑01 | Sécurité | Mots de passe **hashés** (BCrypt), jamais en clair |
| BNF‑02 | Sécurité | Contrôle d'accès par rôle sur **chaque** URL (filtre) |
| BNF‑03 | Ergonomie | Interface simple et lisible, gros boutons pour le serveur sur mobile |
| BNF‑04 | Performance | Une page s'affiche en moins de 2 s sur le réseau local |
| BNF‑05 | Fiabilité | Aucune donnée de vente ne doit être perdue (transactions Hibernate) |
| BNF‑06 | Portabilité | Fonctionne sur un navigateur récent (PC et téléphone) |
| BNF‑07 | Maintenabilité | Architecture MVC en couches, code organisé en packages |
| BNF‑08 | Traçabilité | Historique Git clair, avec des commits par fonctionnalité |

## 7. Contraintes (imposées par le sujet)

- Java EE : **Servlets + JSP**
- **Hibernate** pour la persistance, avec génération automatique des tables et relations `@OneToMany` / `@ManyToOne`
- Base de données relationnelle : **MySQL**
- Modélisation **UML**
- Architecture **MVC**
- **Git + GitHub**, travail en binôme
- Livrables : code source sur GitHub + rapport

## 8. Glossaire

| Terme | Définition |
|---|---|
| Commande | ensemble des produits demandés par une table, du moment où elle est saisie jusqu'au paiement |
| Ligne de commande | un produit + une quantité + un prix unitaire dans une commande |
| Reçu cuisine | ticket imprimé que le serveur porte au chef |
| Bon de modification | ticket imprimé qui ne montre que les changements apportés à une commande |
| Addition partagée | paiement d'une commande en plusieurs fois (plusieurs clients ou modes de paiement) |
| Mode dégradé | saisie au PC de caisse quand l'appareil du serveur ne fonctionne pas |
| Session de caisse | période entre l’ouverture (avec le fond de caisse) et la fermeture de la caisse ; la fermeture fige le bilan du jour |
