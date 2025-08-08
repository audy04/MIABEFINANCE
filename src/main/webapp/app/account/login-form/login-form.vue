<template>
  <div class="modal-body">
    <div class="row justify-content-center">
      <div class="col-md-8">
        <b-alert
          show
          data-cy="loginError"
          variant="danger"
          v-if="authenticationError"
          v-html="t$('login.messages.error.authentication')"
        ></b-alert>
      </div>

      <div class="col-md-8">
        <b-form @submit.prevent="doLogin()">
          <b-form-group :label="t$('global.form[\'username.label\']')" label-for="username">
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
            />
          </b-form-group>

          <b-form-group :label="t$('login.form.password')" label-for="password">
            <b-form-input
              id="password"
              type="password"
              name="password"
              required
              aria-label="Password"
              :placeholder="t$('login.form[\'password.placeholder\']')"
              v-model="password"
              data-cy="password"
            />
          </b-form-group>

          <b-form-checkbox id="rememberMe" name="rememberMe" v-model="rememberMe">
            <span v-text="t$('login.form.rememberme')"></span>
          </b-form-checkbox>

          <div class="mt-3">
            <b-button data-cy="submit" type="submit" variant="primary" v-text="t$('login.form.button')"></b-button>
          </div>
        </b-form>

        <p class="mt-4"></p>

        <div>
          <b-alert show variant="warning">
            <b-link
              :to="'/account/reset/request'"
              class="alert-link"
              v-text="t$('login.password.forgot')"
              data-cy="forgetYourPasswordSelector"
            ></b-link>
          </b-alert>
        </div>

        <div>
          <b-alert show variant="warning">
            <span v-text="t$('global.messages.info.register.noaccount')"></span>
            <b-link :to="'/register'" class="alert-link" v-text="t$('global.messages.info.register.link')"></b-link>
          </b-alert>
        </div>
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
