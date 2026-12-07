package me.kichyassine.logistics;

import me.kichyassine.logistics.adapter.AncienCalculateurTarif;
import me.kichyassine.logistics.adapter.LegacyTarifAdapter;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpeditionModelTest {

    @BeforeEach
    void loginAgent() {
        SecurityContext.login("agent-test", Role.AGENT);
    }

    @AfterEach
    void logout() {
        SecurityContext.logout();
    }

    @Test
    void testStrategiesEtChangementDynamique() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kenitra", SiteType.POINT_RELAIS);

        Colis colis = new Colis("COL-001", 4.0);
        Expedition expedition = new Expedition("EXP-001", colis);

        Troncon t1 = new Troncon(casa, rabat, 90.0, new TarifStandard());
        Troncon t2 = new Troncon(rabat, kenitra, 45.0, new TarifStandard());
        expedition.ajouterTroncon(t1);
        expedition.ajouterTroncon(t2);

        assertTrue(expedition.estValideItineraire());
        assertEquals(32.8, expedition.estimerCout(), 0.001);

        t1.setPolitique(new TarifExpress());
        assertEquals(43.4, expedition.estimerCout(), 0.001);
    }

    @Test
    void testAdapterAncienCalculateur() {
        AncienCalculateurTarif ancien = new AncienCalculateurTarif();
        LegacyTarifAdapter adapter = new LegacyTarifAdapter(ancien);

        double cout = adapter.calculerCout(2.3456, 50.0);
        double attendu = ancien.prixCentimes(2346, 50.0) / 100.0;
        assertEquals(attendu, cout, 0.0001);
    }

    @Test
    void testDecoratorOptionsCumulables() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Colis colis = new Colis("COL-002", 4.0);

        Troncon base = new Troncon(casa, rabat, 90.0, new TarifStandard());
        ITroncon decore = new OptionManutentionSpeciale(new OptionSuiviRenforce(base));

        Expedition expedition = new Expedition("EXP-002", colis);
        expedition.ajouterTroncon(decore);

        assertEquals(28.2, expedition.estimerCout(), 0.001);
        assertTrue(decore.getDescription().contains("Suivi renforce"));
        assertTrue(decore.getDescription().contains("Manutention speciale"));
    }

    @Test
    void testStateEtValidations() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kenitra", SiteType.POINT_RELAIS);

        assertThrows(IllegalArgumentException.class, () -> new Colis("COL-ERR", 0));
        assertThrows(IllegalArgumentException.class, () -> new Troncon(casa, rabat, -5));

        Expedition expedition = new Expedition("EXP-003", new Colis("COL-003", 2.0));
        assertFalse(expedition.estValideItineraire());
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getEtat().getNomEtat());

        expedition.ajouterTroncon(new Troncon(casa, rabat, 90.0));
        expedition.ajouterTroncon(new Troncon(kenitra, casa, 100.0));
        assertFalse(expedition.estValideItineraire());
        assertThrows(IllegalStateException.class, expedition::estimerCout);
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getEtat().getNomEtat());

        expedition.supprimerTroncon(1);
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45.0));
        assertTrue(expedition.estValideItineraire());

        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals("Préparation", expedition.getEtat().getNomEtat());

        expedition.expedier();
        assertEquals("En transit", expedition.getEtat().getNomEtat());
        assertThrows(IllegalStateException.class, () -> expedition.ajouterTroncon(new Troncon(kenitra, casa, 10)));
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("En transit", expedition.getEtat().getNomEtat());

        expedition.confirmerLivraison();
        assertEquals("Livrée", expedition.getEtat().getNomEtat());
        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals("Livrée", expedition.getEtat().getNomEtat());
    }

    @Test
    void testObserverAbonnementEtDesabonnement() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Expedition expedition = new Expedition("EXP-004", new Colis("COL-004", 3.0));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90.0));

        TableauDeBord tableau = new TableauDeBord();
        ServiceInfoClient infoClient = new ServiceInfoClient();
        expedition.abonner(tableau);
        expedition.abonner(infoClient);

        expedition.expedier();
        assertEquals(1, tableau.getNotifications().size());
        assertEquals(1, infoClient.getAlertes().size());

        expedition.desabonner(infoClient);
        expedition.confirmerLivraison();
        assertEquals(2, tableau.getNotifications().size());
        assertEquals(1, infoClient.getAlertes().size());
    }
}
