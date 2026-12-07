package me.kichyassine.logistics;

import me.kichyassine.logistics.adapter.LegacyTarifAdapter;
import me.kichyassine.logistics.aspect.LoggingAspect;
import me.kichyassine.logistics.decorator.OptionManutentionSpeciale;
import me.kichyassine.logistics.decorator.OptionSuiviRenforce;
import me.kichyassine.logistics.model.Colis;
import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.ITroncon;
import me.kichyassine.logistics.model.Site;
import me.kichyassine.logistics.model.SiteType;
import me.kichyassine.logistics.model.Troncon;
import me.kichyassine.logistics.observer.ServiceInfoClient;
import me.kichyassine.logistics.observer.TableauDeBord;
import me.kichyassine.logistics.security.Role;
import me.kichyassine.logistics.security.SecurityContext;
import me.kichyassine.logistics.strategy.TarifExpress;
import me.kichyassine.logistics.strategy.TarifStandard;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== SYSTEME D'EXPEDITION DE COLIS : DEMO CONSOLE ===");

        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kenitra", SiteType.POINT_RELAIS);

        Colis colis = new Colis("COL-2026", 4.0);
        Expedition expedition = new Expedition("EXP-01", colis);

        Troncon t1 = new Troncon(casa, rabat, 90.0, new TarifStandard());
        Troncon t2 = new Troncon(rabat, kenitra, 45.0, new TarifStandard());
        expedition.ajouterTroncon(t1);
        expedition.ajouterTroncon(t2);

        System.out.println("Etat initial : " + expedition.getEtat().getNomEtat());
        System.out.printf("Cout initial (Standard) : %.2f DH%n", expedition.estimerCout());

        t1.setPolitique(new TarifExpress());
        System.out.printf("Cout apres Strategy Express sur troncon 1 : %.2f DH%n", expedition.estimerCout());

        t2.setPolitique(new LegacyTarifAdapter());
        System.out.printf("Cout apres Adapter AncienCalculateur sur troncon 2 : %.2f DH%n", expedition.estimerCout());

        expedition.supprimerTroncon(0);
        expedition.supprimerTroncon(0);
        ITroncon t1Decore = new OptionManutentionSpeciale(new OptionSuiviRenforce(t1));
        expedition.ajouterTroncon(t1Decore);
        expedition.ajouterTroncon(t2);
        System.out.println("Troncon 1 decore : " + t1Decore.getDescription());
        System.out.printf("Cout avec Decorator (+3 DH + 7 DH) : %.2f DH%n", expedition.estimerCout());

        TableauDeBord tableau = new TableauDeBord();
        ServiceInfoClient infoClient = new ServiceInfoClient();
        expedition.abonner(tableau);
        expedition.abonner(infoClient);

        SecurityContext.login("yassine.client", Role.CLIENT);
        System.out.println("\n--- Test Securite : appel expedier() en tant que CLIENT ---");
        try {
            expedition.expedier();
        } catch (SecurityException e) {
            System.out.println("Refus attendu : " + e.getMessage());
        }
        System.out.println("Etat apres refus : " + expedition.getEtat().getNomEtat());

        SecurityContext.login("ahmed.agent", Role.AGENT);
        System.out.println("\n--- Transition valide en tant que AGENT ---");
        expedition.expedier();
        System.out.println("Etat courant : " + expedition.getEtat().getNomEtat());

        try {
            expedition.ajouterTroncon(new Troncon(kenitra, casa, 120.0));
        } catch (IllegalStateException e) {
            System.out.println("Modification bloquee (State) : " + e.getMessage());
        }

        expedition.desabonner(infoClient);
        expedition.confirmerLivraison();
        System.out.println("Etat final : " + expedition.getEtat().getNomEtat());
        System.out.println("Total entrees LoggingAspect : " + LoggingAspect.getLogs().size());
    }
}
