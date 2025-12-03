<template>
  <div class="page-container">
    <SidebarClient v-if="isClient" />
    <SidebarGerant v-else-if="isGerant" />
    <SidebarAgent v-else-if="isAgent" />
    <div class="content-container">
      <div v-if="tontine" class="tontine-details-container">
        <!-- Header Principal -->
        <div class="page-header">
          <div class="header-content">
            <div class="header-left">
              <button class="btn-back" @click="previousState()">
                <font-awesome-icon icon="arrow-left" class="mr-2"></font-awesome-icon>
                <span>Retour</span>
              </button>
              <div class="header-title">
                <div class="title-icon">
                  <font-awesome-icon icon="coins"></font-awesome-icon>
                </div>
                <h1>Détails de la tontine</h1>
              </div>
            </div>
            <div class="header-right">
              <span
                class="status-badge"
                :class="{
                  'status-success': tontine.statut === 'ACTIVE',
                  'status-warning': tontine.statut === 'SUSPENDUE',
                  'status-secondary': tontine.statut === 'TERMINE',
                }"
              >
                {{ t$('miabefinanceApp.StatutTontine.' + tontine.statut) }}
              </span>
            </div>
          </div>
        </div>

        <!-- Informations générales -->
        <div class="info-card mb-4">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="info-circle" class="section-icon"></font-awesome-icon>
              <h3>Informations générales</h3>
            </div>
          </div>
          <div class="card-content">
            <div class="row">
              <div class="col-md-6">
                <div class="info-row" v-if="!isClient">
                  <span class="info-label">Code Tontine :</span>
                  <span class="info-value"
                    ><strong>{{ tontine.codeTontine }}</strong></span
                  >
                </div>
                <div class="info-row">
                  <span class="info-label">Nom :</span>
                  <span class="info-value"
                    ><strong>{{ tontine.nom }}</strong></span
                  >
                </div>
                <div class="info-row">
                  <span class="info-label">Description :</span>
                  <span class="info-value">{{ tontine.description }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Montant de cotisation :</span>
                  <span class="info-value text-primary"
                    ><strong>{{ tontine.montantCotisation }} FCFA</strong></span
                  >
                </div>
                <div class="info-row" v-if="tontine.montantPeriodique">
                  <span class="info-label">Montant périodique :</span>
                  <span class="info-value text-primary"
                    ><strong>{{ tontine.montantPeriodique }} FCFA</strong></span
                  >
                </div>
              </div>
              <div class="col-md-6">
                <div class="info-row">
                  <span class="info-label">Fréquence :</span>
                  <span class="info-value">{{ t$('miabefinanceApp.Frequence.' + tontine.frequence) }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Date de début :</span>
                  <span class="info-value">{{ tontine.dateDebut }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">Date de fin :</span>
                  <span class="info-value">{{ tontine.dateFin }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Statut et Agence -->
        <div class="info-card mb-4">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="building" class="section-icon"></font-awesome-icon>
              <h3>Statut et Agence</h3>
            </div>
          </div>
          <div class="card-content">
            <div class="row">
              <div class="col-md-6">
                <div class="info-row">
                  <span class="info-label">Statut :</span>
                  <span class="info-value">
                    <span
                      class="status-badge"
                      :class="{
                        'status-success': tontine.statut === 'ACTIVE',
                        'status-warning': tontine.statut === 'SUSPENDUE',
                        'status-secondary': tontine.statut === 'TERMINE',
                      }"
                    >
                      {{ t$('miabefinanceApp.StatutTontine.' + tontine.statut) }}
                    </span>
                  </span>
                </div>
              </div>
              <div class="col-md-6">
                <div class="info-row" v-if="tontine.agence">
                  <span class="info-label">Agence :</span>
                  <span class="info-value">
                    <span v-if="isClient">{{ tontine.agence.nom }}</span>
                    <router-link v-else :to="{ name: 'AgenceView', params: { agenceId: tontine.agence.id } }" class="link-primary">
                      {{ tontine.agence.codeAgence }}
                    </router-link>
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Participants (si agent) -->
        <div class="info-card mb-4" v-if="!isClient && tontine.clients && tontine.clients.length > 0">
          <div class="section-header">
            <div class="section-title">
              <font-awesome-icon icon="users" class="section-icon"></font-awesome-icon>
              <h3>Participants ({{ tontine.clients.length }})</h3>
            </div>
          </div>
          <div class="card-content">
            <div class="participants-list">
              <div v-for="(client, index) in tontine.clients" :key="client.id" class="participant-item">
                <div class="participant-info">
                  <font-awesome-icon icon="user-circle" class="participant-icon"></font-awesome-icon>
                  <router-link :to="{ name: 'ClientView', params: { clientId: client.id } }" class="link-primary">
                    {{ client.nom }} {{ client.prenoms }}
                  </router-link>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Actions Footer -->
        <div class="actions-footer">
          <div class="footer-content">
            <button type="button" @click="previousState()" class="btn-action-secondary">
              <font-awesome-icon icon="arrow-left" class="mr-2"></font-awesome-icon>
              <span>Retour</span>
            </button>
            <div class="footer-actions">
              <button v-if="isClient && tontine.id" @click="effectuerDepot()" class="btn-action-success mr-2">
                <font-awesome-icon icon="money-bill-wave" class="mr-2"></font-awesome-icon>
                <span>Effectuer le dépôt</span>
              </button>
              <router-link
                v-if="!isClient && tontine.id"
                :to="{ name: 'TontineEdit', params: { tontineId: tontine.id } }"
                custom
                v-slot="{ navigate }"
              >
                <button @click="navigate" class="btn-action-primary">
                  <font-awesome-icon icon="pencil-alt" class="mr-2"></font-awesome-icon>
                  <span>Modifier</span>
                </button>
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./tontine-details.component.ts"></script>

<style scoped>
.page-container {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  position: relative;
}

.content-container {
  flex: 1;
  margin-left: 300px;
  padding: 0;
  min-height: 100vh;
  width: calc(100% - 300px);
}

.tontine-details-container {
  max-width: 1400px;
  margin: 0 auto;
  padding-bottom: 2rem;
}

/* Header Principal */
.page-header {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 100%);
  padding: 2rem 2.5rem;
  color: white;
  position: relative;
  overflow: hidden;
  margin-top: 0;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(253, 152, 34, 0.1) 0%, transparent 70%);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 2;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 2rem;
}

.btn-back {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: white;
  padding: 0.75rem 1.25rem;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.btn-back:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(-5px);
}

.header-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(253, 152, 34, 0.3);
}

