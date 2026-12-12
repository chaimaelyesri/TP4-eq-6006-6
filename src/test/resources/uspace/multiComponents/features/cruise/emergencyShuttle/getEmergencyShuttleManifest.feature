#language: fr

Fonctionnalité: Obtenir le manifeste des navettes d'urgence

    Scénario: Un vaisseau de sauvetage est attribué en priorité aux occupants
        Etant donné une réservation de 3 voyageurs
        Quand on obtient le manifeste des navettes d'urgence
        Alors le code de statut 200 est obtenu
        Et 1 navettes d'urgence sont obtenues
        Et la navette d'urgence 0 est de type "RESCUE_SHIP"
        Et le coût total du manifeste est 150000

    Scénario: Les voyageurs et les membres d'équipage occupent une place sur la navette
        Etant donné une réservation de 1 voyageurs
        Et le membre d'équipage "ABC123"
        Quand on obtient le manifeste des navettes d'urgence
        Alors le code de statut 200 est obtenu
        Et 1 navettes d'urgence sont obtenues
        Et la navette d'urgence 0 contient 1 voyageurs et 1 membres d'équipage

    Scénario: La dernière navette est remplie avant d'en ouvrir une autre
        Etant donné une réservation de 51 voyageurs
        Quand on obtient le manifeste des navettes d'urgence
        Alors le code de statut 200 est obtenu
        Et 2 navettes d'urgence sont obtenues
        Et la navette d'urgence 0 est de type "RESCUE_SHIP"
        Et la navette d'urgence 1 est de type "RESCUE_SHIP"
        Et la navette d'urgence 0 contient 50 voyageurs et 0 membres d'équipage
        Et la navette d'urgence 1 contient 1 voyageurs et 0 membres d'équipage
        Et le coût total du manifeste est 300000

    Scénario: Le manifeste est vide lorsqu'il n'y a aucun occupant
        Quand on obtient le manifeste des navettes d'urgence
        Alors le code de statut 200 est obtenu
        Et 0 navettes d'urgence sont obtenues
        Et le coût total du manifeste est 0

    Scénario: La croisière n'existe pas
        Quand on obtient le manifeste des navettes d'urgence de la croisière "NON_EXISTING_CRUISE"
        Alors le code de statut 404 est obtenu
        Et l'erreur "CRUISE_NOT_FOUND" est obtenue
