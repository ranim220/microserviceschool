package edu.isgb.school.entities;

import jakarta.persistence.Embeddable;

/**
 * Adresse est une valeur intégrée dans la table Student (@Embeddable).
 * Mapping UNIDIRECTIONNEL : Student → Adresse (Cas 1 : même table).
 * Pas de clé primaire propre, pas de table séparée.
 */
@Embeddable
public class Adresse {

    private String rue;
    private String ville;
    private String codePostal;
    private String pays;

    // ─── Constructeurs ───────────────────────────────────────────
    public Adresse() {}

    public Adresse(String rue, String ville, String codePostal, String pays) {
        this.rue = rue;
        this.ville = ville;
        this.codePostal = codePostal;
        this.pays = pays;
    }

    // ─── Getters / Setters ────────────────────────────────────────
    public String getRue() { return rue; }
    public void setRue(String rue) { this.rue = rue; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getCodePostal() { return codePostal; }
    public void setCodePostal(String codePostal) { this.codePostal = codePostal; }

    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }

    @Override
    public String toString() {
        return rue + ", " + codePostal + " " + ville + ", " + pays;
    }
}
