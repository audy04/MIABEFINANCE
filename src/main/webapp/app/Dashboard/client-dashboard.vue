<template>
  <div class="client-dashboard">
    <!-- Sidebar would go here -->

    <div class="main-content">
      <header class="dashboard-header">
        <div class="welcome-section">
          <h2>
            Bonjour, <span class="highlight">{{ clientName }}</span> !
          </h2>
          <p class="subtitle">Votre tableau de bord financier</p>
        </div>
        <div class="account-info">
          <div class="account-balance">
            <span>Solde actuel</span>
            <h3>{{ formatCurrency(currentBalance) }}</h3>
          </div>
          <div class="account-number">
            <span>N° Compte</span>
            <p>{{ accountNumber }}</p>
          </div>
        </div>
      </header>

      <div class="stats-summary">
        <!-- Carte Solde -->
        <div class="stat-card balance-card">
          <div class="stat-content">
            <h3><i class="fas fa-wallet"></i> Solde disponible</h3>
            <p class="stat-value">{{ formatCurrency(currentBalance) }}</p>
            <div class="progress-container">
              <div class="progress-bar" :style="{ width: balanceProgress + '%' }"></div>
            </div>
            <span class="stat-detail">Limite: {{ formatCurrency(accountLimit) }}</span>
          </div>
        </div>

        <!-- Carte Dépôts -->
        <div class="stat-card deposits-card">
          <div class="stat-content">
            <h3><i class="fas fa-arrow-down"></i> Dépôts ce mois</h3>
            <p class="stat-value">{{ formatCurrency(monthlyDeposits) }}</p>
            <span class="trend-indicator positive"> <i class="fas fa-arrow-up"></i> {{ depositChange }}% vs mois dernier </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-piggy-bank"></i>
          </div>
        </div>

        <!-- Carte Dépenses -->
        <div class="stat-card expenses-card">
          <div class="stat-content">
            <h3><i class="fas fa-arrow-up"></i> Dépenses ce mois</h3>
            <p class="stat-value">{{ formatCurrency(monthlyExpenses) }}</p>
            <span class="trend-indicator negative"> <i class="fas fa-arrow-down"></i> {{ expenseChange }}% vs mois dernier </span>
          </div>
          <div class="stat-icon">
            <i class="fas fa-shopping-cart"></i>
          </div>
        </div>

        <!-- Carte Prêts -->
        <div class="stat-card loans-card">
          <div class="stat-content">
            <h3><i class="fas fa-hand-holding-usd"></i> Prêt en cours</h3>
            <p class="stat-value" v-if="activeLoan">{{ formatCurrency(activeLoan.remaining) }}</p>
            <p class="stat-value" v-else>Aucun prêt</p>
            <span class="stat-detail" v-if="activeLoan"> Prochaine échéance: {{ activeLoan.nextPaymentDate }} </span>
            <button class="mini-btn" v-if="activeLoan" @click="showLoanDetails">Détails</button>
          </div>
        </div>
      </div>

      <!-- Graphiques -->
      <div class="charts-container">
        <!-- Activité récente -->
        <div class="chart-card main-chart">
          <div class="chart-header">
            <h3>Activité financière (30 derniers jours)</h3>
            <div class="chart-legend">
              <span><i class="legend-deposit"></i> Dépôts</span>
              <span><i class="legend-withdrawal"></i> Retraits</span>
            </div>
          </div>
          <div class="chart-wrapper">
            <canvas ref="activityChart"></canvas>
          </div>
        </div>

        <!-- Répartition des dépenses -->
        <div class="chart-card secondary-chart">
          <div class="chart-header">
            <h3>Répartition des dépenses</h3>
            <select v-model="expensePeriod" class="period-select">
              <option value="month">Ce mois</option>
              <option value="quarter">Ce trimestre</option>
              <option value="year">Cette année</option>
            </select>
          </div>
          <div class="chart-wrapper">
            <canvas ref="expenseChart"></canvas>
          </div>
        </div>
      </div>

      <!-- Transactions récentes -->
      <div class="recent-transactions">
        <div class="section-header">
          <h3>Dernières transactions</h3>
          <router-link to="/transactions" class="view-all">Voir tout</router-link>
        </div>
        <div class="transactions-list">
          <div v-for="transaction in recentTransactions" :key="transaction.id" class="transaction-item" :class="transaction.type">
            <div class="transaction-icon">
              <i :class="getTransactionIcon(transaction.type)"></i>
            </div>
            <div class="transaction-details">
              <p class="transaction-description">{{ transaction.description }}</p>
              <p class="transaction-date">{{ formatDate(transaction.date) }}</p>
            </div>
            <div class="transaction-amount" :class="transaction.type">
              {{ transaction.type === 'deposit' ? '+' : '-' }}{{ formatCurrency(transaction.amount) }}
            </div>
          </div>
        </div>
      </div>

      <!-- Quick Actions -->
      <div class="quick-actions">
        <h3>Actions rapides</h3>
        <div class="actions-grid">
          <button class="action-btn" @click="showTransferModal">
            <i class="fas fa-exchange-alt"></i>
            <span>Transfert</span>
          </button>
          <button class="action-btn" @click="showDepositModal">
            <i class="fas fa-plus-circle"></i>
            <span>Dépôt</span>
          </button>
          <button class="action-btn" @click="showPaymentModal">
            <i class="fas fa-money-bill-wave"></i>
            <span>Paiement</span>
          </button>
          <button class="action-btn" @click="showLoanRequestModal">
            <i class="fas fa-hand-holding-usd"></i>
            <span>Demande de prêt</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Modals would go here -->
  </div>
