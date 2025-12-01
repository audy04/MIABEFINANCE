<template>
  <div class="login-container">
    <div class="login-card">
      <!-- En-tête avec logo -->
      <div class="login-header">
        <div class="logo-container">
          <div class="logo-circle">
            <span class="logo-text">MF</span>
          </div>
          <h2 class="app-name">Connexion</h2>
        </div>
        <p class="welcome-text">Bienvenue, veuillez vous connecter à votre compte</p>
      </div>

      <!-- Message d'erreur -->
      <b-alert
        show
        data-cy="loginError"
        variant="danger"
        v-if="authenticationError"
        v-html="t$('login.messages.error.authentication')"
        class="error-alert"
      ></b-alert>

      <!-- Formulaire -->
      <div class="form-wrapper">
        <b-form @submit.prevent="doLogin()" class="login-form">
          <!-- Champ Username -->
          <div class="form-group">
            <label for="username" class="form-label">
              {{ t$("global.form['username.label']") }}
            </label>
            <div class="input-group">
              <div class="input-icon">
                <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
                  <path
                    d="M10 10C12.3012 10 14.1667 8.13452 14.1667 5.83333C14.1667 3.53215 12.3012 1.66667 10 1.66667C7.69882 1.66667 5.83333 3.53215 5.83333 5.83333C5.83333 8.13452 7.69882 10 10 10Z"
                    fill="#667085"
                  />
                  <path
                    d="M10 11.6667C6.77834 11.6667 2.5 13.395 2.5 16.6667V18.3333H17.5V16.6667C17.5 13.395 13.2217 11.6667 10 11.6667Z"
                    fill="#667085"
                  />
                </svg>
              </div>
              <b-form-input
                id="username"
                type="text"
                name="username"
                autofocus
                required
                aria-label="Username"
                :placeholder="t$('global.form[\'username.placeholder\']')"
                v-model="login"
                data-cy="username"
                class="form-input"
              />
            </div>
          </div>

          <!-- Champ Password -->
          <div class="form-group">
            <label for="password" class="form-label">
              {{ t$('login.form.password') }}
            </label>
            <div class="input-group">
              <div class="input-icon">
                <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
                  <path
                    d="M15.8333 9.16667H4.16667C3.24619 9.16667 2.5 9.91286 2.5 10.8333V16.6667C2.5 17.5871 3.24619 18.3333 4.16667 18.3333H15.8333C16.7538 18.3333 17.5 17.5871 17.5 16.6667V10.8333C17.5 9.91286 16.7538 9.16667 15.8333 9.16667Z"
                    stroke="#667085"
                    stroke-width="1.5"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                  <path
                    d="M5.83333 9.16667V5.83333C5.83333 4.72827 6.27232 3.66846 7.05372 2.88706C7.83512 2.10565 8.89493 1.66667 10 1.66667C11.1051 1.66667 12.1649 2.10565 12.9463 2.88706C13.7277 3.66846 14.1667 4.72827 14.1667 5.83333V9.16667"
                    stroke="#667085"
                    stroke-width="1.5"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                </svg>
              </div>
              <b-form-input
                id="password"
                type="password"
                name="password"
                required
                aria-label="Password"
                :placeholder="t$('login.form[\'password.placeholder\']')"
                v-model="password"
                data-cy="password"
                class="form-input"
              />
            </div>
          </div>

          <!-- Remember Me & Forgot Password -->
          <div class="form-options">
            <b-form-checkbox id="rememberMe" name="rememberMe" v-model="rememberMe" class="remember-checkbox">
              <span v-text="t$('login.form.rememberme')"></span>
            </b-form-checkbox>

            <b-link
              :to="'/account/reset/request'"
              class="forgot-link"
              v-text="t$('login.password.forgot')"
              data-cy="forgetYourPasswordSelector"
            ></b-link>
          </div>

          <!-- Bouton Submit -->
          <b-button data-cy="submit" type="submit" class="login-button" v-text="t$('login.form.button')"></b-button>

          <!-- Séparateur -->
          <div class="separator">
            <span class="separator-line"></span>
            <span class="separator-text">Ou</span>
            <span class="separator-line"></span>
          </div>

          <!-- Lien d'inscription -->
          <div class="register-section">
            <span v-text="t$('global.messages.info.register.noaccount')"></span>
            <b-link :to="'/register'" class="register-link" v-text="t$('global.messages.info.register.link')"></b-link>
          </div>
        </b-form>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import axios from 'axios';
import { defineComponent, ref, type Ref, inject } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import type AccountService from '../account.service';
import { useLoginModal } from '@/account/login-modal';

interface Authority {
  authority: string;
}

interface UserAccount {
  authorities?: Authority[] | string[];
  login?: string;
  [key: string]: any;
}

