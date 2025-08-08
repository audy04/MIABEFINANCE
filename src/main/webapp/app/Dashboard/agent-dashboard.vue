<!-- src/pages/dashboard/dashboard-agent.vue -->
<template>
  <div class="dashboard-agent">
    <SidebarAgent />

    <div class="main-content">
      <header class="dashboard-header">
        <h2>
          Bienvenue, <span class="highlight">{{ agentName }}</span> !
        </h2>
        <p class="subtitle">Votre tableau de bord opérationnel</p>
        <div class="quick-actions">
          <b-button variant="primary" @click="showDepositModal"> <i class="fas fa-plus-circle mr-2"></i>Nouveau dépôt </b-button>
          <b-button variant="outline-primary" @click="showWithdrawalModal">
            <i class="fas fa-exchange-alt mr-2"></i>Effectuer un retrait
          </b-button>
          <b-button variant="outline-success" @click="showClientModal"> <i class="fas fa-user-plus mr-2"></i>Ajouter client </b-button>
        </div>
      </header>

      <div class="stats-summary">
        <div class="stat-card blue-gradient">
          <div class="stat-content">
            <h3>Dépôts aujourd'hui</h3>
            <p class="stat-value">{{ formatCurrency(todayDeposits) }}</p>
            <span class="stat-detail"> <i class="fas fa-calendar-day mr-1"></i> {{ todayTransactions }} opérations </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-coins"></i>
          </div>
        </div>

        <div class="stat-card yellow-gradient">
          <div class="stat-content">
            <h3>Retraits aujourd'hui</h3>
            <p class="stat-value">{{ formatCurrency(todayWithdrawals) }}</p>
            <span class="stat-detail"> <i class="fas fa-calendar-day mr-1"></i> {{ todayWithdrawalCount }} opérations </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-wallet"></i>
          </div>
        </div>

        <div class="stat-card blue-light">
          <div class="stat-content">
            <h3>Clients attribués</h3>
            <p class="stat-value">{{ assignedClients }}</p>
            <span class="stat-detail"> <i class="fas fa-user-check mr-1"></i> {{ newClientsThisMonth }} nouveaux ce mois </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-users"></i>
          </div>
        </div>

        <div class="stat-card yellow-light">
          <div class="stat-content">
            <h3>Objectif mensuel</h3>
            <p class="stat-value">{{ monthlyGoalProgress }}%</p>
            <div class="progress mt-2" style="height: 6px">
              <div class="progress-bar bg-success" role="progressbar" :style="{ width: monthlyGoalProgress + '%' }"></div>
            </div>
          </div>
          <div class="stat-icon">
            <i class="fas fa-bullseye"></i>
          </div>
        </div>
      </div>

      <div class="charts-container">
        <div class="main-chart">
          <h3 class="chart-title">Vos performances cette semaine</h3>
          <div class="chart-wrapper">
            <canvas ref="performanceChart"></canvas>
          </div>
        </div>

        <div class="secondary-section">
          <div class="quick-access-card">
            <h3 class="card-title">Accès rapide</h3>
            <div class="quick-access-grid">
              <button class="quick-access-item" @click="navigateTo('clients')">
                <i class="fas fa-user-friends"></i>
                <span>Gestion Clients</span>
              </button>
              <button class="quick-access-item" @click="navigateTo('transactions')">
                <i class="fas fa-exchange-alt"></i>
                <span>Transactions</span>
              </button>
              <button class="quick-access-item" @click="navigateTo('reports')">
                <i class="fas fa-chart-bar"></i>
                <span>Rapports</span>
              </button>
              <button class="quick-access-item" @click="navigateTo('products')">
                <i class="fas fa-box-open"></i>
                <span>Produits</span>
              </button>
            </div>
          </div>

          <div class="notifications-card">
            <div class="notifications-header">
              <h3 class="card-title">Notifications</h3>
              <b-badge variant="primary">{{ unreadNotifications }}</b-badge>
            </div>
            <div class="notifications-list">
              <div
                v-for="(notification, index) in notifications"
                :key="index"
                class="notification-item"
                :class="{ unread: !notification.read }"
              >
                <div class="notification-icon">
                  <i :class="getNotificationIcon(notification.type)"></i>
                </div>
                <div class="notification-content">
                  <p class="notification-text">{{ notification.message }}</p>
                  <small class="notification-time">{{ notification.time }}</small>
                </div>
              </div>
            </div>
            <button class="view-all-btn">Voir toutes les notifications</button>
          </div>
        </div>
      </div>

      <div class="recent-clients">
        <div class="section-header">
          <h3>Clients récents</h3>
          <b-button variant="link" @click="navigateTo('clients')">Voir tous</b-button>
        </div>
        <div class="clients-grid">
          <div v-for="client in recentClients" :key="client.id" class="client-card">
            <div class="client-avatar">
              <span>{{ getInitials(client.name) }}</span>
            </div>
            <div class="client-info">
              <h5>{{ client.name }}</h5>
              <p class="client-account">Compte: {{ client.accountNumber }}</p>
              <p class="client-balance">{{ formatCurrency(client.balance) }}</p>
            </div>
            <div class="client-actions">
              <button class="action-btn" @click="contactClient(client)">
                <i class="fas fa-phone-alt"></i>
              </button>
              <button class="action-btn" @click="viewClient(client)">
                <i class="fas fa-eye"></i>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Modals would be added here -->
  </div>
