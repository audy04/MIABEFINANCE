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
              <div class="hero-content-wrapper">
                <h1 class="display-3 fw-bold text-white mb-4 animate__animated animate__fadeInDown">
                  <span class="orange-gradient-text">Bienvenue</span> dans votre microfinance digitale
                </h1>
                <p class="hero-subtitle text-white mb-5 animate__animated animate__fadeInUp animate__delay-1s">
                  Effectuez vos transactions en toute sécurité avec notre plateforme innovante
                </p>
                <div class="hero-buttons animate__animated animate__bounceIn animate__delay-2s">
                  <router-link to="/login" class="btn btn-orange btn-lg px-5 py-3 me-3"> Commencer maintenant </router-link>
                  <router-link to="/register" class="btn btn-outline-light btn-lg px-5 py-3"> S'inscrire gratuitement </router-link>
                </div>
                <div class="hero-stats mt-5 animate__animated animate__fadeIn animate__delay-3s">
                  <div class="d-flex justify-content-center gap-5 flex-wrap">
                    <div class="stat-item">
                      <div class="stat-number">100+</div>
                      <div class="stat-label">Clients actifs</div>
                    </div>
                    <div class="stat-divider"></div>
                    <div class="stat-item">
                      <div class="stat-number">24/7</div>
                      <div class="stat-label">Service disponible</div>
                    </div>
                    <div class="stat-divider"></div>
                    <div class="stat-item">
                      <div class="stat-number">99.9%</div>
                      <div class="stat-label">Satisfaction</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Features Section -->
    <section class="features-section py-6">
      <div class="container">
        <div class="section-header text-center mb-6">
          <h2 class="display-4 fw-bold position-relative d-inline-block">
            Nos <span class="blue-text">Services</span>
            <span class="section-divider"></span>
          </h2>
          <p class="lead text-muted mt-3">Découvrez comment nous transformons votre expérience financière</p>
        </div>

        <div class="row g-5">
          <div class="col-lg-4 col-md-6" v-for="(feature, index) in features" :key="index">
            <div class="feature-card text-center p-5 rounded-4 h-100" :class="feature.cardClass">
              <div class="feature-icon-wrapper mb-4">
                <div class="icon-circle" :class="feature.iconClass">
                  <i :class="feature.icon"></i>
                </div>
              </div>
              <h3 class="h4 fw-bold mb-3">{{ feature.title }}</h3>
              <p class="mb-4">{{ feature.description }}</p>
              <div class="feature-stats">
                <div class="stat-badge" :class="feature.badgeClass">{{ feature.stat }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Team Section -->
    <section id="equipe" class="team-section py-6">
      <div class="container">
        <div class="section-header text-center mb-6">
          <h2 class="display-4 fw-bold position-relative d-inline-block">
            Notre <span class="orange-text">Équipe</span>
            <span class="section-divider"></span>
          </h2>
          <p class="lead text-muted mt-3">Rencontrez les experts qui font la différence</p>
        </div>

        <div class="row g-5 justify-content-center">
          <div class="col-xl-3 col-lg-4 col-md-6" v-for="(member, index) in teamMembers" :key="index">
            <div class="team-card text-center p-4 rounded-4 shadow-lg position-relative overflow-hidden">
              <div class="team-card-inner">
                <div class="member-photo-wrapper mb-4 mx-auto position-relative">
                  <div class="photo-frame">
                    <img :src="member.photo" :alt="member.name" class="rounded-circle img-fluid" />
                  </div>
                  <div class="member-badge" :class="member.badgeClass">{{ member.badge }}</div>
                  <div class="social-links position-absolute w-100 h-100 top-0 start-0 d-flex align-items-center justify-content-center">
                    <a href="#" class="social-link"><i class="fab fa-linkedin-in"></i></a>
                    <a href="#" class="social-link"><i class="fab fa-twitter"></i></a>
                    <a href="#" class="social-link"><i class="fas fa-envelope"></i></a>
                  </div>
                </div>
                <h4 class="fw-bold mb-2">{{ member.name }}</h4>
                <p class="position-text mb-3">{{ member.position }}</p>
                <div class="expertise-tags">
                  <span class="expertise-tag" v-for="(tag, tagIndex) in member.expertise" :key="tagIndex">{{ tag }}</span>
                </div>
              </div>
              <div class="team-card-overlay"></div>
            </div>
          </div>
        </div>

        <div class="text-center mt-6">
          <button class="btn btn-orange-outline btn-lg px-5 py-3"><i class="fas fa-users me-2"></i>Rejoindre notre équipe</button>
        </div>
      </div>
    </section>

    <!-- CTA Section -->
    <section class="cta-section py-6">
      <div class="container">
        <div class="cta-card rounded-4 p-5 text-center position-relative overflow-hidden">
          <div class="cta-background"></div>
          <div class="position-relative z-1">
            <h2 class="display-5 fw-bold text-white mb-4">Prêt à révolutionner votre gestion financière ?</h2>
            <p class="lead text-light mb-5">Rejoignez notre plateforme dès aujourd'hui et bénéficiez de nos services premium</p>
            <div class="cta-buttons">
              <router-link to="/register" class="btn btn-light btn-lg px-5 py-3 me-3">
                <i class="fas fa-gem me-2"></i>Essai gratuit
              </router-link>
              <router-link to="/contact" class="btn btn-outline-light btn-lg px-5 py-3">
                <i class="fas fa-comment-alt me-2"></i>Nous contacter
              </router-link>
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
          badge: 'Fondateur',
          badgeClass: 'badge-orange',
          expertise: ['Leadership', 'Finance', 'Stratégie'],
        },
        {
          name: 'Panawé BATANADO',
          position: 'Co-Fondateur, Conseiller DG',
          photo: '/content/images/slide_deux.jpg',
          badge: 'Expert',
          badgeClass: 'badge-blue',
          expertise: ['Conseil', 'Management', 'Développement'],
        },
        {
          name: 'Ferdinand Alou P. BATANA',
          position: 'Directeur Innovation et SI',
          photo: '/content/images/slide_deux.jpg',
          badge: 'Innovation',
          badgeClass: 'badge-orange',
          expertise: ['Technologie', 'Innovation', 'SI'],
        },
        {
          name: 'Paul SEDJRO',
          position: 'Adjoint Directeur Académique',
          photo: '/content/images/slide_deux.jpg',
          badge: 'Académique',
          badgeClass: 'badge-blue',
          expertise: ['Éducation', 'Formation', 'Mentorat'],
        },
      ],
      features: [
        {
          title: 'Communauté Croissante',
          description: 'Rejoignez notre communauté en pleine croissance et bénéficiez de nos services premium.',
          icon: 'fas fa-users fa-2x',
          stat: '+100 Clients',
          cardClass: 'feature-card-blue',
          iconClass: 'icon-circle-blue',
          badgeClass: 'badge-blue',
        },
        {
          title: 'Tontines Simplifiées',
          description: 'Gérez vos tontines en ligne simplement et efficacement avec notre interface intuitive.',
          icon: 'fas fa-hand-holding-usd fa-2x',
          stat: '100% Digital',
          cardClass: 'feature-card-orange',
          iconClass: 'icon-circle-orange',
          badgeClass: 'badge-orange',
        },
        {
          title: 'Prêts Accessibles',
          description: 'Obtenez des microcrédits adaptés à vos besoins avec des conditions avantageuses.',
          icon: 'fas fa-piggy-bank fa-2x',
          stat: 'Taux Préférentiels',
          cardClass: 'feature-card-blue-dark',
          iconClass: 'icon-circle-blue-dark',
          badgeClass: 'badge-blue',
        },
      ],
    };
  },
  mounted() {
    this.initCarousel();
  },
  methods: {
    initCarousel() {
      const bootstrapAny = (window as any).bootstrap;
      if (bootstrapAny && bootstrapAny.Carousel) {
        new bootstrapAny.Carousel('#heroCarousel', {
          interval: 5000,
          ride: 'carousel',
        });
      }
    },
  },
});
</script>

