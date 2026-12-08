# Rapport de projet : Gestion de caisse pour café / restaurant

**Module** : J2EE, Architecture JEE 1, ENSA Agadir, Université Ibn Zohr
**Binôme** : Idris HFOUD, Abdelilah MANSOURI
**Dépôt GitHub** : https://github.com/idrishfoud/Application-web-JEE-de-gestion-de-caisse
**Rapport complet (PDF)** : [docs/rapport/rapport.pdf](rapport/rapport.pdf)

---

## Sommaire
1. Introduction
2. Analyse des besoins
3. Conception UML
4. Architecture et choix techniques
5. Réalisation
6. Tests
7. Gestion de version (Git / GitHub)
8. Difficultés rencontrées et solutions
9. Limites et perspectives
10. Conclusion

---

## 1. Introduction

Dans un café ou un restaurant, la prise de commande se fait souvent de mémoire ou sur papier. Résultat : des commandes oubliées, des modifications qui n'arrivent pas en cuisine, des erreurs de rendu de monnaie et aucune vision sur l'activité.

Ce projet propose une **application web JEE** qui suit une commande de bout en bout : prise à table (sur le téléphone du serveur), transmission à la cuisine par un reçu imprimé, modifications tracées, encaissement (y compris l'addition partagée) et analyse de l'activité par l'administrateur.

Conformément au sujet, l'application utilise **Servlets + JSP** selon le modèle **MVC**, **Hibernate** pour la persistance (avec création automatique des tables et relations `@OneToMany` / `@ManyToOne`), une base **MySQL**, une conception **UML**, et **Git / GitHub** pour le travail en binôme.

## 2. Analyse des besoins

Le cahier des charges complet se trouve dans `docs/00_cahier_des_charges.md`. En résumé :

- **3 acteurs** : Serveur, Caissier, Administrateur. Le chef et le client sont hors système, car ils n'utilisent pas l'application.
- **34 besoins fonctionnels** numérotés `BF‑xx`.
- **16 règles de gestion** `RG‑xx`, dont les plus structurantes :
  - RG‑03 : une seule commande ouverte par table ;
  - RG‑04 / RG‑05 : modification possible tant que la commande n'est pas payée, et toujours tracée ;
  - RG‑06 : le prix est copié dans la ligne de commande ;
  - RG‑08 / RG‑09 : paiements multiples, pourboire exclu du total, rendu = reçu − montant − pourboire ;
  - RG‑15 / RG‑16 : aucun paiement avant l’ouverture de la caisse ni après sa fermeture ; une caisse fermée ne se rouvre pas.
- **8 besoins non fonctionnels** : sécurité (BCrypt, contrôle d'accès), fiabilité (transactions), ergonomie mobile…

## 3. Conception UML

| Diagramme | Fichier | Rôle |
|---|---|---|
| Cas d'utilisation | `docs/01_cas_utilisation.md` | qui fait quoi, avec héritage d'acteurs, `<<include>>` et `<<extend>>` |
| Descriptions textuelles | `docs/02_descriptions_textuelles.md` | scénarios nominal, alternatifs et d'erreur des 4 cas clés |
| Séquence | `docs/03_sequences.md` | authentification, saisie, modification, encaissement, à travers les couches MVC |
| États | `docs/04_etats_commande.md` | cycle de vie d'une commande |
| Classes | `docs/05_classes.md` | 10 entités, associations, cardinalités et mapping Hibernate |

> *Insérer ici les images des diagrammes, exportées depuis PlantUML.*

### Points de conception importants
- **Composition** Commande → Lignes / Paiements / Modifications : `cascade = ALL, orphanRemoval = true`.
- **Versionnement des modifications** : chaque modification incrémente `Commande.version`, et chaque changement (`ModificationCommande`) porte ce numéro. Le bon de modification imprime **une version**, donc uniquement les différences.
- **Montants calculés, pas stockés** : `getTotal()`, `getResteAPayer()`. Les lignes et les paiements restent la seule source de vérité.
- **`BigDecimal`** pour l'argent, jamais `double`.
- **Désactiver plutôt que supprimer** les utilisateurs, produits et tables qui ont un historique.

## 4. Architecture et choix techniques

### 4.1 Architecture MVC en couches

```
Navigateur (PC caisse / téléphone)
   │ HTTP
TransactionFilter  → ouvre / valide la transaction Hibernate
AuthFilter         → session + rôle
Servlets (C)       → lisent la requête, appellent un service, choisissent la vue
Services (M)       → règles de gestion RG-xx
DAO (M)            → requêtes HQL via la session Hibernate courante
Entités (M)        → @Entity, tables générées par hbm2ddl=update
JSP + JSTL (V)     → affichage, aucune logique métier
```

### 4.2 Technologies

| Choix | Justification |
|---|---|
| Jakarta Servlet 6 / JSP 3.1 / JSTL 3 | imposé, Tomcat 10.1 |
| Hibernate 6.6 | imposé ; annotations JPA ; `hbm2ddl.auto=update` crée les tables |
| MySQL | SGBD relationnel libre, très répandu, inclus dans XAMPP |
| jBCrypt | hash des mots de passe avec sel (BNF‑01) |
| JUnit 5 | tests de la logique métier |
| HTML / CSS / JS natif | pas de framework : application légère, pages mobiles simples |
| Tickets HTML 80 mm + `window.print()` | marche sur imprimante thermique comme en PDF, sans pilote spécifique |

### 4.3 Patron « session par requête » (TransactionFilter)
Une transaction Hibernate entoure **toute** la requête HTTP :
- les DAO utilisent `getCurrentSession()` sans gérer `begin` / `commit` ;
- les associations `LAZY` restent lisibles dans les JSP (pas de `LazyInitializationException`) ;
- en cas d'exception, ou si la servlet le demande après une erreur métier, **rollback**. Il n'y a donc jamais de commande à moitié enregistrée (BNF‑05).

### 4.4 Sécurité
- Mots de passe hashés avec **BCrypt**.
- **AuthFilter** sur toutes les URL : sans session, retour à la connexion ; mauvais rôle, erreur **403**.
- Nouvelle session à la connexion (protection contre la fixation de session), cookie `HttpOnly`.
- JSP placées dans `WEB-INF` : elles ne sont pas accessibles directement.
- Échappement des saisies avec `<c:out>` (protection XSS).
- Requêtes HQL **paramétrées** (protection contre l'injection SQL).
- Patron **Post / Redirect / Get** : pas de double paiement si on appuie sur F5.

## 5. Réalisation

> *Insérer ici des captures d'écran de chaque page.*

| Écran | URL | Besoins |
|---|---|---|
| Connexion | `/login` | BF‑01 → BF‑04 |
| Plan des tables | `/serveur/tables` | BF‑10 |
| Saisie / modification | `/serveur/commande` | BF‑11, BF‑13, BF‑15, BF‑16, BF‑18 |
| Reçu cuisine / bon de modification | `/ticket/cuisine`, `/ticket/modification` | BF‑12, BF‑14 |
| Mes commandes | `/serveur/mes-commandes` | BF‑17 |
| Écran des commandes | `/commandes` | BF‑40 |
| Caisse + calculatrice | `/caisse` | BF‑20, BF‑26 |
| Encaissement | `/caisse/encaisser` | BF‑21 → BF‑25 |
| Ouvrir / Fermer la caisse | `/caisse/session` | BF‑27 |
| Menu | `/menu` | BF‑29 |
| Statistiques | `/admin` | BF‑35, BF‑37 → BF‑39 |
| CRUD | `/admin/categories`, `/produits`, `/tables`, `/utilisateurs` | BF‑30 → BF‑33 |
| Stock | `/admin/stock` | BF‑34, BF‑35 |
| Historique et détail | `/admin/historique`, `/commandes/detail` | BF‑36 |

### Algorithme clé : la modification d'une commande
`CommandeService.appliquerQuantites()` compare les nouvelles quantités aux anciennes, **produit par produit** :
1. **Validation complète d'abord** (quantités ≥ 0, produit disponible, stock suffisant). Si une règle échoue, rien n'a été modifié.
2. Pour chaque différence `delta` : mise à jour de la ligne (création, modification ou suppression), ajustement du stock avec un `MouvementStock`, et ajout d'une `ModificationCommande` « +2 Coca » sous la nouvelle version.
3. Si des produits ont été **ajoutés** à une commande déjà prête ou servie, elle repasse à `EN_PREPARATION`.

### Statistiques
Les agrégations utilisent du **HQL** avec `group by`, `sum` et `count` (`StatistiqueDao`) : top produits, consommation par catégorie, pourboires par serveur, modifications et annulations par serveur. L'évolution jour par jour est agrégée en Java, pour inclure les jours sans vente. Les comparaisons jour / semaine / mois calculent la variation en %.

## 6. Tests

- **23 tests unitaires JUnit 5** (`mvn test`), sans base de données :
  - `CommandeServiceTest` : totaux, copie du prix, différences tracées, stock, validation avant modification, retour en préparation ;
  - `PaiementServiceTest` : rendu de monnaie, pourboire exclu, addition partagée, montants refusés, variation en % ;
  - `StatutCommandeTest` : transitions du diagramme d’états, règles d’accès par rôle ;
  - `SessionCaisseTest` : ouverture / fermeture, espèces attendues.
- **Tests manuels** des scénarios des descriptions textuelles (étape 2). *Compléter avec un tableau : scénario, résultat attendu, résultat obtenu.*

## 7. Gestion de version

- Dépôt GitHub partagé par le binôme.
- Une branche par fonctionnalité (`feature/authentification`, `feature/commande`…), fusionnée dans `main` par *pull request*.
- Messages de commit explicites : `feat: encaissement avec addition partagée`, `fix: …`, `docs: …`.
- *Insérer une capture du graphe des commits.*

## 8. Difficultés rencontrées et solutions

| Difficulté | Solution |
|---|---|
| Modifier une commande déjà en cuisine sans perdre l'information pour le chef | versionnement des modifications et bon qui n'imprime que les différences |
| `LazyInitializationException` dans les JSP | patron *session par requête* (TransactionFilter) |
| Erreurs d'arrondi sur les montants | `BigDecimal` partout, `RoundingMode` explicite |
| Historique faussé quand un prix change | copie du prix dans `LigneCommande` (RG‑06) |
| Ordre d'exécution des filtres (transaction avant authentification) | déclaration des filtres dans `web.xml` plutôt que par annotations |
| JSTL ne formate pas `java.time.LocalDateTime` | méthodes `get…Texte()` dans les entités (classe `Formats`) |
| Deux serveurs ouvrent la même table en même temps | vérification RG‑03 côté service avant la création |
| Supprimer un produit ou une table qui a un historique | refus, avec proposition de le désactiver |
| Statistiques vides pour la démonstration | jeu de données de 60 jours généré au premier démarrage (graine fixe) |

## 9. Limites et perspectives

- Le paiement par carte est **enregistré**, pas traité (pas de connexion à un terminal de paiement).
- Pas de remboursement : une commande déjà partiellement payée ne peut pas être annulée.
- Le rafraîchissement de l'écran des commandes est périodique (20 s). On pourrait le rendre instantané avec des **WebSockets**.
- Le stock est géré par produit. On pourrait ajouter des **recettes** (un plat consomme des ingrédients).
- Pour la production, il faudrait un pool de connexions (HikariCP), HTTPS, et des tests d'intégration avec une base de test.

## 10. Conclusion

Le projet couvre tous les points du sujet (Servlets / JSP en MVC, Hibernate avec génération des tables et relations, MySQL, authentification, CRUD, UML, Git) et répond à un besoin réel. La principale difficulté métier, la modification d'une commande déjà en cuisine, a été résolue par un **versionnement des modifications**, qui garantit à la fois la traçabilité pour l'administrateur et la clarté pour la cuisine.
