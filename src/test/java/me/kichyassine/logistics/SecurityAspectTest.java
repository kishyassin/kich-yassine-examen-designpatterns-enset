package me.kichyassine.logistics;

import me.kichyassine.logistics.aspect.LoggingAspect;
import me.kichyassine.logistics.model.Colis;
import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.Site;
import me.kichyassine.logistics.model.SiteType;
import me.kichyassine.logistics.model.Troncon;
import me.kichyassine.logistics.observer.TableauDeBord;
import me.kichyassine.logistics.security.Role;
import me.kichyassine.logistics.security.SecurityContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecurityAspectTest {

    private Expedition expedition;
    private TableauDeBord tableau;

    @BeforeEach
    void setUp() {
        LoggingAspect.clearLogs();
        SecurityContext.logout();

        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        expedition = new Expedition("EXP-SEC", new Colis("COL-SEC", 3.5));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90.0));
        tableau = new TableauDeBord();
        expedition.abonner(tableau);
    }

    @AfterEach
    void tearDown() {
        SecurityContext.logout();
    }

    @Test
    void testRefusSansAuthentification() {
        assertThrows(SecurityException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getEtat().getNomEtat());
        assertEquals(0, tableau.getNotifications().size());
        assertTrue(LoggingAspect.getLogs().stream()
                .anyMatch(l -> l.contains("Expedition.expedier()") && l.contains("SecurityException")));
    }

    @Test
    void testRefusRoleClientPuisSuccesRoleAgent() {
        SecurityContext.login("client-1", Role.CLIENT);
        assertThrows(SecurityException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getEtat().getNomEtat());

        SecurityContext.login("agent-1", Role.AGENT);
        expedition.expedier();
        assertEquals("En transit", expedition.getEtat().getNomEtat());

        SecurityContext.login("client-1", Role.CLIENT);
        assertThrows(SecurityException.class, expedition::confirmerLivraison);
        assertEquals("En transit", expedition.getEtat().getNomEtat());

        SecurityContext.login("agent-1", Role.AGENT);
        expedition.confirmerLivraison();
        assertEquals("Livrée", expedition.getEtat().getNomEtat());
        assertEquals(2, tableau.getNotifications().size());
    }
}