<style scoped>
/* ==========================================================================
    Variables et styles globaux
    ========================================================================== */
.home-page {
  font-family: 'Inter', 'Segoe UI', system-ui, sans-serif;
  overflow-x: hidden;
  background: #ffffff;
}

/* ==========================================================================
    Couleurs principales
    ========================================================================== */
.blue-gradient {
  background: linear-gradient(135deg, #0a1929 0%, #1e3c72 100%);
}

.blue-gradient-light {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
}

.blue-gradient-dark {
  background: linear-gradient(135deg, #0a1929 0%, #14213d 100%);
}

.orange-gradient {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
}

.orange-gradient-light {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
}

.orange-gradient-dark {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
}

/* ==========================================================================
    Hero Section
    ========================================================================== */
.hero-section {
  height: 100vh;
  min-height: 700px;
  position: relative;
  overflow: hidden;
}

.carousel-item {
  height: 100vh;
  min-height: 700px;
}

.carousel-item img {
  object-fit: cover;
  width: 100%;
  height: 100%;
  filter: brightness(0.6);
}

.hero-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(10, 25, 41, 0.85) 0%, rgba(30, 60, 114, 0.85) 100%);
  z-index: 1;
  display: flex;
  align-items: center;
}

.hero-content-wrapper {
  max-width: 800px;
  margin: 0 auto;
  padding: 3rem;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(15px);
  border-radius: 24px;
  border: 1px solid rgba(255, 107, 53, 0.2);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.orange-gradient-text {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 800;
}

.hero-subtitle {
  font-size: 1.25rem;
  font-weight: 300;
  letter-spacing: 0.5px;
  color: rgba(255, 255, 255, 0.9);
}

.hero-buttons {
  display: flex;
  gap: 1rem;
  justify-content: center;
  flex-wrap: wrap;
}

.hero-stats {
  background: rgba(30, 60, 114, 0.4);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 2rem;
  margin-top: 3rem;
  border: 1px solid rgba(255, 107, 53, 0.2);
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 2.5rem;
  font-weight: 800;
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

.stat-label {
  font-size: 1rem;
  color: rgba(255, 255, 255, 0.9);
  margin-top: 0.5rem;
  font-weight: 500;
}

.stat-divider {
  width: 1px;
  background: rgba(255, 107, 53, 0.4);
  height: 50px;
  align-self: center;
}

/* ==========================================================================
    Carousel Styles
    ========================================================================== */
.carousel-indicators {
  bottom: 40px;
  z-index: 2;
}

.carousel-indicators button {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.3);
  border: 2px solid transparent;
  margin: 0 8px;
  transition: all 0.3s ease;
}

.carousel-indicators button.active {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  transform: scale(1.3);
  border-color: white;
}

.carousel-control-prev,
.carousel-control-next {
  width: 70px;
  height: 70px;
  background: rgba(30, 60, 114, 0.7);
  backdrop-filter: blur(5px);
  border-radius: 50%;
  top: 50%;
  transform: translateY(-50%);
  margin: 0 30px;
  border: 2px solid rgba(255, 107, 53, 0.3);
  transition: all 0.3s ease;
}

.carousel-control-prev:hover,
.carousel-control-next:hover {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  transform: translateY(-50%) scale(1.1);
  border-color: rgba(255, 255, 255, 0.5);
}

.carousel-caption h2 {
  font-size: 4rem;
  background: linear-gradient(135deg, #ffffff 0%, #ffd9c8 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: none;
  font-weight: 800;
  letter-spacing: 1px;
}

/* ==========================================================================
    Features Section
    ========================================================================== */
.py-6 {
  padding-top: 6rem;
  padding-bottom: 6rem;
}

.features-section {
  background: linear-gradient(135deg, #f8faff 0%, #ffffff 100%);
}

.section-header {
  margin-bottom: 5rem;
}

.blue-text {
  color: #1e3c72;
  position: relative;
}

.orange-text {
  color: #e6891e;
  position: relative;
}

.blue-text::after,
.orange-text::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 0;
  width: 100%;
  height: 6px;
  border-radius: 3px;
  z-index: -1;
}

.blue-text::after {
  background: rgba(30, 60, 114, 0.2);
}

.orange-text::after {
  background: rgba(255, 107, 53, 0.2);
}

.section-divider {
  position: absolute;
  bottom: -12px;
  left: 50%;
  transform: translateX(-50%);
  width: 120px;
  height: 5px;
  background: linear-gradient(90deg, #1e3c72, #1e3c72);
  border-radius: 3px;
}

.team-section .section-divider {
  background: linear-gradient(90deg, #e6891e, #e6891e);
}

.feature-card {
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  border: none;
  position: relative;
  overflow: hidden;
  background: white;
  box-shadow: 0 10px 30px rgba(30, 60, 114, 0.08);
}

.feature-card-blue {
  border-top: 5px solid #1e3c72;
}

.feature-card-orange {
  border-top: 5px solid#e6891e;
}

.feature-card-blue-dark {
  border-top: 5px solid #0a1929;
}

.feature-card:hover {
  transform: translateY(-20px);
  box-shadow: 0 30px 60px rgba(30, 60, 114, 0.15) !important;
}

.icon-circle {
  width: 100px;
  height: 100px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: white;
  font-size: 2.2rem;
  transition: all 0.4s ease;
}

.icon-circle-blue {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
}

.icon-circle-orange {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
}

.icon-circle-blue-dark {
  background: linear-gradient(135deg, #0a1929 0%, #14213d 100%);
}

.feature-card:hover .icon-circle-blue {
  background: linear-gradient(135deg, #0a1929 0%, #1e3c72 100%);
  transform: rotate(15deg) scale(1.1);
}

.feature-card:hover .icon-circle-orange {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  transform: rotate(15deg) scale(1.1);
}

.feature-card:hover .icon-circle-blue-dark {
  background: linear-gradient(135deg, #070f1a 0%, #0a1929 100%);
  transform: rotate(15deg) scale(1.1);
}

.stat-badge {
  display: inline-block;
  padding: 0.6rem 1.8rem;
  color: white;
  border-radius: 25px;
  font-weight: 700;
  font-size: 0.95rem;
  letter-spacing: 0.5px;
}

.badge-blue {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
}

.badge-orange {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
}

/* ==========================================================================
    Team Section
    ========================================================================== */
.team-section {
  background: linear-gradient(135deg, #ffffff 0%, #f0f7ff 100%);
  position: relative;
}

.team-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 150px;
  background: linear-gradient(to bottom, #ffffff, transparent);
}

.team-card {
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  background: white;
  border: none;
  border-top: 5px solid#e6891e;
}

.team-card-inner {
  position: relative;
  z-index: 2;
}

.team-card:hover {
  transform: translateY(-15px) scale(1.03);
  box-shadow: 0 40px 80px rgba(255, 107, 53, 0.15) !important;
  border-top-color: #cc5500;
}

.team-card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.03), rgba(255, 107, 53, 0.01));
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 1;
}

.team-card:hover .team-card-overlay {
  opacity: 1;
}

.member-photo-wrapper {
  width: 200px;
  position: relative;
}

.photo-frame {
  width: 160px;
  height: 160px;
  margin: 0 auto;
  border-radius: 50%;
  padding: 5px;
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  position: relative;
}

.photo-frame img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
  border: 5px solid white;
}

.member-badge {
  position: absolute;
  top: 15px;
  right: 20px;
  color: white;
  padding: 0.4rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 700;
  letter-spacing: 0.5px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
}

.badge-orange {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
}

.badge-blue {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
}

.social-links {
  opacity: 0;
  transition: all 0.4s ease;
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.95), rgba(255, 107, 53, 0.95));
  border-radius: 50%;
  transform: scale(0.8);
}

.team-card:hover .social-links {
  opacity: 1;
  transform: scale(1);
}

.social-link {
  width: 45px;
  height: 45px;
  background: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #e6891e;
  text-decoration: none;
  transition: all 0.3s ease;
  margin: 0 6px;
  font-size: 1.1rem;
}

.social-link:hover {
  background: #1e3c72;
  color: white;
  transform: translateY(-5px) scale(1.1);
}

.position-text {
  color: #1e3c72;
  font-weight: 600;
  font-size: 1rem;
}

.expertise-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  justify-content: center;
}

.expertise-tag {
  background: linear-gradient(135deg, #f0f7ff, #e6f0ff);
  color: #1e3c72;
  padding: 0.4rem 1rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  border: 2px solid rgba(30, 60, 114, 0.1);
}

/* ==========================================================================
    CTA Section
    ========================================================================== */
.cta-section {
  background: linear-gradient(135deg, #0a1929 0%, #1e3c72 100%);
}

.cta-card {
  background: linear-gradient(135deg, rgba(10, 25, 41, 0.95), rgba(30, 60, 114, 0.95));
  border: 3px solid rgba(255, 107, 53, 0.3);
  position: relative;
  overflow: hidden;
}

.cta-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(circle at 20% 80%, rgba(255, 107, 53, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(30, 60, 114, 0.1) 0%, transparent 50%);
}

/* ==========================================================================
    Buttons
    ========================================================================== */
.btn-orange {
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  border: none;
  padding: 1.2rem 3rem;
  font-weight: 700;
  letter-spacing: 0.5px;
  border-radius: 50px;
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
  color: white;
  box-shadow: 0 10px 30px rgba(255, 107, 53, 0.3);
}

.btn-orange::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.6s ease;
}

.btn-orange:hover::before {
  left: 100%;
}

.btn-orange:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(255, 107, 53, 0.5);
  background: linear-gradient(135deg, #e6891e 0%, #e6891e 100%);
}

.btn-outline-light {
  border-width: 2px;
  border-radius: 50px;
  padding: 1.2rem 3rem;
  font-weight: 700;
  transition: all 0.4s ease;
  background: transparent;
  color: white;
}

.btn-outline-light:hover {
  background: white;
  color: #1e3c72;
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(255, 255, 255, 0.2);
}

.btn-orange-outline {
  border: 3px solid#e6891e;
  color: #e6891e;
  border-radius: 50px;
  padding: 1.2rem 3rem;
  font-weight: 700;
  transition: all 0.4s ease;
  background: transparent;
}

.btn-orange-outline:hover {
  background: linear-gradient(135deg, #e6891e 0%, #e6891e 100%);
  color: white;
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(255, 107, 53, 0.3);
  border-color: transparent;
}

.btn-light {
  background: white;
  color: #1e3c72;
  border: none;
  border-radius: 50px;
  padding: 1.2rem 3rem;
  font-weight: 700;
  transition: all 0.4s ease;
  box-shadow: 0 10px 30px rgba(255, 255, 255, 0.2);
}

.btn-light:hover {
  background: #f8faff;
  color: #1e3c72;
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(255, 255, 255, 0.3);
}

/* ==========================================================================
    Animations
    ========================================================================== */
.animate__animated {
  --animate-duration: 1s;
}

/* ==========================================================================
    Responsive
    ========================================================================== */
@media (max-width: 768px) {
  .hero-section h1 {
    font-size: 2rem;
  }

  .hero-content-wrapper {
    padding: 2rem 1.5rem;
    margin: 1rem;
  }

  .hero-buttons {
    flex-direction: column;
    align-items: center;
  }

  .hero-buttons .btn {
    width: 100%;
    max-width: 300px;
    margin-bottom: 1rem;
  }

  .hero-stats {
    padding: 1.5rem;
  }

  .hero-stats .d-flex {
    flex-direction: column;
    gap: 2rem;
  }

  .stat-divider {
    display: none;
  }

  .carousel-caption h2 {
    font-size: 1.8rem;
  }

  .carousel-control-prev,
  .carousel-control-next {
    width: 50px;
    height: 50px;
    margin: 0 15px;
  }

  .py-6 {
    padding-top: 4rem;
    padding-bottom: 4rem;
  }

  .section-header h2 {
    font-size: 2.2rem;
  }

  .team-card {
    max-width: 100%;
    margin-bottom: 2rem;
  }

  .member-photo-wrapper {
    width: 180px;
  }

  .photo-frame {
    width: 140px;
    height: 140px;
  }

  .btn-orange,
  .btn-outline-light,
  .btn-light,
  .btn-orange-outline {
    padding: 1rem 2rem;
    font-size: 1rem;
  }
}

@media (max-width: 576px) {
  .hero-section {
    height: 90vh;
    min-height: 600px;
  }

  .carousel-item {
    height: 90vh;
    min-height: 600px;
  }

  .hero-content-wrapper {
    padding: 1.5rem 1rem;
  }

  .hero-section h1 {
    font-size: 1.8rem;
  }

  .hero-subtitle {
    font-size: 1.1rem;
  }

  .stat-number {
    font-size: 2rem;
  }

  .carousel-caption h2 {
    font-size: 1.5rem;
  }
}

/* ==========================================================================
    Scrollbar personnalisé
    ========================================================================== */
::-webkit-scrollbar {
  width: 12px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #1e3c72 0%, #1e3c72 100%);
  border-radius: 6px;
}

::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #0a1929 0%, #0a1929 100%);
}
</style>