</template>

<script>
import SidebarAgent from '@/Sidebar/sidebar-agent.vue';
import { Chart, registerables } from 'chart.js';

export default {
  name: 'AgentDashboard',
  components: {
    SidebarAgent,
  },
  data() {
    return {
      agentName: 'Mamadou Diop',
      // Stats data
      todayDeposits: 4250000,
      todayTransactions: 8,
      todayWithdrawals: 2750000,
      todayWithdrawalCount: 5,
      assignedClients: 42,
      newClientsThisMonth: 7,
      monthlyGoalProgress: 68,
      // Notifications
      unreadNotifications: 3,
      notifications: [
        { id: 1, type: 'transaction', message: 'Nouveau dépôt de 1,250,000 FCFA', time: '10 min', read: false },
        { id: 2, type: 'client', message: 'Fatou Ndiaye a ouvert un compte', time: '2h', read: false },
        { id: 3, type: 'system', message: 'Mise à jour du système prévue ce soir', time: '5h', read: true },
        { id: 4, type: 'reminder', message: "Rappel: Réunion d'équipe à 15h", time: 'Hier', read: true },
      ],
      // Recent clients
      recentClients: [
        { id: 1, name: 'Aissatou Bâ', accountNumber: 'SN789456123', balance: 1250000 },
        { id: 2, name: 'Ousmane Kane', accountNumber: 'SN321654987', balance: 3500000 },
        { id: 3, name: 'Rokhaya Diop', accountNumber: 'SN654123789', balance: 750000 },
        { id: 4, name: 'Ibrahima Sarr', accountNumber: 'SN987321654', balance: 4200000 },
      ],
      // Chart instance
      performanceChart: null,
    };
  },
  mounted() {
    this.initChart();
  },
  beforeUnmount() {
    if (this.performanceChart) this.performanceChart.destroy();
  },
  methods: {
    formatCurrency(value) {
      return new Intl.NumberFormat('fr-FR', {
        style: 'currency',
        currency: 'XOF',
        maximumFractionDigits: 0,
      })
        .format(value)
        .replace('XOF', '');
    },
    getInitials(name) {
      return name
        .split(' ')
        .map(n => n[0])
        .join('');
    },
    getNotificationIcon(type) {
      const icons = {
        transaction: 'fas fa-exchange-alt',
        client: 'fas fa-user-plus',
        system: 'fas fa-cog',
        reminder: 'fas fa-bell',
      };
      return icons[type] || 'fas fa-info-circle';
    },
    showDepositModal() {
      // Implementation for deposit modal
    },
    showWithdrawalModal() {
      // Implementation for withdrawal modal
    },
    showClientModal() {
      // Implementation for client modal
    },
    navigateTo(route) {
      // Navigation implementation
    },
    contactClient(client) {
      // Contact client implementation
    },
    viewClient(client) {
      // View client implementation
    },
    initChart() {
      Chart.register(...registerables);

      const ctx = this.$refs.performanceChart.getContext('2d');
      this.performanceChart = new Chart(ctx, {
        type: 'bar',
        data: {
          labels: ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'],
          datasets: [
            {
              label: 'Dépôts',
              data: [1200000, 1900000, 3000000, 2500000, 2000000, 800000, 0],
              backgroundColor: '#3498db',
              borderRadius: 4,
            },
            {
              label: 'Retraits',
              data: [800000, 1100000, 1300000, 1600000, 1200000, 500000, 0],
              backgroundColor: '#f1c40f',
              borderRadius: 4,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: 'top',
            },
            tooltip: {
              callbacks: {
                label: function (context) {
                  return context.dataset.label + ': ' + context.raw.toLocaleString() + ' FCFA';
                },
              },
            },
          },
          scales: {
            y: {
              beginAtZero: true,
              ticks: {
                callback: function (value) {
                  return value / 1000000 + 'M';
                },
              },
            },
          },
        },
      });
    },
  },
};
</script>