export default defineComponent({
  compatConfig: { MODE: 3 },
  setup() {
    const authenticationError = ref(false);
    const login = ref('');
    const password = ref('');
    const rememberMe = ref(false);

    const { hideLogin } = useLoginModal();
    const route = useRoute();
    const router = useRouter();
    const accountService = inject<AccountService>('accountService');
    const { t: t$ } = useI18n();

    if (!accountService) {
      throw new Error('AccountService is not provided');
    }

    const doLogin = async () => {
      try {
        // Authentification
        const authResponse = await axios.post('api/authenticate', {
          username: login.value,
          password: password.value,
          rememberMe: rememberMe.value,
        });

        // Gestion du token
        const bearerToken = authResponse.headers.authorization;
        if (bearerToken?.startsWith('Bearer ')) {
          const jwt = bearerToken.substring(7);
          if (rememberMe.value) {
            localStorage.setItem('jhi-authenticationToken', jwt);
            sessionStorage.removeItem('jhi-authenticationToken');
          } else {
            sessionStorage.setItem('jhi-authenticationToken', jwt);
            localStorage.removeItem('jhi-authenticationToken');
          }
        }

        // Récupération des infos du compte
        const accountResponse = await accountService.retrieveAccount();
        console.log('Informations récupérées:', accountResponse);

        if (accountResponse && accountResponse.authorities) {
          const roles = accountResponse.authorities;

          if (roles.includes('ROLE_CLIENT')) {
            await router.replace('/dashboard-client');
          } else if (roles.includes('ROLE_AGENT')) {
            await router.replace('/dashboard-agent');
          } else if (roles.includes('ROLE_ADMIN')) {
            await router.replace('/dashboard-admin');
          } else if (roles.includes('ROLE_GERANT')) {
            await router.replace('/dashboard-gerant');
          } else {
            await router.replace('/dashboard');
          }
        } else {
          console.warn('Impossible de récupérer les infos du compte.');
          await router.replace('/dashboard');
        }

        authenticationError.value = false;
        hideLogin();

        if (route.path === '/forbidden') {
          router.go(-1);
        }
      } catch (error) {
        console.error('Login error:', error);
        authenticationError.value = true;
      }
    };

    return {
      authenticationError,
      login,
      password,
      rememberMe,
      doLogin,
      t$,
    };
  },
});
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.login-card {
  background: white;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  padding: 40px;
  width: 100%;
  max-width: 450px;
  transition: transform 0.3s ease;
}

.login-card:hover {
  transform: translateY(-5px);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.logo-circle {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #e6891e 0%, #ff8c42 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-text {
  color: white;
  font-size: 24px;
  font-weight: bold;
}

.app-name {
  color: #004e89;
  font-size: 28px;
  font-weight: 700;
  margin: 0;
}

.welcome-text {
  color: #667085;
  font-size: 16px;
  margin: 0;
  line-height: 1.5;
}

.error-alert {
  border-radius: 12px;
  border: 1px solid #fda29b;
  background: #fef3f2;
  color: #b42318;
  margin-bottom: 24px;
  padding: 16px;
}

.form-wrapper {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 24px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #344054;
  font-size: 14px;
}

.input-group {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  z-index: 1;
  pointer-events: none;
}

.form-input {
  width: 100%;
  padding: 12px 16px 12px 48px;
  border: 1px solid #d0d5dd;
  border-radius: 12px;
  font-size: 16px;
  color: #344054;
  background: white;
  transition: all 0.3s ease;
}

.form-input:focus {
  border-color: #004e89;
  box-shadow: 0 0 0 3px rgba(0, 78, 137, 0.1);
  outline: none;
}

.form-input::placeholder {
  color: #98a2b3;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.remember-checkbox {
  color: #475467;
  font-size: 14px;
}

.forgot-link {
  color: #004e89;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: color 0.2s ease;
}

.forgot-link:hover {
  color: #ff6b35;
  text-decoration: underline;
}

.login-button {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #0d2a40 0%, #054577 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 24px;
}

.login-button:hover {
  background: linear-gradient(135deg, #003a66 0%, #004e89 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 78, 137, 0.2);
}

.login-button:active {
  transform: translateY(0);
}

.separator {
  display: flex;
  align-items: center;
  margin: 32px 0;
  color: #98a2b3;
  font-size: 14px;
}

.separator-line {
  flex: 1;
  height: 1px;
  background: #eaecf0;
}

.separator-text {
  padding: 0 16px;
  color: #98a2b3;
}

.register-section {
  text-align: center;
  padding: 20px;
  background: #f9fafb;
  border-radius: 12px;
  color: #475467;
  font-size: 14px;
}

.register-link {
  color: #ff6b35;
  text-decoration: none;
  font-weight: 600;
  margin-left: 4px;
  transition: color 0.2s ease;
}

.register-link:hover {
  color: #004e89;
  text-decoration: underline;
}

/* Responsive Design */
@media (max-width: 768px) {
  .login-card {
    padding: 32px 24px;
    margin: 20px;
  }

  .app-name {
    font-size: 24px;
  }

  .welcome-text {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .form-options {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .login-card {
    padding: 24px 20px;
  }
}
</style>
