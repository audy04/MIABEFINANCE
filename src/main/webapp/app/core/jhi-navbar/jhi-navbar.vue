<template>
  <b-navbar data-cy="navbar" toggleable="md" type="dark" class="custom-navbar">
    <b-navbar-brand class="logo" b-link to="/">
      <span class="logo-img"></span>
      <span v-text="t$('global.title')" class="navbar-title"></span>
      <span class="navbar-version">{{ version }}</span>
    </b-navbar-brand>

    <b-navbar-toggle
      right
      class="jh-navbar-toggler d-lg-none"
      href="javascript:void(0);"
      data-toggle="collapse"
      target="header-tabs"
      aria-expanded="false"
      aria-label="Toggle navigation"
    >
      <font-awesome-icon icon="bars" />
    </b-navbar-toggle>

    <b-collapse is-nav id="header-tabs">
      <b-navbar-nav class="ml-auto">
        <b-nav-item to="/" exact class="nav-item-custom">
          <span class="nav-link-content">
            <font-awesome-icon icon="home" class="nav-icon" />
            <span v-text="t$('global.menu.home')" class="nav-text"></span>
          </span>
        </b-nav-item>

        <!-- Entités masquées
        <b-nav-item-dropdown right id="entity-menu" v-if="authenticated" active-class="active" class="pointer" data-cy="entity">
          <template #button-content>
            <span class="navbar-dropdown-menu">
              <font-awesome-icon icon="th-list" />
              <span class="no-bold" v-text="t$('global.menu.entities.main')"></span>
            </span>
          </template>
          <entities-menu></entities-menu>
        </b-nav-item-dropdown>
        -->

        <b-nav-item-dropdown
          right
          id="admin-menu"
          v-if="hasAnyAuthority('ROLE_ADMIN') && authenticated"
          :class="{ 'router-link-active': subIsActive('/admin') }"
          active-class="active"
          class="pointer nav-dropdown-custom"
          data-cy="adminMenu"
        >
          <template #button-content>
            <span class="navbar-dropdown-menu">
              <font-awesome-icon icon="users-cog" class="nav-icon" />
              <span class="no-bold" v-text="t$('global.menu.admin.main')"></span>
            </span>
          </template>
          <b-dropdown-item to="/admin/user-management" active-class="active" class="dropdown-item-custom">
            <font-awesome-icon icon="users" class="dropdown-icon" />
            <span v-text="t$('global.menu.admin.userManagement')"></span>
          </b-dropdown-item>
          <b-dropdown-item to="/admin/metrics" active-class="active" class="dropdown-item-custom">
            <font-awesome-icon icon="tachometer-alt" class="dropdown-icon" />
            <span v-text="t$('global.menu.admin.metrics')"></span>
          </b-dropdown-item>
          <b-dropdown-item to="/admin/health" active-class="active" class="dropdown-item-custom">
            <font-awesome-icon icon="heart" class="dropdown-icon" />
            <span v-text="t$('global.menu.admin.health')"></span>
          </b-dropdown-item>
          <b-dropdown-item to="/admin/configuration" active-class="active" class="dropdown-item-custom">
            <font-awesome-icon icon="cogs" class="dropdown-icon" />
            <span v-text="t$('global.menu.admin.configuration')"></span>
          </b-dropdown-item>
          <b-dropdown-item to="/admin/logs" active-class="active" class="dropdown-item-custom">
            <font-awesome-icon icon="tasks" class="dropdown-icon" />
            <span v-text="t$('global.menu.admin.logs')"></span>
          </b-dropdown-item>
          <b-dropdown-item v-if="openAPIEnabled" to="/admin/docs" active-class="active" class="dropdown-item-custom">
            <font-awesome-icon icon="book" class="dropdown-icon" />
            <span v-text="t$('global.menu.admin.apidocs')"></span>
          </b-dropdown-item>
        </b-nav-item-dropdown>

        <b-nav-item-dropdown
          id="languagesnavBarDropdown"
          right
          v-if="languages && Object.keys(languages).length > 1"
          class="nav-dropdown-custom"
        >
          <template #button-content>
            <font-awesome-icon icon="flag" class="nav-icon" />
            <span class="no-bold" v-text="t$('global.menu.language')"></span>
          </template>
          <b-dropdown-item
            v-for="(value, key) in languages"
            :key="`lang-${key}`"
            @click="changeLanguage(key)"
            :class="{ active: isActiveLanguage(key) }"
            class="dropdown-item-custom"
          >
            {{ value.name }}
          </b-dropdown-item>
        </b-nav-item-dropdown>

        <b-nav-item-dropdown
          right
          href="javascript:void(0);"
          id="account-menu"
          :class="{ 'router-link-active': subIsActive('/account') }"
          active-class="active"
          class="pointer nav-dropdown-custom"
          data-cy="accountMenu"
        >
          <template #button-content>
            <span class="navbar-dropdown-menu">
              <font-awesome-icon icon="user" class="nav-icon" />
              <span class="no-bold" v-text="t$('global.menu.account.main')"></span>
            </span>
          </template>
          <b-dropdown-item
            data-cy="settings"
            to="/account/settings"
            v-if="authenticated"
            active-class="active"
            class="dropdown-item-custom"
          >
            <font-awesome-icon icon="wrench" class="dropdown-icon" />
            <span v-text="t$('global.menu.account.settings')"></span>
          </b-dropdown-item>
          <b-dropdown-item
            data-cy="passwordItem"
            to="/account/password"
            v-if="authenticated"
            active-class="active"
            class="dropdown-item-custom"
          >
            <font-awesome-icon icon="lock" class="dropdown-icon" />
            <span v-text="t$('global.menu.account.password')"></span>
          </b-dropdown-item>
          <b-dropdown-item
            data-cy="logout"
            v-if="authenticated"
            @click="logout()"
            id="logout"
            active-class="active"
            class="dropdown-item-custom"
          >
            <font-awesome-icon icon="sign-out-alt" class="dropdown-icon" />
            <span v-text="t$('global.menu.account.logout')"></span>
          </b-dropdown-item>
          <b-dropdown-item
            data-cy="login"
            v-if="!authenticated"
            @click="showLogin()"
            id="login"
            active-class="active"
            class="dropdown-item-custom"
          >
            <font-awesome-icon icon="sign-in-alt" class="dropdown-icon" />
            <span v-text="t$('global.menu.account.login')"></span>
          </b-dropdown-item>
          <b-dropdown-item
            data-cy="register"
            to="/register"
            id="register"
            v-if="!authenticated"
            active-class="active"
            class="dropdown-item-custom"
          >
            <font-awesome-icon icon="user-plus" class="dropdown-icon" />
            <span v-text="t$('global.menu.account.register')"></span>
          </b-dropdown-item>
        </b-nav-item-dropdown>
      </b-navbar-nav>
    </b-collapse>
  </b-navbar>
