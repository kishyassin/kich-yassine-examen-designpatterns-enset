package me.kichyassine.logistics.model;

public interface ITroncon {
    Site getDepart();
    Site getArrivee();
    double getDistance();
    double calculerCout(double poidsKg);
    String getDescription();
}
