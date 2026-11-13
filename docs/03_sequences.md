# Étape 3 : Diagrammes de séquence

## Pourquoi ?
Ils montrent **dans quel ordre** les objets s'échangent des messages pour réaliser un cas d'utilisation. On les dessine avec les **vraies couches** de l'architecture MVC (JSP → Servlet → Service → DAO → Base). Ils servent de guide direct pour écrire le code.

> Le `TransactionFilter` ouvre une transaction Hibernate au début de **chaque requête** et la valide (commit) à la fin. Il n'est dessiné qu'une fois pour ne pas alourdir les diagrammes.

## 3.1 S'authentifier

```plantuml
@startuml seq_authentification
actor Utilisateur
participant "login.jsp" as V
participant "LoginServlet" as C
participant "AuthService" as S
participant "UtilisateurDao" as D
database MySQL as DB

Utilisateur -> V : saisit login / mot de passe
V -> C : POST /login
C -> S : authentifier(login, mdp)
S -> D : trouverParLogin(login)
D -> DB : SELECT ... WHERE login = ?
DB --> D : ligne
D --> S : Utilisateur
alt utilisateur trouvé, actif et BCrypt.checkpw OK
  S --> C : Utilisateur
  C -> C : session.setAttribute("utilisateur", u)
  C --> Utilisateur : redirect vers l'espace du rôle
else échec
  S --> C : null
  C --> V : forward + message d'erreur
end
@enduml
```

## 3.2 Saisir une commande

```plantuml
@startuml seq_saisir_commande
actor Serveur
participant "TransactionFilter" as F
participant "CommandeServlet" as C
participant "CommandeService" as S
participant "CommandeDao" as CD
participant "ProduitDao" as PD
database MySQL as DB

Serveur -> F : POST /serveur/commande (table, quantités)
F -> F : beginTransaction()
F -> C : doPost()
C -> S : creer(tableId, serveur, quantites, remarque)
S -> CD : commandeOuverteDeLaTable(tableId)
CD --> S : null (table libre)
loop pour chaque produit avec quantité > 0
  S -> PD : trouver(produitId)
  PD --> S : Produit
  S -> S : vérifier disponible + stock (RG-12, RG-11)
  S -> S : ajouter LigneCommande(prix copié, RG-06)
  S -> S : décrémenter stock + MouvementStock(VENTE)
end
S -> CD : enregistrer(commande)
S --> C : commande
C --> F : redirect /ticket/cuisine?id=...
F -> DB : commit()
F --> Serveur : 302
Serveur -> C : GET /ticket/cuisine?id=...
C --> Serveur : reçu 80 mm + window.print()
@enduml
```

## 3.3 Modifier une commande (cœur du projet)

```plantuml
@startuml seq_modifier_commande
actor Serveur
participant "CommandeServlet" as C
participant "CommandeService" as S
participant "Commande" as CMD
participant "CommandeDao" as CD

Serveur -> C : POST /serveur/commande (id, nouvelles quantités)
C -> S : modifier(id, serveur, quantites, remarque)
S -> CD : trouver(id)
CD --> S : commande
S -> S : vérifier statut ≠ PAYEE/ANNULEE (RG-04)
S -> CMD : version = version + 1
loop pour chaque produit
  S -> S : delta = nouvelleQte - ancienneQte
  alt delta > 0
    S -> S : vérifier stock, décrémenter
    S -> CMD : augmenter / créer la ligne
    S -> CMD : ajouter Modification("+delta Produit", version)
  else delta < 0
    S -> S : remettre en stock
    S -> CMD : diminuer / supprimer la ligne
    S -> CMD : ajouter Modification("-delta Produit", version)
  end
end
opt ajout ET statut ∈ {PRETE, SERVIE}
  S -> CMD : statut = EN_PREPARATION
end
S --> C : version
C --> Serveur : redirect /ticket/modification?id=..&version=..
@enduml
```

## 3.4 Encaisser avec addition partagée

```plantuml
@startuml seq_encaisser
actor Caissier
participant "EncaissementServlet" as C
participant "PaiementService" as S
participant "SessionCaisseDao" as KD
participant "Commande" as CMD
participant "PaiementDao" as PD

loop tant que reste à payer > 0 (une itération par personne)
  Caissier -> C : POST /caisse/encaisser (montant, mode, reçu, pourboire)
  C -> S : payer(commandeId, caissier, montant, mode, recu, pourboire)
  S -> KD : duJour(aujourd'hui)
  KD --> S : session ouverte (sinon refus, RG-15 / RG-16)
  S -> CMD : getResteAPayer()
  S -> S : vérifier 0 < montant ≤ reste
  S -> S : rendu = recu - montant - pourboire (≥ 0)
  S -> PD : enregistrer(Paiement)
  alt totalPayé ≥ total
    S -> CMD : statut = PAYEE (RG-08)
  end
  S --> C : paiement (rendu)
  C --> Caissier : affiche rendu + reste
end
Caissier -> C : GET /ticket/client?id=..
@enduml
```
