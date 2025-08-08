import { defineStore } from 'pinia';

export interface Account {
  login?: string;
  authorities?: string[];
  // Ajoutez d'autres propriétés nécessaires
}

export interface AccountStateStorable {
  logon: boolean | null;
  userIdentity: Account | null;
  authenticated: boolean;
  profilesLoaded: boolean;
  ribbonOnProfiles: string;
  activeProfiles: string[];
  loading: boolean;
  error: string | null;
}

export const defaultAccountState: AccountStateStorable = {
  logon: null,
  userIdentity: null,
  authenticated: false,
  profilesLoaded: false,
  ribbonOnProfiles: '',
  activeProfiles: [],
  loading: false,
  error: null,
};

export const useAccountStore = defineStore('account', {
  state: (): AccountStateStorable => ({ ...defaultAccountState }),

  getters: {
    account: state => state.userIdentity || { authorities: [] },
    isAdmin: state => state.userIdentity?.authorities?.includes('ROLE_ADMIN'),
    isAgent: state => state.userIdentity?.authorities?.includes('ROLE_AGENT'),
    isManager: state => state.userIdentity?.authorities?.includes('ROLE_GERANT'),
  },

  actions: {
    async fetchAccount() {
      this.loading = true;
      this.error = null;
      try {
        const response = await fetch('/api/account');
        if (!response.ok) throw new Error('Unauthorized');

        const data = await response.json();
        this.setAuthentication(data);
      } catch (err) {
        this.error = err.message;
        this.logout();
      } finally {
        this.loading = false;
      }
    },

    authenticate(promise: Promise<any>) {
      this.logon = true;
      promise
        .then(() => this.fetchAccount())
        .catch(err => {
          this.error = err.message;
          this.logon = false;
        });
    },

    setAuthentication(identity: Account) {
      this.userIdentity = identity;
      this.authenticated = !!identity;
      this.logon = false;
    },

    logout() {
      this.userIdentity = null;
      this.authenticated = false;
      this.logon = null;
      localStorage.removeItem('jhi-authenticationToken');
      sessionStorage.removeItem('jhi-authenticationToken');
    },

    setProfilesLoaded() {
      this.profilesLoaded = true;
    },

    setActiveProfiles(profiles: string[]) {
      this.activeProfiles = profiles;
    },

    setRibbonOnProfiles(ribbon: string) {
      this.ribbonOnProfiles = ribbon;
    },
  },
});
