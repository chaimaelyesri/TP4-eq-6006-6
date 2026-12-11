# Scénarios de tests pour l'attribution de cabines

### 1. Élaborer la stratégie d'essais pour la fonctionnalité d'attribution de cabines

Pour faciliter la correction, suivez le gabarit ci-dessous.

- Expliquer pourquoi chaque test est dans sa catégorie.
- Expliquer pourquoi une catégorie est vide si c'est le cas.

**TESTS FONCTIONS:**

Ces tests vérifient le comportement d'une seule classe (ou d'un seul composant Vue), en isolation. Les collaborateurs sont remplacés par des mocks (ou des objets simples du domaine). Ils ne dépendent d'aucune ressource externe (pas de serveur, pas de fichier, pas de réseau), ce qui les rend rapides. Ils forment donc la base de la pyramide des tests.

- `CabinsTest`: _Vérifie la logique d'attribution de la classe `Cabins` seule. Les cabines sont attribuées dans leur ordre de priorité, la catégorie de cabine réservée est respectée, les cabines non attribuées ne sont pas retournées, aucune attribution n'est faite sans réservation, et seules les cabines disponibles sont attribuées quand il y a plus de réservations que de cabines. C'est un test fonction parce qu'il teste une seule classe du domaine, sans dépendance externe._
- `BookingDateTimeOrderingStrategyTest`: _Vérifie que la stratégie trie les réservations par date de réservation et ignore le nombre de voyageurs (cas de la liste vide inclus). C'est un test fonction parce qu'il teste une seule stratégie en isolation._
- `TravelersCountOrderingStrategyTest`: _Vérifie que la stratégie trie par nombre de voyageurs décroissant, puis par date de réservation en cas d'égalité. Il reprend aussi l'exemple de l'énoncé (R4, R2, R3, R1). C'est un test fonction parce qu'il teste une seule stratégie en isolation._
- `BookingOrderingStrategyFactoryTest`: _Vérifie que la fabrique retourne la bonne stratégie pour chaque critère. C'est un test fonction parce qu'il teste une seule classe, sans dépendance._
- `CabinAttributionCriteriaTest`: _Vérifie la conversion de `bookingDateTime` et `travelers` en critère, et la levée de `InvalidCabinAttributionCriteriaException` pour un critère invalide ou absent. C'est un test fonction parce qu'il teste une seule énumération du domaine._
- `CruiseTest` (attributeCabins): _Vérifie que `Cruise` ordonne ses réservations avec la stratégie reçue, puis délègue l'attribution à `Cabins`. Les collaborateurs sont mockés, donc c'est un test fonction._
- `BookingTest`, `CruiseBookingsTest`, `CruiseDateTimeTest`: _Vérifient les nouveaux comportements ajoutés à ces classes : le nombre de voyageurs, la comparaison du type de cabine, l'obtention de toutes les réservations et la comparaison de dates. Ce sont des tests fonctions parce que chacun teste une seule classe en isolation._
- `CabinServiceTest`: _Vérifie l'orchestration du service : `CruiseNotFoundException` si la croisière n'existe pas, `InvalidCabinAttributionCriteriaException` si le critère est invalide, et l'attribution avec la stratégie correspondante. Le dépôt, le registre de cabines, la fabrique et l'assembleur sont mockés : c'est donc un test fonction de la couche application._
- `CabinAttributionAssemblerTest`: _Vérifie la conversion des attributions en DTO, en conservant l'ordre et les détails (cabinId, bookingId, category). C'est un test fonction parce qu'il teste une seule classe de conversion, sans dépendance._
- `CabinsView.spec.ts` (Vitest): _Vérifie le composant Vue `CabinsView` seul, avec axios mocké : pas de tableau avant la requête, envoi du critère par défaut puis du critère choisi, affichage des cabines dans un tableau dans l'ordre reçu, aucun tableau s'il n'y a aucune cabine attribuée, et tableau masqué en cas d'erreur. Les tests unitaires de l'interface sont classés comme tests fonctions selon les instructions : on teste un composant isolé, sans serveur._

