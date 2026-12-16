package de.ghostnet.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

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
public class BergungenController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private NetzVerwaltung netzVerwaltung;

    private List<GhostNet> netze = new ArrayList<>();

    @PostConstruct
    public void laden() {
        netze = netzVerwaltung.getInBergung();
    }

    public String alsGeborgenMelden(Long netzId) {
        FacesContext kontext = FacesContext.getCurrentInstance();
        try {
            netzVerwaltung.alsGeborgenMelden(netzId);
            kontext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Das Netz wurde als geborgen gemeldet.", null));
        } catch (IllegalArgumentException | IllegalStateException e) {
            kontext.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
        laden();
        return null;
    }

    public String eintragungZurueckziehen(Long netzId) {
        FacesContext kontext = FacesContext.getCurrentInstance();
        try {
            netzVerwaltung.freigeben(netzId);
            kontext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Die Eintragung wurde zurückgezogen.", null));
        } catch (IllegalArgumentException | IllegalStateException e) {
            kontext.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
        laden();
        return null;
    }

    public List<GhostNet> getNetze() {
        return netze;
    }
}