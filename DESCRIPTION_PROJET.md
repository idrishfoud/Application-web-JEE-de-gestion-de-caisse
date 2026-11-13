# Gestion de caisse : application web pour café / restaurant

> Projet noté, module J2EE (Architecture JEE 1), ENSA Agadir, Université Ibn Zohr.
> Réalisé en binôme.

---

## 1. Contexte

Un café / restaurant d'environ **40 tables** veut informatiser la prise de commande, le suivi en cuisine, l'encaissement et l'analyse de son activité.

Aujourd'hui, le serveur prend la commande à la table et la retient ou la note sur papier. Il n'y a ni historique fiable, ni bilan automatique, ni suivi du stock.

## 2. Objectifs du projet (exigences du PDF)

| Exigence du sujet | Ce qu'on fait dans le projet |
|---|---|
| Application web JEE avec **Servlets et JSP** | Toutes les interfaces en JSP, contrôlées par des Servlets |
| **Modélisation UML** | Diagrammes de cas d'utilisation, de séquence, d'états et de classes |
| **MVC** | Modèle = entités Hibernate + services ; Vue = JSP ; Contrôleur = Servlets |
| **Hibernate** (persistance, tables créées automatiquement, relations) | Entités annotées `@Entity`, `hbm2ddl.auto=update`, relations `@OneToMany` / `@ManyToOne` |
| **Base relationnelle** | MySQL |
| **Authentification** | Connexion, rôles (Admin, Caissier, Serveur), filtre de sécurité |
| **CRUD** | Produits, catégories, tables, utilisateurs, stock, commandes |
| **Git / GitHub** en binôme | Dépôt GitHub, branches par fonctionnalité, commits clairs |
| **Rapport détaillé** | Démarche, UML, fonctionnalités, choix techniques, difficultés et solutions |

> ⚠️ **Changement par rapport à notre cadrage** : le sujet impose **Hibernate**. On n'utilise donc pas JDBC « à la main » : la couche d'accès aux données (DAO) passe par Hibernate.

## 3. Les acteurs

| Acteur | Rôle |
|---|---|
| **Administrateur** | gère le menu (catégories, produits, prix), les tables, les utilisateurs, le stock ; consulte les statistiques |
| **Caissier** | encaisse (espèces, carte, addition partagée), rend la monnaie, enregistre le pourboire, utilise la calculatrice, ouvre et ferme la caisse |
| **Serveur** | saisit les commandes (depuis son téléphone ou depuis la caisse), les modifie, imprime le reçu cuisine, suit leurs statuts |
| **Chef (cuisine)** | acteur **hors système** : il reçoit le reçu papier et appelle le serveur à voix haute |
| **Client** | acteur **hors système** : il commande auprès du serveur et paie au caissier |

## 4. Scénario général

