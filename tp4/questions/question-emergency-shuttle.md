# Scénarios de tests pour obtenir le manifeste de navettes d'urgence

### 1. Élaborer la stratégie d'essais pour la fonctionnalité d'obtention du manifeste de navettes d'urgence

Pour faciliter la correction, suivez le gabarit ci-dessous.

- Expliquer pourquoi chaque test est dans sa catégorie.
- Expliquer pourquoi une catégorie est vide si c'est le cas.

**TESTS FONCTIONS:**

Les tests fonction valident la logique métier d'une seule classe/unité en isolation
(dépendances remplacées par des mocks au besoin). C'est ici que se trouve la pyramide
la plus large, car toutes les règles d'attribution sont des règles de domaine pures.

Domaine (`src/test/java/uspace/domain/cruise/emergencyShuttle/`) :
- `EmergencyShuttleFleetTest`
  - _Aucun occupant → manifeste vide et coût 0_ : règle « navettes vides non retournées » et cas limite.
  - _Les vaisseaux de sauvetage sont attribués en priorité_ : règle de priorité, testée sur la seule classe `EmergencyShuttleFleet`.
  - _La dernière navette est remplie avant d'en ouvrir une autre_ : règle de remplissage séquentiel (pas de navettes incomplètes multiples).
  - _Débordement vers les navettes standards quand les RESCUE_SHIP sont pleins_ : limite de nombre des RESCUE_SHIP + type illimité.
  - _Les voyageurs sont assis avant les membres d'équipage_ : ordre d'embarquement (navette frontière mixte).
  - _Aucune navette vide n'est retournée_ : critère d'acceptation.
  - _Le coût total est la somme des coûts des navettes utilisées_ : calcul du coût.
  - → Tests fonction : `EmergencyShuttleFleet` est une unité de logique pure, sans I/O ni dépendance externe.
- `EmergencyShuttleTest` : remplissage/capacité (`isFull`, `isEmpty`), séparation voyageurs/équipage, coût et type d'une navette → logique d'une seule entité.
- `EmergencyShuttleSpecificationTest` : respect du nombre maximal (limité vs illimité) → logique d'un value object.
- `EmergencyShuttleManifestTest` : calcul du coût total à partir des navettes → logique d'un value object.
- `CruiseTest` (ajout) : `getEmergencyShuttleManifest` construit les occupants (voyageurs + équipage)
  et délègue à la flotte → logique de l'agrégat `Cruise`, flotte mockée.

Interface Vue JS (Vitest, `webapp/src/components/__tests__/EmergencyShuttlesView.spec.ts`) —
ces tests d'interface sont aussi des tests fonction (composant Vue isolé, `axios` mocké) :
- _Pas de détails de manifeste avant le fetch_.
- _Appel de l'API du manifeste de la croisière_.
- _Affichage des navettes avec voyageurs, équipage et coût total_.
- _Le bouton devient rouge quand le manifeste obtenu est vide_ (critère d'acceptation couvert ici de façon déterministe).
- _Le bouton ne devient pas rouge quand le manifeste n'est pas vide_.

**TESTS COMPOSANT:**

Les tests composant valident l'intégration des couches d'une tranche du backend (API →
application → domaine), en mockant seulement la frontière choisie.

- `EmergencyShuttleServiceTest` (`application`) : intègre `EmergencyShuttleService` avec
  `CruiseRepository`, `EmergencyShuttleFleet` et l'assembleur (mockés) → vérifie la levée de
  `CruiseNotFoundException` et la délégation/assemblage. C'est un test de composant de la couche application.
- `EmergencyShuttleManifestAssemblerTest` (`application`) : mappage domaine → DTO
  (type, voyageurs, équipage, coût) sur un vrai manifeste.
- `EmergencyShuttleResourceApiTest` (`api`, `@Tag("component")`, JerseyTest) : la ressource REST
  réelle avec le service mocké → vérifie `200` avec le corps attendu et `404 CRUISE_NOT_FOUND`
  (mappeur d'exception intégré). Teste la sérialisation HTTP et le routage.

**TESTS MULTI-COMPOSANTS (Cucumber):**

Les tests multi-composants démarrent le serveur complet (dépôts en mémoire) et exercent
l'API réelle de bout en bout côté backend, en intégrant toutes les couches ensemble.
Fichier : `src/test/resources/uspace/multiComponents/features/cruise/emergencyShuttle/getEmergencyShuttleManifest.feature`.

- _Un vaisseau de sauvetage est attribué en priorité_ : priorité + coût réels via l'API.
- _Voyageurs et membres d'équipage occupent une place_ : les deux sources d'occupants sont intégrées
  (réservation + ajout d'équipage) et apparaissent dans le manifeste.
- _La dernière navette est remplie avant d'en ouvrir une autre_ (51 voyageurs → 2 RESCUE_SHIP : 50 puis 1, coût 300 000) : règle de capacité/remplissage validée sur la vraie configuration.
- _Manifeste vide lorsqu'il n'y a aucun occupant_ : coût 0, aucune navette.
- _La croisière n'existe pas_ : `404 CRUISE_NOT_FOUND`.

Remarque : le débordement vers les navettes standards (plus de 250 occupants) n'est pas répété ici
car il exigerait de créer ~251 voyageurs par l'API ; cette règle est déjà couverte de façon
déterministe par les tests fonction de `EmergencyShuttleFleet`. Les tests multi-composants se
concentrent sur l'intégration réelle des couches et des deux sources d'occupants.

**TESTS END-TO-END (Cypress):**

Les tests E2E valident le parcours utilisateur réel à travers l'interface et le backend.
Fichier : `webapp/cypress/e2e/emergencyShuttleManifest.cy.ts`.

- _Pas de détails de manifeste avant le fetch_ : état initial de l'interface (indépendant de l'état du serveur).
- _Après une réservation, l'interface affiche les navettes (RESCUE_SHIP) avec un coût total > 0 et un bouton non rouge_ :
  parcours complet clic « Get Manifest » → appel API → affichage du tableau et du coût.

Remarque : le scénario « manifeste vide → bouton rouge » n'est pas placé en E2E car `run-e2e.sh`
démarre **un seul** backend partagé par tous les specs ; les réservations créées par d'autres specs
(p. ex. `cabinAttribution.cy.ts`) rendraient le manifeste non vide et le test dépendant de l'ordre
d'exécution. Ce critère est donc couvert de façon déterministe par un test fonction (Vitest).
