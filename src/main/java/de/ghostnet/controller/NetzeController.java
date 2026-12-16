package de.ghostnet.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.ghostnet.logic.NetzVerwaltung;
import de.ghostnet.model.GhostNet;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ViewScoped
public class NetzeController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private NetzVerwaltung netzVerwaltung;

    private List<GhostNet> netze = new ArrayList<>();
    private Map<Long, Boolean> auswahl = new HashMap<>();
    private String name;
    private String telefon;

    @PostConstruct
    public void laden() {
        netze = netzVerwaltung.getNichtGeborgene();
    }

    public String eintragen() {
        FacesContext kontext = FacesContext.getCurrentInstance();
        List<Long> ids = new ArrayList<>();
        for (Map.Entry<Long, Boolean> eintrag : auswahl.entrySet()) {
            if (Boolean.TRUE.equals(eintrag.getValue())) {
                ids.add(eintrag.getKey());
            }
        }
        try {
            netzVerwaltung.eintragen(ids, name, telefon);
        } catch (IllegalArgumentException | IllegalStateException e) {
            kontext.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            if (e instanceof IllegalStateException) {
                auswahl.clear();
                laden();
            }
            return null;
        }
        kontext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Die Eintragung für die Bergung wurde gespeichert.", null));
        auswahl.clear();
        name = null;
        telefon = null;
        laden();
        return null;
    }

    public List<GhostNet> getNetze() {
        return netze;
    }

    public Map<Long, Boolean> getAuswahl() {
        return auswahl;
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