1. Le client s'installe à une table.
2. Le serveur prend la commande :
   - **cas normal** : sur son téléphone (pages web mobiles de l'application, en Wi‑Fi) ;
   - **cas dégradé** : l'appareil ne marche pas, il retient la commande et la saisit sur le PC de caisse avec **son propre compte**.
3. La commande arrive dans l'écran des commandes. Le serveur imprime le **reçu cuisine** et le porte au chef.
4. Le chef prépare la commande et appelle le serveur, qui sert la table.
5. **Modification** (erreur de saisie, oubli, changement du client) : possible **même en préparation**. Le système garde l'historique et imprime un **bon de modification** qui ne montre que la différence (`+1 Café`, `−1 Thé`).
6. Le client paie au caissier, en une ou plusieurs fois, en espèces ou par carte, avec ou sans pourboire.
7. Le caissier **ouvre la caisse** le matin (fond de caisse) et la **ferme** le soir, ce qui fige le bilan du jour. L'admin consulte les statistiques.

## 5. Fonctionnalités

### 5.1 Communes
- Authentification (login / mot de passe hashé), déconnexion
- Redirection vers l'espace selon le rôle
- Écran des **commandes et de leurs statuts**

### 5.2 Espace Serveur
- Choisir une table et saisir une commande (produits, quantités, remarques)
- Modifier ou annuler une commande, avec un motif
- Imprimer le reçu cuisine et le bon de modification (format ticket 80 mm)
- Changer le statut : Prête, Servie
- Voir ses commandes en cours

### 5.3 Espace Caissier
- Liste des commandes à encaisser
- Encaissement : espèces, carte, **addition partagée** (plusieurs paiements)
- Calcul du rendu de monnaie
- Pourboire (lié au serveur)
- Calculatrice intégrée
- Ticket client
- Ouvrir / fermer la caisse : fond de caisse, bilan du jour (total, par mode de paiement, espèces attendues, pourboires)

### 5.4 Espace Admin
- CRUD : catégories, produits, tables, utilisateurs
- Gestion du stock (quantités, seuil d'alerte, mouvements)
- Statistiques : chiffre d'affaires, plats préférés, consommation, comparaison jour / semaine / mois, pourboires par serveur, nombre de modifications ou annulations

## 6. Règles métier

- **Statuts d'une commande** : `SAISIE → EN_PREPARATION → PRETE → SERVIE → PAYEE`, ou `ANNULEE` (motif obligatoire).
- Une table n'a qu'**une seule commande ouverte** à la fois.
- Toute modification est **tracée** (qui, quand, quoi).
- Une commande est `PAYEE` quand **la somme des paiements ≥ le total**.
- Le pourboire est enregistré par paiement et attribué au **serveur de la commande**.
- Le stock d'un produit diminue à la validation de la commande et remonte en cas d'annulation.
- Seul l'**admin** modifie le menu et les prix. Le prix est **copié** dans la ligne de commande, pour que l'historique reste juste si le prix change plus tard.

## 7. Choix techniques

| Élément | Choix |
|---|---|
| Langage | Java 17 |
| Web | Servlets + JSP + JSTL |
| Persistance | **Hibernate** (annotations JPA) |
| Base de données | MySQL |
| Serveur | Apache Tomcat 10 |
| Build | Maven |
| Versionnement | Git + GitHub |
| Conception | UML (StarUML / Astah / PlantUML) |
| Interface | HTML + CSS simple, pages adaptées au mobile pour le serveur |
| Impression | pages ticket 80 mm (`window.print()`), compatibles imprimante thermique ou PDF |

### Architecture en couches (MVC)

```
Navigateur (PC caisse / téléphone serveur)
        │  HTTP
        ▼
  Filtre d'authentification
        ▼
  Servlets (Contrôleur)  ──►  JSP (Vue)
        ▼
  Services (règles métier)
        ▼
  DAO (Hibernate Session)
        ▼
  Entités @Entity  ◄──►  MySQL
```

### Entités principales (première version)

`Utilisateur` (rôle) · `TableRestaurant` · `Categorie` · `Produit` · `Commande` · `LigneCommande` · `ModificationCommande` · `Paiement` · `MouvementStock` · `SessionCaisse`

Relations principales : Categorie 1─* Produit · TableRestaurant 1─* Commande · Utilisateur(serveur) 1─* Commande · Commande 1─* LigneCommande · Produit 1─* LigneCommande · Commande 1─* Paiement · Commande 1─* ModificationCommande.

## 8. Les étapes à suivre

### Phase 1 : Conception UML
| # | Étape | Livrable |
|---|---|---|
| 0 | Cahier des charges | besoins fonctionnels et non fonctionnels, acteurs, règles métier |
| 1 | Diagramme de cas d'utilisation | un diagramme par espace, ou un diagramme global |
| 2 | Descriptions textuelles | Saisir, Modifier, Encaisser, S'authentifier |
| 3 | Diagrammes de séquence | commande, modification, paiement partagé |
| 4 | Diagramme d'états | cycle de vie de la Commande |
| 5 | Diagramme de classes | entités, attributs, associations, cardinalités |

### Phase 2 : Mise en place
| # | Étape | Livrable |
|---|---|---|
| 6 | Dépôt Git / GitHub | dépôt, `.gitignore`, README, branches, binôme invité |
| 7 | Projet Maven + Tomcat | structure MVC des packages, page d'accueil qui fonctionne |
| 8 | Hibernate + MySQL | `hibernate.cfg.xml`, `HibernateUtil`, entités annotées, tables générées automatiquement |
| 9 | DAO génériques | `GenericDao<T>` (CRUD) + DAO spécifiques |

### Phase 3 : Développement
| # | Étape | Livrable |
|---|---|---|
| 10 | Authentification et rôles | login, session, filtre, espaces par rôle |
| 11 | Admin : CRUD du menu | catégories, produits, tables, utilisateurs |
| 12 | Serveur : saisie de commande | pages mobiles, reçu cuisine |
| 13 | Modification et annulation | historique, bon de modification |
| 14 | Écran des commandes | statuts, rafraîchissement automatique |
| 15 | Caissier : encaissement | paiements multiples, rendu de monnaie, pourboire, calculatrice, ticket |
| 16 | Stock | décrémentation, alertes, mouvements |
| 17 | Ouvrir / Fermer la caisse | session de caisse, bilan du jour |
| 18 | Statistiques admin | requêtes HQL, tableaux et graphiques |

### Phase 4 : Finition et livraison
| # | Étape | Livrable |
|---|---|---|
| 19 | Tests et données de démo | jeu de données, scénarios testés |
| 20 | Rapport | démarche, UML, fonctionnalités, choix techniques, difficultés et solutions, captures d'écran |
| 21 | Livraison | historique GitHub propre, README d'installation |

## 9. Livrables finaux

1. **Code source sur GitHub** avec un historique de commits clair (une branche par fonctionnalité, des messages explicites).
2. **Rapport** contenant les modèles UML, les fonctionnalités, les choix techniques, les difficultés rencontrées et les solutions adoptées.
