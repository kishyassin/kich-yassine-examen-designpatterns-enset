package me.kichyassine.logistics.validation;

import java.util.List;
import me.kichyassine.logistics.model.Expedition;
import me.kichyassine.logistics.model.ITroncon;

public class ValidateurContinuite extends ValidateurItineraire {
    @Override
    protected boolean verifier(Expedition expedition) {
        List<ITroncon> troncons = expedition.getTroncons();
        for (int i = 0; i < troncons.size() - 1; i++) {
            if (!troncons.get(i).getArrivee().equals(troncons.get(i + 1).getDepart())) {
                return false;
            }
        }
        return true;
    }
}
