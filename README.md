# Gestion de caisse : café / restaurant

Application web **JEE** (Servlets + JSP + Hibernate + MySQL) pour gérer les commandes, la cuisine, l'encaissement et les statistiques d'un café / restaurant d'environ 40 tables.

> Projet noté, module J2EE (Architecture JEE 1), ENSA Agadir.
> Binôme : Idris HFOUD et Abdelilah MANSOURI. Rapport complet : [docs/rapport/rapport.pdf](docs/rapport/rapport.pdf).

## Fonctionnalités

| Espace | Fonctions |
|---|---|
| **Serveur** (téléphone ou PC) | plan des tables, gestion des tables, saisie de commande, modification même en préparation, annulation motivée, statuts, reçu cuisine et bon de modification imprimables |
| **Caissier** | commandes à encaisser, espèces / carte, **addition partagée**, rendu de monnaie, pourboire, calculatrice, ticket client, **ouverture / fermeture de la caisse** (fond de caisse, bilan du jour) |
| **Admin** | CRUD catégories / produits / tables / utilisateurs, stock (réappro, inventaire, alertes), historique, statistiques (jour / semaine / mois, top produits, catégories, pourboires, modifications) |
| **Tous** | authentification, écran des commandes par statut (rafraîchi automatiquement), menu en lecture seule |

## Prérequis

- JDK 17 ou plus
- Maven 3.9 ou plus
- Apache Tomcat **10.1** (Jakarta EE 10)
- MySQL 8 ou MariaDB 10.4+ (par exemple celui de XAMPP)

## Installation

0. **Récupérer le projet** :
   ```bash
   git clone https://github.com/idrishfoud/Application-web-JEE-de-gestion-de-caisse.git
   ```
1. **Démarrer MySQL** (par exemple depuis le panneau XAMPP). La base `gestion_caisse` et ses tables sont créées **automatiquement** au premier démarrage (option `createDatabaseIfNotExist` + Hibernate).
2. **Configurer la connexion**, au choix :
   - modifier `src/main/resources/hibernate.cfg.xml` (par défaut : `root` sans mot de passe, comme XAMPP) ;
   - **ou**, sans toucher au code, définir les variables d'environnement `DB_URL`, `DB_USER`, `DB_PASSWORD` avant de lancer Tomcat.
3. **Construire** :
   ```bash
   mvn package
   ```
4. **Déployer** `target/caisse.war` dans le dossier `webapps/` de Tomcat, puis démarrer Tomcat.
5. Ouvrir **http://localhost:8080/caisse**

Au premier démarrage, l'application crée un jeu de données de démonstration : 40 tables, un menu de 23 produits et **60 jours d'historique**, pour que les statistiques soient parlantes.

### Comptes de démonstration

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `admin123` |
| Caissier | `caissier` | `caisse123` |
| Serveurs | `youssef`, `karim`, `salma` | `serveur123` |

> ⚠️ À changer avant toute utilisation réelle (page *Utilisateurs* de l'admin).

### Utiliser l'application depuis un téléphone
Le PC qui fait tourner Tomcat et le téléphone du serveur doivent être sur le **même Wi‑Fi**. Sur le téléphone, ouvrir `http://<adresse-IP-du-PC>:8080/caisse` (adresse IP donnée par `ipconfig`).

### Dépannage

**« The driver manager is not properly initialized » / accès refusé à MySQL.** Un autre MySQL occupe souvent le port 3306 (par exemple le service Windows *MySQL80*, installé à part, avec un mot de passe root). Deux solutions :
- donner son mot de passe à l'application : variable `DB_PASSWORD` avant de lancer Tomcat ;
- ou lancer le MySQL de XAMPP sur un autre port et y pointer l'application :
  ```powershell
  C:\xampp\mysql\bin\mysqld.exe --port=3307
  $env:DB_URL="jdbc:mysql://127.0.0.1:3307/gestion_caisse?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Africa/Casablanca"
  C:\chemin\vers\tomcat\bin\catalina.bat run
  ```

**Remettre les données de démonstration à zéro** (avant une soutenance, pour que l'historique finisse à la date du jour) : arrêter Tomcat, exécuter `DROP DATABASE gestion_caisse;` dans MySQL, puis redémarrer Tomcat. ⚠️ Toutes les données sont effacées.

**La caisse refuse de se fermer.** C'est voulu (règle métier) : aucune commande ne doit rester ouverte (toutes payées ou annulées) avant la clôture.

## Architecture

```
src/main/java/ma/ensa/caisse/
├── model/     Entités Hibernate (@Entity) + énumérations       → M
├── dao/       Accès aux données (HQL), GenericDao<T>            → M
├── service/   Règles métier (RG-xx du cahier des charges)       → M
├── web/       Servlets (contrôleurs) + filtres                  → C
└── util/      HibernateUtil, données initiales, formats
src/main/webapp/WEB-INF/jsp/                     Vues JSP + JSTL → V
docs/                                            Conception UML et rapport
```

## Tests

```bash
mvn test
```
23 tests unitaires : calcul des totaux, différences de modification, stock, rendu de monnaie, diagramme d'états, contrôle d'accès.

## Documentation

| Document | Contenu |
|---|---|
| [docs/00_cahier_des_charges.md](docs/00_cahier_des_charges.md) | besoins, règles de gestion |
| [docs/01_cas_utilisation.md](docs/01_cas_utilisation.md) | diagramme de cas d'utilisation |
| [docs/02_descriptions_textuelles.md](docs/02_descriptions_textuelles.md) | scénarios détaillés |
| [docs/03_sequences.md](docs/03_sequences.md) | diagrammes de séquence |
| [docs/04_etats_commande.md](docs/04_etats_commande.md) | cycle de vie d'une commande |
| [docs/05_classes.md](docs/05_classes.md) | diagramme de classes et mapping Hibernate |
| [docs/RAPPORT.md](docs/RAPPORT.md) | rapport du projet |
