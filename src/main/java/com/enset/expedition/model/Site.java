package com.enset.expedition.model;

import java.util.Objects;

public class Site {
    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        if (code == null || code.isBlank() || nom == null || nom.isBlank() || type == null) {
            throw new IllegalArgumentException("Code, nom et type du site sont obligatoires.");
        }
        this.code = code;
        this.nom = nom;
        this.type = type;
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }
    public TypeSite getType() { return type; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Site site)) return false;
        return Objects.equals(code, site.code);
    }

    @Override
    public int hashCode() { return Objects.hash(code); }

    @Override
    public String toString() { return nom + " [" + type + "]"; }
}