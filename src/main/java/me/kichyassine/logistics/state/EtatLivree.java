package me.kichyassine.logistics.state;

public class EtatLivree implements EtatExpedition {
    @Override
    public String getNomEtat() {
        return "Livrée";
    }
}
