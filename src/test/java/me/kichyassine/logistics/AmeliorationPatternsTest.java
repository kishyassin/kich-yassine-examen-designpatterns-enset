package me.kichyassine.logistics;

import me.kichyassine.logistics.adapter.LegacyTarifAdapter;
import me.kichyassine.logistics.builder.ExpeditionBuilder;
import me.kichyassine.logistics.factory.TarifFactory;
import me.kichyassine.logistics.factory.TypeTarif;
import me.kichyassine.logistics.memento.ExpeditionMemento;
import me.kichyassine.logistics.model.Colis;
import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.Site;
import me.kichyassine.logistics.model.SiteType;
import me.kichyassine.logistics.model.Troncon;
import me.kichyassine.logistics.observer.TableauDeBord;
import me.kichyassine.logistics.security.Role;
import me.kichyassine.logistics.security.SecurityContext;
import me.kichyassine.logistics.strategy.TarifExpress;
import me.kichyassine.logistics.strategy.TarifStandard;
import me.kichyassine.logistics.validation.ValidateurItineraire;
import me.kichyassine.logistics.validation.ValidateurContinuite;
import me.kichyassine.logistics.validation.ValidateurDistanceMax;
import me.kichyassine.logistics.validation.ValidateurNonVide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AmeliorationPatternsTest {

    @BeforeEach
    void setUp() {
        SecurityContext.login("agent-q5", Role.AGENT);
    }

    @AfterEach
    void tearDown() {
        SecurityContext.logout();
    }

    @Test
    void testTarifFactory() {
        assertInstanceOf(TarifStandard.class, TarifFactory.creer(TypeTarif.STANDARD));
        assertInstanceOf(TarifExpress.class, TarifFactory.creer(TypeTarif.EXPRESS));
        assertInstanceOf(LegacyTarifAdapter.class, TarifFactory.creer(TypeTarif.ANCIEN_ADAPTER));
        assertInstanceOf(TarifExpress.class, TarifFactory.creer("Express"));
        assertThrows(IllegalArgumentException.class, () -> TarifFactory.creer("Inconnu"));
    }

    @Test
    void testExpeditionBuilder() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kenitra", SiteType.POINT_RELAIS);
        TableauDeBord tableau = new TableauDeBord();

        Expedition exp = new ExpeditionBuilder("EXP-BLD")
                .pourColis("COL-BLD", 4.0)
                .ajouterEtape(casa, rabat, 90.0, TypeTarif.EXPRESS)
                .avecSuiviRenforce()
                .avecManutentionSpeciale()
                .ajouterEtape(rabat, kenitra, 45.0, TypeTarif.STANDARD)
                .abonner(tableau)
                .build();

        assertEquals(2, exp.getTroncons().size());
        assertEquals(53.40, exp.estimerCout(), 0.001);

        exp.expedier();
        assertEquals(1, tableau.getNotifications().size());

        assertThrows(IllegalStateException.class, () ->
                new ExpeditionBuilder("EXP-ERR")
                        .pourColis("COL-ERR", 2.0)
                        .ajouterEtape(casa, rabat, 90.0, TypeTarif.STANDARD)
                        .ajouterEtape(kenitra, casa, 100.0, TypeTarif.STANDARD)
                        .build()
        );
    }

    @Test
    void testChainOfResponsibilityValidation() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Site marrakech = new Site("MAR", "Marrakech", SiteType.POINT_RELAIS);

        Expedition exp = new Expedition("EXP-VAL", new Colis("COL-VAL", 3.0));
        exp.ajouterTroncon(new Troncon(casa, rabat, 90.0));
        exp.ajouterTroncon(new Troncon(rabat, marrakech, 320.0));

        ValidateurItineraire chaineAvecMax300 = new ValidateurNonVide();
        chaineAvecMax300
                .setSuivant(new ValidateurContinuite())
                .setSuivant(new ValidateurDistanceMax(300.0));

        ValidateurItineraire chaineAvecMax400 = new ValidateurNonVide();
        chaineAvecMax400
                .setSuivant(new ValidateurContinuite())
                .setSuivant(new ValidateurDistanceMax(400.0));

        assertTrue(exp.estValideItineraire());
        assertFalse(exp.estValideSelon(chaineAvecMax300));
        assertTrue(exp.estValideSelon(chaineAvecMax400));
    }

    @Test
    void testMementoSauvegardeEtRestauration() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kenitra", SiteType.POINT_RELAIS);

        Expedition exp = new Expedition("EXP-MEM", new Colis("COL-MEM", 2.5));
        exp.ajouterTroncon(new Troncon(casa, rabat, 90.0));

        ExpeditionMemento sauvegarde = exp.sauvegarderItineraire();

        exp.ajouterTroncon(new Troncon(rabat, kenitra, 45.0));
        assertEquals(2, exp.getTroncons().size());

        exp.restaurerItineraire(sauvegarde);
        assertEquals(1, exp.getTroncons().size());

        exp.expedier();
        assertThrows(IllegalStateException.class, () -> exp.restaurerItineraire(sauvegarde));
    }
}
