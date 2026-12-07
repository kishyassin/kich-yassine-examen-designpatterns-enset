package me.kichyassine.logistics;

import me.kichyassine.logistics.aspect.LoggingAspect;
import me.kichyassine.logistics.model.Colis;
import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.Site;
import me.kichyassine.logistics.model.SiteType;
import me.kichyassine.logistics.model.Troncon;
import me.kichyassine.logistics.security.Role;
import me.kichyassine.logistics.security.SecurityContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoggingAspectTest {

    @BeforeEach
    void setUp() {
        LoggingAspect.clearLogs();
        SecurityContext.login("agent-log", Role.AGENT);
    }

    @AfterEach
    void tearDown() {
        SecurityContext.logout();
    }

    @Test
    void testJournalisationSuccesEtException() {
        Site casa = new Site("CAS", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RAB", "Rabat", SiteType.CENTRE_TRI);
        Expedition expedition = new Expedition("EXP-LOG", new Colis("COL-LOG", 2.0));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90.0));

        expedition.estimerCout();
        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);

        assertTrue(LoggingAspect.getLogs().stream()
                .anyMatch(l -> l.contains("Expedition.estimerCout()") && l.contains("SUCCES")));
        assertTrue(LoggingAspect.getLogs().stream()
                .anyMatch(l -> l.contains("Expedition.confirmerLivraison()") && l.contains("EXCEPTION")));
    }
}
