<!-- src/pages/dashboard/dashboard-gerant.vue -->
<template>
  <div class="dashboard-gerant">
    <SidebarGerant />

    <div class="main-content">
      <header class="dashboard-header">
        <h2>Bienvenue, <span class="highlight">Gérant</span> !</h2>
        <p class="subtitle">Tableau de bord de performance de votre agence</p>
        <div class="date-selector">
          <b-form-select v-model="selectedPeriod" :options="periodOptions" class="period-select"></b-form-select>
        </div>
      </header>

      <div class="stats-summary">
        <div class="stat-card blue-gradient">
          <div class="stat-content">
            <h3>Dépôts totaux</h3>
            <p class="stat-value">{{ formatCurrency(totalDeposits) }}</p>
            <span class="trend-indicator positive"> <i class="fas fa-arrow-up"></i> {{ depositTrend }}% </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-piggy-bank"></i>
          </div>
        </div>

        <div class="stat-card yellow-gradient">
          <div class="stat-content">
            <h3>Clients actifs</h3>
            <p class="stat-value">{{ activeClients }}</p>
            <span class="trend-indicator positive"> <i class="fas fa-arrow-up"></i> {{ clientTrend }}% </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-users"></i>
          </div>
        </div>

        <div class="stat-card blue-light">
          <div class="stat-content">
            <h3>Nouveaux clients</h3>
            <p class="stat-value">{{ newClients }}</p>
            <span class="trend-indicator positive"> <i class="fas fa-arrow-up"></i> {{ newClientTrend }}% </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-user-plus"></i>
          </div>
        </div>

        <div class="stat-card yellow-light">
          <div class="stat-content">
            <h3>Retraits</h3>
            <p class="stat-value">{{ formatCurrency(totalWithdrawals) }}</p>
            <span class="trend-indicator negative"> <i class="fas fa-arrow-down"></i> {{ Math.abs(withdrawalTrend) }}% </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-wallet"></i>
          </div>
        </div>
      </div>

      <div class="charts-container">
        <div class="main-chart">
          <h3 class="chart-title">Activité financière (30 derniers jours)</h3>
          <div class="chart-wrapper">
            <canvas ref="lineChart"></canvas>
          </div>
        </div>

        <div class="secondary-charts">
          <div class="chart-card">
            <h3 class="chart-title">Répartition des dépôts</h3>
            <div class="chart-wrapper">
              <canvas ref="doughnutChart"></canvas>
            </div>
          </div>

          <div class="chart-card">
            <h3 class="chart-title">Objectifs mensuels</h3>
            <div class="progress-chart">
              <div v-for="(target, index) in monthlyTargets" :key="index" class="target-item">
                <div class="target-header">
                  <span class="target-name">{{ target.name }}</span>
                  <span class="target-value">
                    {{ target.current }}{{ target.unit || '' }} / {{ target.target }}{{ target.unit || '' }}
                  </span>
                </div>
                <div class="progress-bar-container">
                  <div
                    class="progress-bar"
                    :style="{ width: (target.current / target.target) * 100 + '%', backgroundColor: getProgressColor(index) }"
                  ></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="recent-activity">
        <h3>Activité récente</h3>
        <b-table striped hover :items="recentActivities" :fields="activityFields" class="activity-table">
          <template #cell(amount)="data">
            <span :class="data.item.type === 'deposit' ? 'text-success' : 'text-danger'">
              {{ formatCurrency(data.value) }}
            </span>
          </template>
          <template #cell(status)="data">
            <b-badge :variant="getStatusVariant(data.value)">
              {{ data.value === 'complet' ? 'Complet' : 'En attente' }}
            </b-badge>
          </template>
        </b-table>
      </div>
    </div>
  </div>
</template>

<script>
import SidebarGerant from '@/Sidebar/sidebar-gerant.vue';
import { Chart, registerables } from 'chart.js';

