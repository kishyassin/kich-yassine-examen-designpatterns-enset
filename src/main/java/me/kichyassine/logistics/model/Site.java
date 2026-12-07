package me.kichyassine.logistics.model;

import java.util.Objects;

public class Site {
    private final String code;
    private final String nom;
    private final SiteType type;

    public Site(String code, String nom, SiteType type) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code site obligatoire");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Nom site obligatoire");
        }
        this.code = code;
        this.nom = nom;
        this.type = Objects.requireNonNull(type, "Type site obligatoire");
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public SiteType getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Site site)) return false;
        return Objects.equals(code, site.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return nom + " (" + type + ")";
    }
}
