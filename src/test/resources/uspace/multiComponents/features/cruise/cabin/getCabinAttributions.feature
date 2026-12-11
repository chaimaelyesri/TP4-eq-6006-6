#language: fr

Fonctionnalité: Voir l'attribution des cabines

    Scénario: Les cabines sont attribuées par ordre de date de réservation
        Etant donné la réservation "R2" de 1 voyageurs en cabine "STANDARD" en date du "2084-01-02T12:00"
        Et la réservation "R1" de 2 voyageurs en cabine "STANDARD" en date du "2084-01-01T12:00"
        Quand on obtient l'attribution des cabines selon le critère "bookingDateTime"
        Alors le code de statut 200 est obtenu
        Et 2 cabines sont attribuées
        Et la cabine "A1" de catégorie "STANDARD" est attribuée à la réservation "R1"
        Et la cabine "A2" de catégorie "STANDARD" est attribuée à la réservation "R2"

    Scénario: Les cabines sont attribuées par nombre de voyageurs, puis par ordre de date de réservation
        Etant donné la réservation "R1" de 1 voyageurs en cabine "STANDARD" en date du "2084-01-01T12:00"
        Et la réservation "R2" de 2 voyageurs en cabine "STANDARD" en date du "2084-01-02T12:00"
        Et la réservation "R3" de 2 voyageurs en cabine "STANDARD" en date du "2084-01-03T12:00"
        Et la réservation "R4" de 3 voyageurs en cabine "STANDARD" en date du "2084-01-04T12:00"
        Quand on obtient l'attribution des cabines selon le critère "travelers"
        Alors le code de statut 200 est obtenu
        Et 4 cabines sont attribuées
        Et la cabine "A1" de catégorie "STANDARD" est attribuée à la réservation "R4"
        Et la cabine "A2" de catégorie "STANDARD" est attribuée à la réservation "R2"
        Et la cabine "A3" de catégorie "STANDARD" est attribuée à la réservation "R3"
        Et la cabine "A4" de catégorie "STANDARD" est attribuée à la réservation "R1"

    Scénario: La catégorie de la cabine réservée est respectée
        Etant donné la réservation "R1" de 1 voyageurs en cabine "SUITE" en date du "2084-01-01T12:00"
        Et la réservation "R2" de 1 voyageurs en cabine "DELUXE" en date du "2084-01-02T12:00"
        Quand on obtient l'attribution des cabines selon le critère "bookingDateTime"
        Alors le code de statut 200 est obtenu
        Et 2 cabines sont attribuées
        Et la cabine "R1" de catégorie "SUITE" est attribuée à la réservation "R1"
        Et la cabine "K1" de catégorie "DELUXE" est attribuée à la réservation "R2"

    Scénario: Aucune cabine n'est retournée s'il n'y a pas de réservation
        Quand on obtient l'attribution des cabines selon le critère "travelers"
        Alors le code de statut 200 est obtenu
        Et 0 cabines sont attribuées

    Scénario: Le critère d'attribution n'est pas valide
        Quand on obtient l'attribution des cabines selon le critère "invalidCriteria"
        Alors le code de statut 400 est obtenu
        Et l'erreur "INVALID_CABIN_ATTRIBUTION_CRITERIA" est obtenue

    Scénario: La croisière n'existe pas
        Quand on obtient l'attribution des cabines de la croisière "NON_EXISTING_CRUISE" selon le critère "travelers"
        Alors le code de statut 404 est obtenu
        Et l'erreur "CRUISE_NOT_FOUND" est obtenue
