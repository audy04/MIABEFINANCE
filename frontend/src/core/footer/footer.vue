<template>
  <div>
    <!-- Section FAQ et Contact -->
    <section class="footer-help py-5 mt-5">
      <div class="container">
        <h3 class="text-center mb-4">Besoin d'aide ?</h3>
        <div class="row">
          <div class="col-md-6">
            <h5>Comment créer un compte ?</h5>
            <p>Rendez-vous sur la page d'inscription et remplissez le formulaire. Vous recevrez une confirmation par email.</p>

            <h5>Comment rejoindre une tontine ?</h5>
            <p>Vous pouvez rejoindre une tontine active via votre tableau de bord dans la section "Tontines".</p>
          </div>

          <div class="col-md-6">
            <h5>Contactez-nous</h5>
            <p>Vous avez une question, un souci technique ou besoin d'assistance ?</p>
            <p>Email : <a href="mailto:support@miabefinance.tg" class="fw-bold">support@miabefinance.tg</a></p>
            <p>Siège : Lomé, Togo</p>
            <p>Horaires : lundi à vendredi, 8h - 17h</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script lang="ts" src="./footer.component.ts"></script>

<style scoped>
.footer-help {
  background: #f5f8fa;
  border-top: 3px solid #d08a3c;
}

.footer-help h3,
.footer-help h5 {
  color: #1f3a4d;
}

.footer-help a {
  color: #d08a3c;
}

.footer-help a:hover {
  color: #b37330;
}
</style>