**TESTS COMPOSANT:**

Ces tests vérifient un composant avec une vraie dépendance technique (fichier, framework HTTP), mais sans démarrer toute l'application. Ils valident l'intégration avec cette technologie.

- `CabinJsonReaderTest`: _Vérifie que l'implémentation `CabinJsonReader` du registre `CabinRegistry` lit réellement un fichier `cabins.json` (fichier de test). Les cabines doivent être chargées dans l'ordre du fichier avec la bonne catégorie, et une exception doit être levée si le fichier n'existe pas. C'est un test composant parce qu'il touche une vraie ressource externe (le système de fichiers et la désérialisation JSON avec Jackson)._
- `CabinResourceApiTest` (JerseyTest): _Vérifie la ressource REST `GET /cruises/{cruiseId}/cabins` avec un vrai serveur Jersey en mémoire et les vrais `ExceptionMapper`, alors que le `CabinService` est mocké. On valide le code 200 avec le corps JSON attendu, le 404 `CRUISE_NOT_FOUND` et le 400 `INVALID_CABIN_ATTRIBUTION_CRITERIA`. C'est un test composant parce qu'il teste la couche API avec le framework HTTP, la sérialisation JSON et le mapping des exceptions, sans le reste de l'application._

**TESTS MULTI-COMPOSANTS (Cucumber):**

Ces tests démarrent l'application backend complète (API, application, domaine, persistance en mémoire et lecture du vrai `cabins.json`) et passent par l'API REST. Ils valident que tous les composants fonctionnent ensemble selon les règles d'affaires, sans l'interface utilisateur.

- `getCabinAttributions.feature`:
  - _Les cabines sont attribuées par ordre de date de réservation (A1 → R1, A2 → R2)._
  - _Les cabines sont attribuées par nombre de voyageurs, puis par date de réservation (exemple de l'énoncé : A1 → R4, A2 → R2, A3 → R3, A4 → R1)._
  - _La catégorie de la cabine réservée est respectée (SUITE → R1, DELUXE → K1), selon les cabines du vrai fichier `cabins.json`._
  - _Aucune cabine n'est retournée s'il n'y a pas de réservation._
  - _Un critère invalide retourne 400 `INVALID_CABIN_ATTRIBUTION_CRITERIA`._
  - _Une croisière inexistante retourne 404 `CRUISE_NOT_FOUND`._

  _Ce sont des tests multi-composants parce que la requête traverse toutes les couches du backend avec les vraies implémentations (réservation, dépôt, lecture du fichier JSON, stratégie d'ordonnancement, sérialisation)._

**TESTS END-TO-END (Cypress):**

Ces tests démarrent le backend et le frontend, puis pilotent l'interface utilisateur dans un vrai navigateur. Ils valident le parcours complet d'un administrateur. Il y en a peu, parce qu'ils sont lents et fragiles (sommet de la pyramide) : on couvre seulement les parcours principaux et les critères d'acceptation visibles dans l'interface.

- `cabinAttribution.cy.ts`:
  - _Aucun tableau n'est affiché avant d'obtenir les attributions (critère : pas de tableau sans cabine attribuée)._
  - _Après une réservation DELUXE, la cabine attribuée est affichée dans un tableau avec la bonne catégorie (critère : affichage dans un tableau et respect de la catégorie)._
  - _Avec le critère « travelers », la réservation avec le plus de voyageurs apparaît avant celle qui en a moins._
  - _Avec le critère « bookingDateTime », la réservation la plus ancienne apparaît avant la plus récente (critère : affichage dans l'ordre reçu, selon la méthode choisie)._

  _Ce sont des tests end-to-end parce qu'ils passent par l'interface Vue, l'appel HTTP réel au backend et toute la chaîne backend, comme le ferait un utilisateur._
