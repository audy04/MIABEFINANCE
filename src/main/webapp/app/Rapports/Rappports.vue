<template>
  <div class="container mt-4">
    <h2 class="mb-4">📊 Rapports des prêts</h2>

    <div class="card p-4">
      <div class="row mb-3">
        <div class="col-md-4">
          <label for="startDate" class="form-label">Date de début</label>
          <input type="date" id="startDate" v-model="startDate" class="form-control" />
        </div>
        <div class="col-md-4">
          <label for="endDate" class="form-label">Date de fin</label>
          <input type="date" id="endDate" v-model="endDate" class="form-control" />
        </div>
      </div>

      <div class="d-flex gap-3">
        <button class="btn btn-primary" @click="downloadPDF">📄 Télécharger PDF</button>
        <button class="btn btn-success" @click="downloadExcel">📁 Télécharger Excel</button>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'Rapport',
  data() {
    return {
      startDate: '',
      endDate: '',
    };
  },
  methods: {
    async downloadPDF() {
      if (!this.startDate || !this.endDate) {
        alert('Veuillez sélectionner une période.');
        return;
      }
      try {
        const response = await axios.get('/api/rapports/prets/pdf', {
          params: {
            start: this.startDate,
            end: this.endDate,
          },
          responseType: 'blob',
        });
        const blob = new Blob([response.data], { type: 'application/pdf' });
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `rapport-prets-${this.startDate}_to_${this.endDate}.pdf`;
        link.click();
      } catch (error) {
        console.error('Erreur lors du téléchargement du PDF:', error);
        alert('Échec du téléchargement du PDF.');
      }
    },

    async downloadExcel() {
      if (!this.startDate || !this.endDate) {
        alert('Veuillez sélectionner une période.');
        return;
      }
      try {
        const response = await axios.get('/api/rapports/prets/excel', {
          params: {
            start: this.startDate,
            end: this.endDate,
          },
          responseType: 'blob',
        });
        const blob = new Blob([response.data], {
          type: 'application/vnd.ms-excel',
        });
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = `rapport-prets-${this.startDate}_to_${this.endDate}.xlsx`;
        link.click();
      } catch (error) {
        console.error("Erreur lors du téléchargement de l'Excel:", error);
        alert("Échec du téléchargement de l'Excel.");
      }
    },
  },
};
</script>

<style scoped>
.container {
  max-width: 800px;
}
</style>
