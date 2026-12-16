package de.ghostnet.controller;

import java.io.Serializable;

import de.ghostnet.logic.NetzVerwaltung;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ViewScoped
public class MeldenController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private NetzVerwaltung netzVerwaltung;

    private Double breitengrad;
    private Double laengengrad;
    private Double flaeche;
    private String name;
    private String telefon;

    public String melden() {
        FacesContext kontext = FacesContext.getCurrentInstance();
        try {
            netzVerwaltung.melden(breitengrad, laengengrad, flaeche, name, telefon);
        } catch (IllegalArgumentException e) {
            kontext.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            return null;
        }
        kontext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Das Geisternetz wurde gemeldet.", null));
        breitengrad = null;
        laengengrad = null;
        flaeche = null;
        name = null;
        telefon = null;
        return null;
    }

    public Double getBreitengrad() {
        return breitengrad;
    }

    public void setBreitengrad(Double breitengrad) {
        this.breitengrad = breitengrad;
    }

    public Double getLaengengrad() {
        return laengengrad;
    }

    public void setLaengengrad(Double laengengrad) {
        this.laengengrad = laengengrad;
    }

    public Double getFlaeche() {
        return flaeche;
    }

    public void setFlaeche(Double flaeche) {
        this.flaeche = flaeche;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }
}