.title-icon svg {
  font-size: 1.8rem;
  color: white;
}

.header-title h1 {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, #fd9822 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-right {
  display: flex;
  align-items: center;
}

/* Status Badge */
.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  font-size: 1.1rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.status-success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.status-warning {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
}

.status-secondary {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
  color: white;
}

/* Info Cards */
.info-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  overflow: hidden;
  margin: 2rem 2.5rem 0 2.5rem;
}

.section-header {
  background: linear-gradient(135deg, rgba(14, 47, 69, 0.05) 0%, rgba(26, 77, 109, 0.05) 100%);
  padding: 1.5rem 2rem;
  border-bottom: 2px solid #e2e8f0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.section-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.2rem;
  padding: 0.5rem;
}

.section-title h3 {
  margin: 0;
  font-size: 1.4rem;
  font-weight: 700;
  color: #0e2f45;
}

.card-content {
  padding: 2rem;
}

/* Info Rows */
.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid #e2e8f0;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-weight: 600;
  color: #64748b;
  font-size: 0.95rem;
  min-width: 200px;
}

.info-value {
  flex: 1;
  color: #0e2f45;
  font-size: 1rem;
  text-align: right;
}

.info-value.text-primary {
  color: #fd9822;
}

/* Participants List */
.participants-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1rem;
}

.participant-item {
  background: #f8f9fa;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 1rem;
  transition: all 0.3s ease;
}

.participant-item:hover {
  background: #fff;
  border-color: #fd9822;
  box-shadow: 0 2px 8px rgba(253, 152, 34, 0.2);
}

.participant-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.participant-icon {
  color: #1a4d6d;
  font-size: 1.5rem;
}

/* Actions Footer */
.actions-footer {
  background: white;
  border-top: 2px solid #e2e8f0;
  padding: 1.5rem 2.5rem;
  margin-top: 2rem;
  box-shadow: 0 -4px 15px rgba(0, 0, 0, 0.05);
}

.footer-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1400px;
  margin: 0 auto;
}

.footer-actions {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.btn-action-secondary,
.btn-action-primary,
.btn-action-success {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  font-size: 1rem;
}

.btn-action-secondary {
  background: #f1f5f9;
  color: #64748b;
  border: 2px solid #e5e7eb;
}

.btn-action-secondary:hover {
  background: #e5e7eb;
  color: #334155;
}

.btn-action-primary {
  background: linear-gradient(135deg, #fd9822 0%, #e6891e 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(253, 152, 34, 0.3);
}

.btn-action-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(253, 152, 34, 0.4);
}

.btn-action-success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.btn-action-success:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(16, 185, 129, 0.4);
}

/* Links */
.link-primary {
  color: #1a4d6d;
  text-decoration: none;
  font-weight: 600;
  transition: all 0.3s ease;
}

.link-primary:hover {
  color: #fd9822;
  text-decoration: underline;
}

/* Responsive */
@media (max-width: 1024px) {
  .content-container {
    margin-left: 0;
    width: 100%;
  }

  .page-header,
  .info-card {
    margin-left: 1.5rem;
    margin-right: 1.5rem;
  }

  .actions-footer {
    padding: 1.5rem;
  }
}

@media (max-width: 768px) {
  .page-header {
    padding: 1.5rem;
    margin-left: 1rem;
    margin-right: 1rem;
  }

  .header-content {
    flex-direction: column;
    gap: 1rem;
    align-items: stretch;
  }

  .header-left {
    flex-direction: column;
    gap: 1rem;
  }

  .header-title h1 {
    font-size: 1.5rem;
  }

  .info-card {
    margin: 1rem;
  }

  .card-content {
    padding: 1.5rem;
  }

  .section-header {
    padding: 1rem;
  }

  .info-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }

  .info-value {
    text-align: left;
  }

  .footer-content {
    flex-direction: column;
    gap: 1rem;
  }

  .footer-actions {
    width: 100%;
    flex-direction: column;
  }

  .btn-action-secondary,
  .btn-action-primary,
  .btn-action-success {
    width: 100%;
    justify-content: center;
  }

  .participants-list {
    grid-template-columns: 1fr;
  }
}
</style>