export default {
  name: 'GerantDashboard',
  components: {
    SidebarGerant,
  },
  data() {
    return {
      selectedPeriod: 'month',
      periodOptions: [
        { value: 'week', text: 'Cette semaine' },
        { value: 'month', text: 'Ce mois' },
        { value: 'quarter', text: 'Ce trimestre' },
        { value: 'year', text: 'Cette année' },
      ],
      // Stats data
      totalDeposits: 48500000,
      depositTrend: 12.5,
      activeClients: 187,
      clientTrend: 8.2,
      newClients: 23,
      newClientTrend: 15.7,
      totalWithdrawals: 32500000,
      withdrawalTrend: -3.4,
      // Monthly targets
      monthlyTargets: [
        { name: 'Nouveaux clients', current: 18, target: 25 },
        { name: 'Dépôts', current: 45, target: 60, unit: 'M' },
        { name: 'Produits vendus', current: 32, target: 40 },
      ],
      // Recent activity
      recentActivities: [
        { id: 1, client: 'Diallo Amadou', type: 'deposit', amount: 1250000, date: '2023-06-15', status: 'complet' },
        { id: 2, client: 'Sow Fatou', type: 'withdrawal', amount: 750000, date: '2023-06-15', status: 'complet' },
        { id: 3, client: 'Kane Ousmane', type: 'deposit', amount: 2500000, date: '2023-06-14', status: 'en attente' },
        { id: 4, client: 'Ba Aissatou', type: 'deposit', amount: 1800000, date: '2023-06-14', status: 'complet' },
        { id: 5, client: 'Diop Mamadou', type: 'withdrawal', amount: 1200000, date: '2023-06-13', status: 'complet' },
      ],
      activityFields: [
        { key: 'client', label: 'Client' },
        { key: 'type', label: 'Type', formatter: value => (value === 'deposit' ? 'Dépôt' : 'Retrait') },
        { key: 'amount', label: 'Montant' },
        { key: 'date', label: 'Date' },
        { key: 'status', label: 'Statut' },
      ],
      // Chart instances
      lineChart: null,
      doughnutChart: null,
    };
  },
  mounted() {
    this.initCharts();
  },
  beforeUnmount() {
    if (this.lineChart) this.lineChart.destroy();
    if (this.doughnutChart) this.doughnutChart.destroy();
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
    getStatusVariant(status) {
      if (status === 'complet') return 'success';
      if (status === 'en attente') return 'warning';
      return 'primary';
    },
    getProgressColor(index) {
      const colors = ['#3498db', '#f1c40f', '#2ecc71', '#9b59b6'];
      return colors[index % colors.length];
    },
    initCharts() {
      Chart.register(...registerables);

      // Line Chart
      const lineCtx = this.$refs.lineChart.getContext('2d');
      this.lineChart = new Chart(lineCtx, {
        type: 'line',
        data: {
          labels: Array.from({ length: 30 }, (_, i) => `${i + 1} Juin`),
          datasets: [
            {
              label: 'Dépôts',
              data: Array.from({ length: 30 }, () => Math.floor(Math.random() * 5000000) + 1000000),
              borderColor: '#3498db',
              backgroundColor: 'rgba(52, 152, 219, 0.1)',
              tension: 0.4,
              fill: true,
            },
            {
              label: 'Retraits',
              data: Array.from({ length: 30 }, () => Math.floor(Math.random() * 3000000) + 800000),
              borderColor: '#f1c40f',
              backgroundColor: 'rgba(241, 196, 15, 0.1)',
              tension: 0.4,
              fill: true,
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

      // Doughnut Chart
      const doughnutCtx = this.$refs.doughnutChart.getContext('2d');
      this.doughnutChart = new Chart(doughnutCtx, {
        type: 'doughnut',
        data: {
          labels: ['Comptes Courants', 'Comptes Épargne', 'Dépôts à Terme', 'Investissements'],
          datasets: [
            {
              data: [45, 25, 20, 10],
              backgroundColor: ['#3498db', '#2980b9', '#1abc9c', '#f1c40f'],
              borderWidth: 0,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: 'right',
            },
            tooltip: {
              callbacks: {
                label: function (context) {
                  return context.label + ': ' + context.raw + '%';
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
.dashboard-gerant {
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
  }

  .date-selector {
    max-width: 200px;
    margin-top: 1rem;

    .period-select {
      border: 1px solid #e0e0e0;
      border-radius: 8px;
      padding: 0.5rem;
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

      .trend-indicator {
        font-size: 0.9rem;
        font-weight: 500;

        &.positive {
          color: #2ecc71;
        }

        &.negative {
          color: #e74c3c;
        }

        i {
          margin-right: 2px;
        }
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

    .trend-indicator {
      color: #3498db !important;
    }
  }

  .yellow-light {
    background: #fef9e7;
    color: #d35400;

    .trend-indicator {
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

.secondary-charts {
  display: grid;
  grid-template-rows: 1fr 1fr;
  gap: 1.5rem;
}

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

  .chart-title {
    color: #3498db;
    margin-bottom: 1rem;
    font-size: 1.1rem;
    font-weight: 600;
  }

  .chart-wrapper {
    height: 200px;
    position: relative;
  }
}

.progress-chart {
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.target-item {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.target-header {
  display: flex;
  justify-content: space-between;
  font-size: 0.9rem;
  color: #555;
}

.target-name {
  font-weight: 500;
}

.progress-bar-container {
  height: 8px;
  background-color: #ecf0f1;
  border-radius: 4px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 0.8s ease;
}

.recent-activity {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

  h3 {
    color: #367ead;
    margin-bottom: 1rem;
    font-size: 1.3rem;
  }

  .activity-table {
    border-radius: 8px;
    overflow: hidden;
  }

  .activity-table >>> th {
    background-color: #e8f4fc;
    color: #332f6c;
    font-weight: 600;
  }
}
</style>
