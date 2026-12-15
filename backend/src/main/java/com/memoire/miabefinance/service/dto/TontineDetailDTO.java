package com.memoire.miabefinance.service.dto;

import java.io.Serializable;
import java.util.List;

/**
 * DTO pour les détails d'une tontine avec les participants et leurs statuts de paiement.
 */
public class TontineDetailDTO implements Serializable {

    private TontineDTO tontine;
    private List<ParticipantTontineDTO> participants;
    private Integer nombreParticipants;
    private Integer nombrePlacesRestantes;

    public TontineDTO getTontine() {
        return tontine;
    }

    public void setTontine(TontineDTO tontine) {
        this.tontine = tontine;
    }

    public List<ParticipantTontineDTO> getParticipants() {
        return participants;
    }

    public void setParticipants(List<ParticipantTontineDTO> participants) {
        this.participants = participants;
    }

    public Integer getNombreParticipants() {
        return nombreParticipants;
    }

    public void setNombreParticipants(Integer nombreParticipants) {
        this.nombreParticipants = nombreParticipants;
    }

    public Integer getNombrePlacesRestantes() {
        return nombrePlacesRestantes;
    }

    public void setNombrePlacesRestantes(Integer nombrePlacesRestantes) {
        this.nombrePlacesRestantes = nombrePlacesRestantes;
    }
}
