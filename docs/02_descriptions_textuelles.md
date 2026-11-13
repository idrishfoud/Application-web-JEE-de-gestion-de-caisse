# Étape 2 : Descriptions textuelles des cas d'utilisation

## Pourquoi ?
Le diagramme dit **quoi**. La description textuelle dit **comment**, étape par étape, y compris quand ça se passe mal (scénarios alternatifs et d'erreur). C'est la base des diagrammes de séquence et des tests.

On décrit les 4 cas les plus importants.

---

## CU‑01 : S'authentifier

| | |
|---|---|
| **Acteur** | Utilisateur (Serveur, Caissier, Administrateur) |
| **Pré‑condition** | L'utilisateur a un compte actif |
| **Post‑condition** | Une session est ouverte avec le rôle de l'utilisateur |

**Scénario nominal**
1. L'utilisateur ouvre l'application.
2. Le système affiche le formulaire de connexion.
3. L'utilisateur saisit son identifiant et son mot de passe.
4. Le système vérifie l'identifiant et compare le mot de passe avec le hash BCrypt.
5. Le système ouvre une session et redirige vers l'espace du rôle (Admin → tableau de bord, Caissier → caisse, Serveur → plan des tables).

**Scénarios d'erreur**
- **E1** (4) Identifiant ou mot de passe incorrect : message « Identifiant ou mot de passe incorrect », retour en 2. On ne précise pas lequel des deux est faux (sécurité).
- **E2** (4) Compte désactivé : même message (RG‑14).
- **E3** Accès direct à une URL sans session : redirection vers la connexion. Accès à l'espace d'un autre rôle : erreur 403 (BF‑04).

---

## CU‑02 : Saisir une commande

| | |
|---|---|
| **Acteur** | Serveur |
| **Pré‑condition** | Le serveur est connecté, la table est libre |
| **Post‑condition** | Une commande `SAISIE` existe, le stock est décrémenté, le reçu cuisine est imprimé |

**Scénario nominal**
1. Le serveur ouvre le plan des tables.
2. Le système affiche les tables : libres en vert, occupées en orange.
3. Le serveur choisit une table libre.
4. Le système affiche le menu par catégorie (produits disponibles uniquement, RG‑12).
5. Le serveur indique les quantités (boutons + / −) et une remarque éventuelle.
6. Le serveur valide.
7. Le système vérifie les règles, crée la commande et ses lignes (prix copiés, RG‑06), décrémente le stock (RG‑11) et passe la table à « occupée ».
8. Le système affiche le **reçu cuisine** prêt à imprimer.
9. Le serveur imprime le reçu et le porte au chef, puis passe la commande à `EN_PREPARATION`.

**Scénarios alternatifs**
- **A1, mode dégradé** (1) L'appareil du serveur ne fonctionne pas : le serveur se connecte **avec son propre compte** sur le PC de caisse et déroule le même scénario.
- **A2** (3) La table est occupée : le système ouvre la commande existante en **modification** (CU‑03).

**Scénarios d'erreur**
- **E1** (7) Aucun produit choisi : « La commande est vide ».
- **E2** (7) Stock insuffisant pour un produit suivi : « Stock insuffisant pour *X* (reste *n*) », retour en 5.
- **E3** (7) Une autre commande vient d'être ouverte sur la table (deux serveurs en même temps) : « La table *n* a déjà une commande ouverte » (RG‑03).

---

## CU‑03 : Modifier une commande

| | |
|---|---|
| **Acteur** | Serveur |
| **Pré‑condition** | La commande n'est ni `PAYEE` ni `ANNULEE` (RG‑04) |
| **Post‑condition** | Lignes mises à jour, stock ajusté, modifications tracées, bon de modification imprimé |

**Scénario nominal**
1. Le client demande un changement (ou le serveur corrige une erreur de saisie ou un oubli).
2. Le serveur ouvre la commande de la table.
3. Le système affiche le menu avec les quantités actuelles pré‑remplies.
4. Le serveur change les quantités et valide.
5. Le système calcule la **différence** produit par produit (avant → après).
6. Pour chaque différence, le système met à jour la ligne, ajuste le stock et enregistre une `ModificationCommande` (auteur, date, « +1 Café »…) sous un **nouveau numéro de version** (RG‑05).
7. Si la commande était `PRETE` ou `SERVIE` et que des produits ont été **ajoutés**, elle repasse à `EN_PREPARATION`.
8. Le système affiche le **bon de modification**, qui ne contient que les changements de cette version.
9. Le serveur l'imprime et le porte au chef.

**Scénarios alternatifs**
- **A1** (5) Aucune différence : « Aucune modification », pas de bon.
- **A2** (4) Toutes les quantités sont mises à 0 : le système propose d'**annuler** la commande (CU Annuler, motif obligatoire).

**Scénarios d'erreur**
- **E1** Commande déjà payée ou annulée : modification refusée.
- **E2** Stock insuffisant pour un ajout : refus avec message.

---

## CU‑04 : Encaisser une commande

| | |
|---|---|
| **Acteur** | Caissier |
| **Pré‑condition** | La commande n'est ni `PAYEE` ni `ANNULEE`, et la caisse du jour est ouverte (RG‑15, RG‑16) |
| **Post‑condition** | Paiement(s) enregistré(s). Si tout est payé : commande `PAYEE` et table libérée |

**Scénario nominal**
1. Le caissier ouvre la liste des commandes à encaisser.
2. Il choisit une commande.
3. Le système affiche le détail, le total, le déjà payé et le **reste à payer**.
4. Le caissier saisit le montant, le mode (espèces / carte), le montant reçu (espèces) et le pourboire.
5. Le système vérifie le paiement, calcule le **rendu** = reçu − montant − pourboire (RG‑09) et l'enregistre. Le pourboire est attribué au serveur de la commande (RG‑10).
6. Si Σ paiements ≥ total, la commande passe à `PAYEE` et la table est libérée (RG‑08).
7. Si la commande est soldée, le système **génère le ticket client** (include) ; le caissier peut l’imprimer (extend).

**Scénarios alternatifs**
- **A1, addition partagée** (4) Le caissier choisit « partager en *N* » : le système propose *reste / N* comme montant. Les étapes 4 à 6 se répètent pour chaque personne jusqu'au paiement complet.
- **A2** (4) Paiement par carte : le montant reçu n'est pas demandé, le rendu vaut 0.

**Scénarios d'erreur**
- **E1** (5) Montant ≤ 0 ou supérieur au reste à payer : refus.
- **E2** (5) Espèces : montant reçu < montant + pourboire, refus avec « Montant reçu insuffisant ».
- **E3** Caisse pas encore ouverte, ou déjà fermée : refus.