<style scoped>
.dashboard-agent {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.main-content {
  flex-grow: 1;
  padding: 2rem;
  background-color: #f5f7fa;
}

.dashboard-header {
  margin-bottom: 2rem;

  h2 {
    color: #4887b1;
    font-weight: 700;
    margin-bottom: 0.5rem;
    font-size: 1.8rem;

    .highlight {
      color: #f1c40f;
    }
  }

  .subtitle {
    color: #7f8c8d;
    font-size: 1.1rem;
    margin-bottom: 1.5rem;
  }

  .quick-actions {
    display: flex;
    gap: 1rem;
    flex-wrap: wrap;

    .btn {
      border-radius: 8px;
      padding: 0.5rem 1.2rem;
      font-weight: 500;
      box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
    }
  }
}

.stats-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;

  .stat-card {
    border-radius: 12px;
    padding: 1.5rem;
    color: white;
    display: flex;
    justify-content: space-between;
    align-items: center;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    transition: transform 0.3s ease;

    &:hover {
      transform: translateY(-5px);
    }

    .stat-content {
      h3 {
        font-size: 1rem;
        margin-bottom: 0.5rem;
        font-weight: 500;
        opacity: 0.9;
      }

      .stat-value {
        font-size: 1.8rem;
        font-weight: 700;
        margin-bottom: 0.5rem;
      }

      .stat-detail {
        font-size: 0.85rem;
        opacity: 0.8;
        display: flex;
        align-items: center;
      }
    }

    .stat-icon {
      font-size: 2.5rem;
      opacity: 0.2;
    }
  }

  .blue-gradient {
    background: linear-gradient(135deg, #3498db 0%, #2980b9 100%);
  }

  .yellow-gradient {
    background: linear-gradient(135deg, #f1c40f 0%, #f39c12 100%);
  }

  .blue-light {
    background: #e8f4fc;
    color: #3498db;

    .stat-detail {
      color: #3498db !important;
    }
  }

  .yellow-light {
    background: #fef9e7;
    color: #d35400;

    .stat-detail {
      color: #d35400 !important;
    }
  }
}

.charts-container {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 1.5rem;
  margin-bottom: 2rem;
}

@media (max-width: 992px) {
  .charts-container {
    grid-template-columns: 1fr;
  }
}

.main-chart {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

  .chart-title {
    color: #3498db;
    margin-bottom: 1rem;
    font-size: 1.2rem;
    font-weight: 600;
  }

  .chart-wrapper {
    height: 300px;
    position: relative;
  }
}

.secondary-section {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.quick-access-card,
.notifications-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.card-title {
  color: #3498db;
  margin-bottom: 1.2rem;
  font-size: 1.1rem;
  font-weight: 600;
}

.quick-access-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
}

.quick-access-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.5rem 0.5rem;
  border-radius: 8px;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    background-color: #e8f4fc;
    transform: translateY(-3px);
    box-shadow: 0 4px 8px rgba(52, 152, 219, 0.2);
  }

  i {
    font-size: 1.8rem;
    color: #3498db;
    margin-bottom: 0.8rem;
  }

  span {
    color: #4a5568;
    font-weight: 500;
    font-size: 0.9rem;
  }
}

.notifications-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;

  .badge {
    font-size: 0.8rem;
    padding: 0.35rem 0.6rem;
  }
}

.notifications-list {
  max-height: 250px;
  overflow-y: auto;
}

.notification-item {
  display: flex;
  padding: 0.8rem 0;
  border-bottom: 1px solid #edf2f7;

  &.unread {
    background-color: #f8fafc;
    margin: 0 -1.5rem;
    padding: 0.8rem 1.5rem;
    border-left: 3px solid #3498db;
  }

  .notification-icon {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background-color: #e8f4fc;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 1rem;
    flex-shrink: 0;

    i {
      color: #3498db;
      font-size: 1rem;
    }
  }

  .notification-content {
    flex-grow: 1;
  }

  .notification-text {
    margin-bottom: 0.2rem;
    font-size: 0.9rem;
    color: #4a5568;
  }

  .notification-time {
    color: #a0aec0;
    font-size: 0.8rem;
  }
}

.view-all-btn {
  width: 100%;
  padding: 0.5rem;
  margin-top: 1rem;
  background: none;
  border: none;
  color: #3498db;
  font-weight: 500;
  cursor: pointer;
  transition: color 0.2s;

  &:hover {
    color: #2980b9;
  }
}

.recent-clients {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 1.5rem;

    h3 {
      color: #3498db;
      margin: 0;
      font-size: 1.3rem;
    }

    .btn-link {
      color: #3498db;
      font-weight: 500;
      text-decoration: none;

      &:hover {
        color: #2980b9;
        text-decoration: underline;
      }
    }
  }
}

.clients-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1.5rem;
}

.client-card {
  display: flex;
  padding: 1.2rem;
  border-radius: 8px;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 4px 8px rgba(52, 152, 219, 0.2);
  }

  .client-avatar {
    width: 50px;
    height: 50px;
    border-radius: 50%;
    background-color: #3498db;
    color: white;
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 600;
    margin-right: 1rem;
    flex-shrink: 0;
  }

  .client-info {
    flex-grow: 1;

    h5 {
      margin: 0 0 0.2rem 0;
      color: #2d3748;
      font-size: 1rem;
    }

    .client-account {
      margin: 0;
      font-size: 0.8rem;
      color: #718096;
    }

    .client-balance {
      margin: 0.3rem 0 0 0;
      font-weight: 600;
      color: #2ecc71;
      font-size: 0.9rem;
    }
  }

  .client-actions {
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    .action-btn {
      width: 30px;
      height: 30px;
      border-radius: 50%;
      background-color: #e8f4fc;
      border: none;
      color: #3498db;
      cursor: pointer;
      transition: all 0.2s;

      &:hover {
        background-color: #3498db;
        color: white;
      }

      i {
        font-size: 0.8rem;
      }
    }
  }
}
</style>
