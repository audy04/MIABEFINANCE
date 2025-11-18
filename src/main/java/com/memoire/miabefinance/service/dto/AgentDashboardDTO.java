package com.memoire.miabefinance.service.dto;

import java.io.Serializable;
import java.util.List;

/**
 * DTO pour le dashboard de l'agent.
 */
public class AgentDashboardDTO implements Serializable {

    private AgentDTO agent;
    private List<PretDTO> demandesPretEnAttente;
    private List<TontineDTO> tontinesCrees;
    private List<ClientDTO> clients;
    private Long nombreDemandesPret;
    private Long nombreTontines;
    private Long nombreClients;

    public AgentDTO getAgent() {
        return agent;
    }

    public void setAgent(AgentDTO agent) {
        this.agent = agent;
    }

    public List<PretDTO> getDemandesPretEnAttente() {
        return demandesPretEnAttente;
    }

    public void setDemandesPretEnAttente(List<PretDTO> demandesPretEnAttente) {
        this.demandesPretEnAttente = demandesPretEnAttente;
    }

    public List<TontineDTO> getTontinesCrees() {
        return tontinesCrees;
    }

    public void setTontinesCrees(List<TontineDTO> tontinesCrees) {
        this.tontinesCrees = tontinesCrees;
    }

    public List<ClientDTO> getClients() {
        return clients;
    }

    public void setClients(List<ClientDTO> clients) {
        this.clients = clients;
    }

    public Long getNombreDemandesPret() {
        return nombreDemandesPret;
    }

    public void setNombreDemandesPret(Long nombreDemandesPret) {
        this.nombreDemandesPret = nombreDemandesPret;
    }

    public Long getNombreTontines() {
        return nombreTontines;
    }

    public void setNombreTontines(Long nombreTontines) {
        this.nombreTontines = nombreTontines;
    }

    public Long getNombreClients() {
        return nombreClients;
    }

    public void setNombreClients(Long nombreClients) {
        this.nombreClients = nombreClients;
    }
}
