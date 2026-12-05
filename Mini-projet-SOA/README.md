# SangLink — Gestion d'une banque de sang régionale (SOA : XML, SOAP, REST)

Mini-projet *Architecture SOA et services web* — LSI3, FSS Sfax, 2026-2027.

SangLink relie le **Centre régional de transfusion sanguine** et les **hôpitaux** de la région :

- le centre gère ses **donneurs** et ses **poches de sang** (service REST + MySQL) ;
- les hôpitaux interrogent un service de **règles transfusionnelles** (compatibilité ABO/Rhésus, éligibilité au don) exposé en **SOAP** avec un contrat WSDL ;
- une **interface Swing** consomme les deux services et les combine (demande d'un hôpital → groupes compatibles via SOAP → poches disponibles via REST → réservation via REST).

## Structure du dépôt

| Dossier | Contenu | Partie de l'énoncé |
|---|---|---|
| `xml-banque-sang/` | `banque-sang.xml`, `banque-sang.xsd`, `banque-sang-invalide.xml`, validation JAXP + 11 requêtes XPath | A1 |
| `soap-compatibilite/` | Service SOAP Jakarta XML Web Services + JAXB (couches `model`, `metier`, `service`, `serveur`), SOAP Fault | A3 |
| `rest-banque-sang/` | Service REST JAX-RS (Jersey) + JPA/Hibernate + MySQL, CRUD complet (couches `model`, `dao`, `metier`, `service`) | B1, B2 |
| `client-gui/` | Interface graphique Swing : proxy SOAP généré par `wsimport` + client REST JAX-RS | B3 |
| `database/banque_sang.sql` | Création de la base + jeu de données de test | Livrable 1 |
| `docs/` | Collection Postman, requêtes SoapUI, script de la vidéo, fiche de feedback | B4, tests |

## Prérequis

Java 17, Maven, IntelliJ IDEA, MySQL (XAMPP convient), Tomcat 10.1, SoapUI, Postman.

## Installation et lancement (dans cet ordre)

### 1. Base de données

```bash
mysql -u root -p < database/banque_sang.sql
```

(ou phpMyAdmin → onglet SQL → coller le script). Identifiants utilisés : `root` / mot de passe vide (XAMPP).
Pour un autre mot de passe : `rest-banque-sang/src/main/resources/META-INF/persistence.xml`.

### 2. Partie XML (A1)

Ouvrir `xml-banque-sang` dans IntelliJ et exécuter `xml.BanqueSangXml`.
Le programme valide `banque-sang.xml` (valide) et `banque-sang-invalide.xml` (8 erreurs attendues), puis exécute les requêtes XPath.

### 3. Service SOAP (A3)

Ouvrir `soap-compatibilite`, exécuter `serveur.ServeurJWS`.

- WSDL : <http://localhost:8686/CompatibiliteWS?wsdl>
- XSD généré : <http://localhost:8686/CompatibiliteWS?xsd=1>
- Démonstration JAXB seule : exécuter `serveur.DemoJaxb`.
- Tests SoapUI : nouveau projet SOAP avec l'URL du WSDL, requêtes dans `docs/soapui-requetes.md`.

### 4. Service REST (B1, B2)

```bash
cd rest-banque-sang
mvn clean package
```

Copier `target/sanglink-rest.war` dans `webapps` de Tomcat 10, démarrer Tomcat.
URL de base : <http://localhost:8080/sanglink-rest/api>. Tests : importer `docs/SangLink.postman_collection.json` dans Postman.

### 5. Interface graphique (B3)

Le serveur SOAP doit être lancé (wsimport lit le WSDL).

```bash
cd client-gui
mvn clean jaxws:wsimport compile
mvn exec:java
```

ou exécuter `client.SangLinkApp` dans IntelliJ après `mvn jaxws:wsimport`.

## Service SOAP — opérations

| Opération | Paramètres | Retour (objet JAXB) |
|---|---|---|
| `verifierCompatibilite` | groupeDonneur, groupeReceveur, typeProduit | `ResultatCompatibilite` |
| `groupesDonneursCompatibles` | groupeReceveur, typeProduit | liste de groupes |
| `verifierEligibilite` | dateNaissance, sexe, poids, dateDernierDon | `Eligibilite` |

Une donnée invalide (ex. groupe `C+`) produit un **SOAP Fault** (`DonneeInvalideFault`).

## Service REST — ressources

| Verbe | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/donneurs?groupe=O-` | liste (filtre facultatif) | 200, 400 |
| GET | `/api/donneurs/{id}` | un donneur | 200, 404 |
| GET | `/api/donneurs/{id}/poches` | poches d'un donneur | 200, 404 |
| POST | `/api/donneurs` | créer | 201 (+ Location), 400, 409 |
| PUT | `/api/donneurs/{id}` | modifier | 200, 400, 404, 409 |
| DELETE | `/api/donneurs/{id}` | supprimer | 204, 404, 409 |
| GET | `/api/poches?groupe=&statut=&type=` | liste filtrée | 200, 400 |
| GET | `/api/poches/{id}` | une poche | 200, 404 |
| GET | `/api/poches/stock` | stock disponible par groupe | 200 |
| POST | `/api/poches` | enregistrer une collecte | 201, 400 |
| PUT | `/api/poches/{id}` | modifier (ex. statut `reservee`) | 200, 400, 404 |
| DELETE | `/api/poches/{id}` | supprimer | 204, 404 |

Les erreurs sont renvoyées en JSON : `{"statut": 409, "erreur": "Un donneur avec la CIN 09876543 existe déjà."}`.

## Choix techniques (résumé)

- **SOAP** pour les règles transfusionnelles : service de calcul sans état, partagé par des hôpitaux aux systèmes hétérogènes ; le **WSDL** fixe un contrat strict et les erreurs sont typées (SOAP Fault).
- **REST** pour les données : ressources (donneurs, poches) manipulées par les verbes HTTP, JSON léger, codes de statut, persistance MySQL via JPA/Hibernate.
- **MySQL** : données relationnelles avec contraintes fortes (clé étrangère, UNIQUE, CHECK) indispensables à la traçabilité des poches.
- **Swing** : inclus dans le JDK, aucune installation supplémentaire.

Auteur : Slim Jmal — LSI3.
