<script>
// Adresse de l'API (meme serveur Tomcat que la page une fois deployee)
const API = '/centre-medical/api/patient?id='

export default {
  data() {
    return {
      chargement: true,   // true tant que l'API n'a pas repondu
      erreur: null,       // message si quelque chose ne va pas
      patient: null       // le JSON recu de l'API
    }
  },

  async mounted() {
    // 1. On lit l'id dans l'adresse de la page : .../fiche/?id=7
    const id = new URLSearchParams(window.location.search).get('id')

    // 2. On appelle l'API, qui renvoie la fiche en JSON
    try {
      const reponse = await fetch(API + encodeURIComponent(id))
      const donnees = await reponse.json()
      if (donnees.erreur) {
        this.erreur = donnees.erreur
      } else {
        this.patient = donnees          // Vue met la page a jour tout seul
      }
    } catch (e) {
      this.erreur = "Impossible de contacter l'API."
    } finally {
      this.chargement = false
    }
  },

  methods: {
    /** Affiche la valeur suivie de son unite, ou "-" si elle est absente. */
    avecUnite(valeur, unite) {
      return (valeur === undefined || valeur === null) ? '-' : valeur + ' ' + unite
    }
  }
}
</script>

<template>
  <header><strong>Centre médical — Fiche patient</strong></header>

  <main>
    <p v-if="chargement">Chargement...</p>

    <p v-else-if="erreur" class="alerte">{{ erreur }}</p>

    <div v-else>
      <h1>{{ patient.nom }} {{ patient.prenom }}</h1>

      <p><strong>N° patient :</strong> {{ patient.id }}</p>
      <p><strong>Date de naissance :</strong> {{ patient.dateNaissance }} ({{ patient.age }} ans)</p>
      <p><strong>Sexe :</strong> {{ patient.sexe === 'M' ? 'Masculin' : 'Féminin' }}</p>
      <p><strong>Téléphone :</strong> {{ patient.telephone || '-' }}</p>
      <p><strong>Adresse :</strong> {{ patient.adresse || '-' }}</p>
      <p><strong>Groupe sanguin :</strong> {{ patient.groupeSanguin || '-' }}</p>
      <p><strong>Allergies :</strong> {{ patient.allergies || '-' }}</p>

      <h2>QR code</h2>
      <img v-if="patient.qrcode" :src="patient.qrcode" alt="QR code du patient" width="200" height="200">
      <p v-else>Pas encore de QR code.</p>

      <h2>Consultations</h2>
      <p v-if="patient.consultations.length === 0">Aucune consultation.</p>

      <div class="consultation" v-for="(c, index) in patient.consultations" :key="index">
        <h3>{{ c.dateHeure }} — {{ c.etablissement }}</h3>
        <p><strong>Médecin :</strong> {{ c.medecin }}</p>
        <p>
          <strong>Température :</strong> {{ avecUnite(c.temperature, '°C') }} |
          <strong>Pouls :</strong> {{ avecUnite(c.pouls, '/min') }} |
          <strong>Poids :</strong> {{ avecUnite(c.poids, 'kg') }} |
          <strong>Tension :</strong> {{ c.tension || '-' }}
        </p>

        <p v-if="c.ordonnance.length === 0"><em>Pas d'ordonnance.</em></p>
        <table v-else>
          <thead>
            <tr><th>Médicament</th><th>Posologie</th></tr>
          </thead>
          <tbody>
            <tr v-for="ligne in c.ordonnance" :key="ligne.medicament">
              <td>{{ ligne.medicament }}</td>
              <td>{{ ligne.posologie }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </main>
</template>

<style>
body    { font-family: sans-serif; background: #f4f6f8; margin: 0; color: #222; }
header  { background: #1e5a8a; color: #fff; padding: 10px 20px; }
main    { max-width: 900px; margin: 30px auto; background: #fff; padding: 25px;
          border-radius: 6px; box-shadow: 0 1px 4px rgba(0, 0, 0, .1); }
.alerte { background: #fdecea; color: #b3261e; padding: 10px; border-radius: 4px; }
table   { width: 100%; border-collapse: collapse; margin-top: 10px; }
th, td  { padding: 8px; border-bottom: 1px solid #ddd; text-align: left; }
.consultation    { border: 1px solid #ddd; border-radius: 6px; padding: 10px 15px; margin: 12px 0; }
.consultation h3 { margin: 4px 0 8px; }
</style>