package de.ghostnet.logic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

import de.ghostnet.dao.GhostNetDao;
import de.ghostnet.dao.PersonDao;
import de.ghostnet.model.GhostNet;
import de.ghostnet.model.Person;
import de.ghostnet.model.Status;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named
@ApplicationScoped
public class NetzVerwaltung {

    @Inject
    private GhostNetDao ghostNetDao;

    @Inject
    private PersonDao personDao;

    public void melden(double breitengrad, double laengengrad, double flaeche,
            String name, String telefon) {
        pruefeWerte(breitengrad, laengengrad, flaeche);
        String bereinigterName = bereinige(name);
        String bereinigtesTelefon = bereinige(telefon);

        Person melder = null;
        if (bereinigterName != null || bereinigtesTelefon != null) {
            if (bereinigterName == null || bereinigtesTelefon == null) {
                throw new IllegalArgumentException(
                        "Bitte Name und Telefonnummer angeben oder beide Felder leer lassen (anonyme Meldung).");
            }
            melder = new Person();
            melder.setName(bereinigterName);
            melder.setTelefon(bereinigtesTelefon);
            personDao.speichern(melder);
        }

        GhostNet netz = new GhostNet();
        netz.setBreitengrad(breitengrad);
        netz.setLaengengrad(laengengrad);
        netz.setFlaeche(flaeche);
        netz.setStatus(Status.GEMELDET);
        netz.setMeldendePerson(melder);
        ghostNetDao.speichern(netz);
    }

    public void eintragen(Collection<Long> netzIds, String name, String telefon) {
        if (netzIds == null || netzIds.isEmpty()) {
            throw new IllegalArgumentException("Bitte mindestens ein Netz auswählen.");
        }
        String bereinigterName = bereinige(name);
        String bereinigtesTelefon = bereinige(telefon);
        if (bereinigterName == null || bereinigtesTelefon == null) {
            throw new IllegalArgumentException("Bitte Name und Telefonnummer angeben.");
        }

        List<GhostNet> netze = new ArrayList<>();
        for (Long netzId : new LinkedHashSet<>(netzIds)) {
            GhostNet netz = ladeNetz(netzId);
            if (netz.getStatus() != Status.GEMELDET) {
                throw new IllegalStateException("Für das Netz " + netz.getId()
                        + " ist bereits eine Bergung eingetragen oder es wurde schon geborgen.");
            }
            netze.add(netz);
        }

        Person bergende = new Person();
        bergende.setName(bereinigterName);
        bergende.setTelefon(bereinigtesTelefon);
        personDao.speichern(bergende);

        for (GhostNet netz : netze) {
            netz.setBergendePerson(bergende);
            netz.setStatus(Status.BERGUNG_BEVORSTEHEND);
            ghostNetDao.aktualisieren(netz);
        }
    }

    public void alsGeborgenMelden(Long netzId) {
        GhostNet netz = ladeNetz(netzId);
        if (netz.getStatus() != Status.BERGUNG_BEVORSTEHEND) {
            throw new IllegalStateException(
                    "Nur ein Netz mit bevorstehender Bergung kann als geborgen gemeldet werden.");
        }
        netz.setStatus(Status.GEBORGEN);
        ghostNetDao.aktualisieren(netz);
    }

    public void freigeben(Long netzId) {
        GhostNet netz = ladeNetz(netzId);
        if (netz.getStatus() != Status.BERGUNG_BEVORSTEHEND) {
            throw new IllegalStateException(
                    "Nur bei einem Netz mit bevorstehender Bergung kann die Eintragung zurückgezogen werden.");
        }
        netz.setBergendePerson(null);
        netz.setStatus(Status.GEMELDET);
        ghostNetDao.aktualisieren(netz);
    }

    public List<GhostNet> getNichtGeborgene() {
        return ghostNetDao.findeNichtGeborgene();
    }

    public List<GhostNet> getInBergung() {
        return ghostNetDao.findeNachStatus(Status.BERGUNG_BEVORSTEHEND);
    }

    private GhostNet ladeNetz(Long netzId) {
        GhostNet netz = (netzId == null) ? null : ghostNetDao.findeNachId(netzId);
        if (netz == null) {
            throw new IllegalArgumentException("Das Netz existiert nicht mehr.");
        }
        return netz;
    }

    private void pruefeWerte(double breitengrad, double laengengrad, double flaeche) {
        if (!(breitengrad >= -90 && breitengrad <= 90)) {
            throw new IllegalArgumentException("Der Breitengrad muss zwischen -90 und 90 liegen.");
        }
        if (!(laengengrad >= -180 && laengengrad <= 180)) {
            throw new IllegalArgumentException("Der Längengrad muss zwischen -180 und 180 liegen.");
        }
        if (!(flaeche > 0)) {
            throw new IllegalArgumentException("Die Fläche muss größer als 0 sein.");
        }
    }

    private String bereinige(String text) {
        if (text == null) {
            return null;
        }
        String bereinigt = text.trim();
        return bereinigt.isEmpty() ? null : bereinigt;
    }
}