</template>

<script lang="ts" src="./jhi-navbar.component.ts"></script>

<style scoped>
/* ==========================================================================
    Variables de couleurs
    ========================================================================== */
.custom-navbar {
  background: linear-gradient(135deg, #0e2f45 0%, #1a4d6d 50%) !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  padding: 0.5rem 1rem;
  border-bottom: 3px solid #e6891e;
}

/* ==========================================================================
    Version et titre
    ========================================================================== */
.navbar-version {
  font-size: 0.65em;
  background-color: #e6891e;
  color: white;
  padding: 2px 6px;
  border-radius: 12px;
  margin-left: 8px;
  font-weight: 600;
}

.navbar-title {
  display: inline-block;
  font-weight: 700;
  font-size: 1.4rem;
  color: white;
  text-shadow: 1px 1px 2px rgba(237, 226, 226, 0.3);
}

/* ==========================================================================
    Logo styles
    ========================================================================== */
.navbar-brand.logo {
  padding: 0 15px;
  transition: transform 0.3s ease;
}

.navbar-brand.logo:hover {
  transform: translateY(-2px);
}

.logo .logo-img {
  height: 45px;
  display: inline-block;
  vertical-align: middle;
  width: 45px;
  transition: transform 0.3s ease;
}

.logo-img {
  height: 100%;
  background: url('/content/images/logo-jhipster.png') no-repeat center center;
  background-size: contain;
  width: 100%;
  filter: drop-shadow(0 0 0.1rem #e6891e) brightness(1.1);
  margin: 0 10px 0 5px;
  border-radius: 8px;
}

/* ==========================================================================
    Items de navigation
    ========================================================================== */
.nav-item-custom .nav-link {
  color: #e3f2fd !important;
  padding: 12px 20px !important;
  margin: 0 4px;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-weight: 500;
}

.nav-item-custom .nav-link:hover {
  background-color: rgba(255, 107, 53, 0.15) !important;
  color: #ffffff !important;
  transform: translateY(-2px);
}

.nav-item-custom .nav-link.router-link-active {
  background-color: #e6891e !important;
  color: white !important;
  box-shadow: 0 4px 8px rgba(255, 107, 53, 0.3);
}

.nav-link-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-icon {
  font-size: 1rem;
  color: #ffa726;
}

/* ==========================================================================
    Dropdowns
    ========================================================================== */
.nav-dropdown-custom .dropdown-toggle {
  color: #e3f2fd !important;
  padding: 12px 20px !important;
  margin: 0 4px;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-weight: 500;
  border: none;
}

.nav-dropdown-custom .dropdown-toggle:hover {
  background-color: rgba(255, 107, 53, 0.15) !important;
  color: #ffffff !important;
  transform: translateY(-2px);
}

.nav-dropdown-custom.show .dropdown-toggle {
  background-color: #e6891e !important;
  color: white !important;
  box-shadow: 0 4px 8px rgba(255, 107, 53, 0.3);
}

/* ==========================================================================
    Items de dropdown
    ========================================================================== */
.dropdown-item-custom {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px !important;
  color: #2a5298 !important;
  transition: all 0.2s ease;
  font-weight: 500;
  border-left: 3px solid transparent;
}

.dropdown-item-custom:hover {
  background-color: #e3f2fd !important;
  color: #e6891e !important;
  border-left-color: #e6891e;
  transform: translateX(4px);
}

.dropdown-item-custom.active {
  background-color: #e6891e !important;
  color: white !important;
  border-left-color: #0b1c3c;
}

.dropdown-icon {
  color: #2a5298;
  width: 16px;
}

.dropdown-item-custom:hover .dropdown-icon {
  color: #e6891e;
}

.dropdown-item-custom.active .dropdown-icon {
  color: white;
}

/* ==========================================================================
    Menu dropdown
    ========================================================================== */
.navbar-dropdown-menu {
  display: flex;
  align-items: center;
  gap: 8px;
}

.no-bold {
  font-weight: 500;
}

/* ==========================================================================
    Responsive
    ========================================================================== */
@media screen and (min-width: 768px) {
  .jh-navbar-toggler {
    display: none;
  }
}

@media screen and (min-width: 768px) and (max-width: 1150px) {
  .nav-text {
    display: none;
  }

  .navbar-dropdown-menu span:not(.nav-icon) {
    display: none;
  }
}

@media screen and (max-width: 767px) {
  .custom-navbar {
    padding: 0.5rem;
  }

  .nav-item-custom .nav-link,
  .nav-dropdown-custom .dropdown-toggle {
    padding: 10px 15px !important;
    margin: 2px 0;
  }

  .dropdown-menu {
    border: none;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    border-radius: 8px;
  }
}

/* ==========================================================================
    Animation du toggle
    ========================================================================== */
.jh-navbar-toggler {
  border: none;
  padding: 8px 12px;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.jh-navbar-toggler:hover {
  background-color: rgba(255, 107, 53, 0.2);
}

.jh-navbar-toggler:focus {
  outline: 2px solid #e6891e;
  outline-offset: 2px;
}
</style>
