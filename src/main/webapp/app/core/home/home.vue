<template>
  <div class="home-page">
    <!-- Hero Section with Enhanced Carousel -->
    <section class="hero-section position-relative">
      <div id="heroCarousel" class="carousel slide carousel-fade" data-bs-ride="carousel" data-bs-interval="5000">
        <div class="carousel-indicators">
          <button
            v-for="i in 3"
            :key="i"
            type="button"
            data-bs-target="#heroCarousel"
            :data-bs-slide-to="i - 1"
            :class="{ active: i === 1 }"
            :aria-label="'Slide ' + i"
          ></button>
        </div>

        <div class="carousel-inner">
          <div class="carousel-item active">
            <img src="/content/images/slide.jpg" class="d-block w-100" alt="Microfinance digitale" />
            <div class="carousel-caption d-none d-md-block">
              <h2>Solutions financières innovantes</h2>
            </div>
          </div>
          <div class="carousel-item">
            <img src="/content/images/slide_deux.jpg" class="d-block w-100" alt="Transactions sécurisées" />
            <div class="carousel-caption d-none d-md-block">
              <h2>Transactions 100% sécurisées</h2>
            </div>
          </div>
          <div class="carousel-item">
            <img src="/content/images/slide_trois.jpeg" class="d-block w-100" alt="Équipe professionnelle" />
            <div class="carousel-caption d-none d-md-block">
              <h2>Une équipe à votre écoute</h2>
            </div>
          </div>
        </div>

        <button class="carousel-control-prev" type="button" data-bs-target="#heroCarousel" data-bs-slide="prev">
          <span class="carousel-control-prev-icon" aria-hidden="true"></span>
          <span class="visually-hidden">Précédent</span>
        </button>
        <button class="carousel-control-next" type="button" data-bs-target="#heroCarousel" data-bs-slide="next">
          <span class="carousel-control-next-icon" aria-hidden="true"></span>
          <span class="visually-hidden">Suivant</span>
        </button>
      </div>

      <div class="hero-overlay">
        <div class="container h-100">
          <div class="row h-100 align-items-center">
            <div class="col-12 text-center">
              <h1 class="display-3 fw-bold text-white mb-4 animate__animated animate__fadeInDown">
                Bienvenue dans votre microfinance digitale
              </h1>
              <p class="lead text-white mb-5 animate__animated animate__fadeInUp animate__delay-1s">
                Effectuez vos transactions en toute sécurité avec notre plateforme innovante
              </p>
              <router-link to="/login" class="btn btn-primary btn-lg px-5 py-3 animate__animated animate__bounceIn animate__delay-2s">
                Commencer <i class="fas fa-arrow-right ms-2"></i>
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Features Section -->
    <section class="features-section py-5 bg-light">
      <div class="container">
        <div class="row g-4">
          <div class="col-md-4">
            <div class="feature-card text-center p-4 rounded-4 shadow-sm h-100">
              <div class="icon-wrapper mb-4">
                <i class="fas fa-users fa-3x text-primary"></i>
              </div>
              <h3 class="h4 fw-bold mb-3">+100 Clients actifs</h3>
              <p class="mb-0">Rejoignez notre communauté en pleine croissance et bénéficiez de nos services premium.</p>
            </div>
          </div>
          <div class="col-md-4">
            <div class="feature-card text-center p-4 rounded-4 shadow-sm h-100">
              <div class="icon-wrapper mb-4">
                <i class="fas fa-hand-holding-usd fa-3x text-success"></i>
              </div>
              <h3 class="h4 fw-bold mb-3">Tontines simplifiées</h3>
              <p class="mb-0">Gérez vos tontines en ligne simplement et efficacement avec notre interface intuitive.</p>
            </div>
          </div>
          <div class="col-md-4">
            <div class="feature-card text-center p-4 rounded-4 shadow-sm h-100">
              <div class="icon-wrapper mb-4">
                <i class="fas fa-piggy-bank fa-3x text-warning"></i>
              </div>
              <h3 class="h4 fw-bold mb-3">Prêts accessibles</h3>
              <p class="mb-0">Obtenez des microcrédits adaptés à vos besoins avec des conditions avantageuses.</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Team Section -->
    <section id="equipe" class="team-section py-5">
      <div class="container">
        <div class="section-header text-center mb-5">
          <h2 class="display-4 fw-bold text-dark-blue position-relative d-inline-block">
            Notre Équipe
            <span class="section-divider"></span>
          </h2>
          <p class="lead text-muted">Découvrez les experts qui font de notre plateforme une référence</p>
        </div>

        <div class="row g-4 justify-content-center">
          <div class="col-lg-3 col-md-6" v-for="(member, index) in teamMembers" :key="index">
            <div class="team-card text-center p-4 rounded-4 shadow position-relative overflow-hidden">
              <div class="member-photo mb-3 mx-auto position-relative">
                <img :src="member.photo" :alt="member.name" class="rounded-circle img-fluid" />
                <div class="social-links position-absolute w-100 h-100 top-0 start-0 d-flex align-items-center justify-content-center">
                  <a href="#" class="text-white mx-2"><i class="fab fa-linkedin-in"></i></a>
                  <a href="#" class="text-white mx-2"><i class="fab fa-twitter"></i></a>
                </div>
              </div>
              <h4 class="fw-bold mb-1">{{ member.name }}</h4>
              <p class="text-muted mb-3">{{ member.position }}</p>
              <div class="bg-primary position-absolute bottom-0 start-0 w-100" style="height: 3px"></div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script lang="ts">