</template>

<script>
import { Chart, registerables } from 'chart.js';

export default {
  name: 'ClientDashboard',

  data() {
    return {
      clientName: 'Moussa Diop',
      accountNumber: 'SN789456123',
      currentBalance: 1250000,
      accountLimit: 2000000,
      monthlyDeposits: 450000,
      monthlyExpenses: 275000,
      depositChange: 12.5,
      expenseChange: 8.3,
      expensePeriod: 'month',
      activeLoan: {
        amount: 1000000,
        remaining: 750000,
        nextPaymentDate: '15/06/2023',
        interestRate: 5.5,
      },
      recentTransactions: [
        { id: 1, type: 'deposit', amount: 150000, description: 'Dépôt salaire', date: '2023-05-28' },
        { id: 2, type: 'withdrawal', amount: 75000, description: 'Retrait ATM', date: '2023-05-27' },
        { id: 3, type: 'payment', amount: 50000, description: 'Facture SENELEC', date: '2023-05-25' },
        { id: 4, type: 'deposit', amount: 25000, description: 'Virement ami', date: '2023-05-24' },
        { id: 5, type: 'withdrawal', amount: 100000, description: 'Achat en ligne', date: '2023-05-22' },
      ],
      activityChart: null,
      expenseChart: null,
    };
  },
  computed: {
    balanceProgress() {
      return Math.min((this.currentBalance / this.accountLimit) * 100, 100);
    },
  },
  mounted() {
    this.initCharts();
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
    formatDate(dateString) {
      const options = { day: 'numeric', month: 'short' };
      return new Date(dateString).toLocaleDateString('fr-FR', options);
    },
    getTransactionIcon(type) {
      const icons = {
        deposit: 'fas fa-arrow-down text-success',
        withdrawal: 'fas fa-arrow-up text-danger',
        payment: 'fas fa-money-bill-wave text-warning',
      };
      return icons[type] || 'fas fa-exchange-alt';
    },
    showLoanDetails() {
      // Implement loan details modal
    },
    showTransferModal() {
      // Implement transfer modal
    },
    showDepositModal() {
      // Implement deposit modal
    },
    showPaymentModal() {
      // Implement payment modal
    },
    showLoanRequestModal() {
      // Implement loan request modal
    },
    initCharts() {
      Chart.register(...registerables);

      // Activity Chart
      const activityCtx = this.$refs.activityChart.getContext('2d');
      this.activityChart = new Chart(activityCtx, {
        type: 'bar',
        data: {
          labels: Array.from({ length: 30 }, (_, i) => `${i + 1} Mai`),
          datasets: [
            {
              label: 'Dépôts',
              data: Array.from({ length: 30 }, () => Math.floor(Math.random() * 200000) + 50000),
              backgroundColor: '#2ecc71',
              borderRadius: 4,
            },
            {
              label: 'Retraits',
              data: Array.from({ length: 30 }, () => Math.floor(Math.random() * 150000) + 30000),
              backgroundColor: '#e74c3c',
              borderRadius: 4,
            },
          ],
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              display: false,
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
            x: {
              grid: {
                display: false,
              },
            },
            y: {
              beginAtZero: true,
              ticks: {
                callback: function (value) {
                  return value / 1000 + 'k';
                },
              },
            },
          },
        },
      });

      // Expense Chart
      const expenseCtx = this.$refs.expenseChart.getContext('2d');
      this.expenseChart = new Chart(expenseCtx, {
        type: 'doughnut',
        data: {
          labels: ['Alimentation', 'Transport', 'Factures', 'Shopping', 'Loisirs', 'Autres'],
          datasets: [
            {
              data: [35, 25, 15, 10, 8, 7],
              backgroundColor: ['#3498db', '#2ecc71', '#f1c40f', '#e74c3c', '#9b59b6', '#34495e'],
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
          cutout: '70%',
        },
      });
    },
  },
};
</script>

<style scoped>
.client-dashboard {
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  flex-wrap: wrap;
}

.welcome-section h2 {
  color: #2c3e50;
  font-weight: 700;
  margin-bottom: 0.5rem;
  font-size: 1.8rem;
}

.welcome-section .highlight {
  color: #3498db;
}

.welcome-section .subtitle {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.account-info {
  display: flex;
  gap: 2rem;
  align-items: center;
}

.account-balance,
.account-number {
  text-align: right;
}

.account-balance span,
.account-number span {
  color: #7f8c8d;
  font-size: 0.9rem;
}

.account-balance h3 {
  color: #2c3e50;
  font-size: 1.8rem;
  margin: 0;
}

.account-number p {
  color: #3498db;
  font-weight: 600;
  margin: 0;
  font-size: 1.1rem;
}

.stats-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  border-radius: 12px;
  padding: 1.5rem;
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease;
  display: flex;
  justify-content: space-between;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  flex: 1;
}

.stat-content h3 {
  font-size: 1rem;
  margin-bottom: 1rem;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.stat-value {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
}

.stat-detail {
  font-size: 0.85rem;
  opacity: 0.9;
  display: block;
  margin-top: 0.5rem;
}

.trend-indicator {
  font-size: 0.85rem;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.trend-indicator.positive {
  color: #2ecc71;
}

.trend-indicator.negative {
  color: #e74c3c;
}

.progress-container {
  height: 6px;
  background-color: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
  margin: 0.5rem 0;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  border-radius: 3px;
  background-color: white;
}

.stat-icon {
  font-size: 2.5rem;
  opacity: 0.2;
  display: flex;
  align-items: center;
}

.mini-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.8rem;
  margin-top: 0.5rem;
  cursor: pointer;
  transition: background 0.2s;
}

.mini-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* Card Colors */
.balance-card {
  background: linear-gradient(135deg, #3498db, #2980b9);
}

.deposits-card {
  background: linear-gradient(135deg, #2ecc71, #27ae60);
}

.expenses-card {
  background: linear-gradient(135deg, #e74c3c, #c0392b);
}

.loans-card {
  background: linear-gradient(135deg, #f39c12, #d35400);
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

.chart-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.main-chart {
  grid-column: 1;
}

.secondary-chart {
  grid-column: 2;
}

@media (max-width: 992px) {
  .main-chart,
  .secondary-chart {
    grid-column: 1;
  }
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.chart-header h3 {
  color: #2c3e50;
  font-size: 1.1rem;
  margin: 0;
}

.chart-legend {
  display: flex;
  gap: 1rem;
}

.chart-legend span {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
  color: #7f8c8d;
}

.legend-deposit {
  display: inline-block;
  width: 12px;
  height: 12px;
  background-color: #2ecc71;
  border-radius: 2px;
}

.legend-withdrawal {
  display: inline-block;
  width: 12px;
  height: 12px;
  background-color: #e74c3c;
  border-radius: 2px;
}

.period-select {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 0.3rem 0.5rem;
  font-size: 0.9rem;
}

.chart-wrapper {
  height: 250px;
  position: relative;
}

.recent-transactions {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 2rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-header h3 {
  color: #2c3e50;
  margin: 0;
  font-size: 1.2rem;
}

.view-all {
  color: #3498db;
  text-decoration: none;
  font-weight: 500;
  font-size: 0.9rem;
}

.view-all:hover {
  text-decoration: underline;
}

.transactions-list {
  max-height: 400px;
  overflow-y: auto;
}

.transaction-item {
  display: flex;
  align-items: center;
  padding: 1rem 0;
  border-bottom: 1px solid #f0f0f0;
}

.transaction-item:last-child {
  border-bottom: none;
}

.transaction-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 1rem;
  flex-shrink: 0;
}

.transaction-icon i {
  font-size: 1rem;
}

.transaction-details {
  flex-grow: 1;
}

.transaction-description {
  margin: 0;
  font-weight: 500;
  color: #2c3e50;
}

.transaction-date {
  margin: 0.2rem 0 0 0;
  color: #7f8c8d;
  font-size: 0.8rem;
}

.transaction-amount {
  font-weight: 600;
  margin-left: 1rem;
  flex-shrink: 0;
}

.transaction-amount.deposit {
  color: #2ecc71;
}

.transaction-amount.withdrawal,
.transaction-amount.payment {
  color: #e74c3c;
}

.quick-actions {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.quick-actions h3 {
  color: #2c3e50;
  margin-top: 0;
  margin-bottom: 1.5rem;
  font-size: 1.2rem;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1rem;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.5rem 0.5rem;
  border-radius: 8px;
  background-color: #f8f9fa;
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
  cursor: pointer;
}

.action-btn:hover {
  background-color: #e8f4fc;
  transform: translateY(-3px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.2);
}

.action-btn i {
  font-size: 1.8rem;
  color: #3498db;
  margin-bottom: 0.8rem;
}

.action-btn span {
  color: #4a5568;
  font-weight: 500;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }

  .account-info {
    width: 100%;
    justify-content: space-between;
  }

  .stats-summary {
    grid-template-columns: 1fr 1fr;
  }

  .actions-grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 576px) {
  .main-content {
    padding: 1rem;
  }

  .stats-summary {
    grid-template-columns: 1fr;
  }

  .account-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}
</style>