import { defineComponent } from 'vue';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';

declare global {
  interface BootstrapCarouselOptions {
    interval?: number;
    ride?: string;
  }
  interface BootstrapCarousel {
    new (element: string | Element, options?: BootstrapCarouselOptions): any;
  }
  interface Window {
    bootstrap: {
      Carousel: BootstrapCarousel;
    };
  }
}
export default defineComponent({
  name: 'HomePage',
  data() {
    return {
      teamMembers: [
        {
          name: 'Pawou P. BATANA',
          position: 'Co-Fondateur, Directeur Général',
          photo: '/content/images/slide.jpg',
        },
        {
          name: 'Panawé BATANADO',
          position: 'Co-Fondateur, Conseiller DG',
          photo: '/content/images/slide_deux.jpg',
        },
        {
          name: 'Ferdinand Alou P. BATANA',
          position: 'Directeur Innovation et SI',
          photo: '/content/images/slide_deux.jpg',
        },
        {
          name: 'Paul SEDJRO',
          position: 'Adjoint Directeur Académique',
          photo: '/content/images/slide_deux.jpg',
        },
      ],
    };
  },
  mounted() {
    // Initialisation manuelle du carrousel
    this.initCarousel();
  },
  methods: {
    initCarousel() {
      // Solution 1: Utilisation directe de Bootstrap
      const bootstrapAny = (window as any).bootstrap;
      if (bootstrapAny && bootstrapAny.Carousel) {
        new bootstrapAny.Carousel('#heroCarousel', {
          interval: 5000,
          ride: 'carousel',
        });
      } else {
        const carouselElement = document.getElementById('heroCarousel');
        if (carouselElement && bootstrapAny && bootstrapAny.Carousel) {
          new bootstrapAny.Carousel(carouselElement, {
            interval: 5000,
          });
        }
      }
    },
  },
});
</script>

<style scoped>
.body {
  background-color: rgba(255, 255, 255, 0.5);
}
.home-page {
  font-family: 'Poppins', sans-serif;
  overflow-x: hidden;
}

/* Hero Section */
.hero-section {
  height: 100vh;
  position: relative;
  overflow: hidden;
}

.carousel-item {
  height: 100vh;
}

.carousel-item img {
  object-fit: cover;
  width: 100%;
  height: 100%;
}
.hero-content {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5); /* Overlay sombre pour améliorer la lisibilité */
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-indicators {
  bottom: 20px;
}

.carousel-indicators button {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.5);
  border: none;
  margin: 0 5px;
}
.carousel-caption {
  bottom: 15%;
}

.carousel-indicators .active {
  background-color: #fff;
}

/* Style des flèches de navigation */
.carousel-control-prev,
.carousel-control-next {
  width: 5%;
  opacity: 0.8;
}

.carousel-control-prev,
.carousel-control-next {
  width: 5%;
  opacity: 0.8;
}

.carousel-control-prev:hover,
.carousel-control-next:hover {
  opacity: 1;
}

.carousel-caption h2 {
  font-size: 3rem;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.3), rgba(0, 0, 0, 0.7));
  z-index: 1;
}

/* Features Section */
.features-section {
  background-color: #f8f9fa;
}

.feature-card {
  background: white;
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.feature-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1) !important;
}

.icon-wrapper {
  width: 80px;
  height: 80px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(2, 13, 24, 0.1);
  border-radius: 50%;
}

/* Team Section */
.team-section {
  background: rgb(239, 239, 247);
}

.section-header h2 {
  padding-bottom: 15px;
}

.section-divider {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 3px;
  background: linear-gradient(to right, #1c558d, #1c3558);
}

.team-card {
  width: 100%;
  max-width: 250px;
  margin: 0 auto;
  padding: 20px;
  position: relative;
  overflow: hidden;
  background: white;
}

.team-card::after {
  content: '';
  position: absolute;
  bottom: -50%;
  left: 0;
  right: 0;
  height: 50%;
  background: linear-gradient(to bottom, rgba(255, 255, 255, 0.3), rgba(255, 255, 255, 0)); /* Dégradé pour l'effet miroir */
  transform: scaleY(-1);
  opacity: 0.5;
  transition: opacity 0.3s ease;
}

.team-card:hover {
  transform: scale(1.45);
  box-shadow: 0 10px 20px rgba(63, 41, 129, 0.2); /* Ombre plus prononcée */
}

.member-photo {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  overflow: hidden;
  border: 5px solid rgba(28, 85, 141, 0.1);
}

.member-photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.social-links {
  background: rgba(28, 85, 141, 0.8);
  border-radius: 50%;
  opacity: 0;
  transition: all 0.3s ease;
}

.team-card:hover .social-links {
  opacity: 1;
}

/* Buttons */
.btn-primary {
  background: linear-gradient(135deg, #1c558d, #1c3558);
  border: none;
  padding: 12px 30px;
  font-weight: 600;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
}

.btn-primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 20px rgba(28, 85, 141, 0.3);
}

/* Animations */
.animate__animated {
  --animate-duration: 1s;
}

/* Responsive Adjustments */
@media (max-width: 768px) {
  .hero-section h1 {
    font-size: 2.5rem;
  }

  .hero-section p {
    font-size: 1rem;
  }

  .carousel-caption h2 {
    font-size: 2rem;
  }
}
</style>
