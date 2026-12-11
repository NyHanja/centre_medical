<%@ page import="java.util.List, mg.centre.model.*" %>
<%
    Patient p = (Patient) request.getAttribute("patient");
    FormulaireConsultation f = (FormulaireConsultation) request.getAttribute("form");
    List<Etablissement> etablissements = (List<Etablissement>) request.getAttribute("etablissements");
    List<String> medicaments = (List<String>) request.getAttribute("medicaments");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Nouvelle consultation</title>
    <%@ include file="_style.jspf" %>
</head>
<body>
<%@ include file="_barre.jspf" %>
<main>
    <h1>Nouvelle consultation</h1>
    <p>Patient : <strong><%= Html.e(p.getNom()) %> <%= Html.e(p.getPrenom()) %></strong> (n&deg; <%= p.getId() %>)</p>

    <% if (request.getAttribute("erreur") != null) { %>
        <p class="alerte"><%= Html.e(request.getAttribute("erreur")) %></p>
    <% } %>

    <form method="post" action="<%= ctx %>/consultations/creer">
        <input type="hidden" name="idPatient" value="<%= p.getId() %>">

        <h2>Lieu et date</h2>
        <label>&Eacute;tablissement *</label>
        <select name="idEtablissement">
            <option value="">-- Choisir --</option>
            <% for (Etablissement e : etablissements) { %>
                <option value="<%= e.getId() %>"
                    <%= String.valueOf(e.getId()).equals(f.getIdEtablissement()) ? "selected" : "" %>>
                    <%= Html.e(e.getNom()) %>
                </option>
            <% } %>
        </select>

        <label>Date et heure *</label>
        <input type="datetime-local" name="dateHeure" value="<%= Html.e(f.getDateHeure()) %>">

        <h2>Param&egrave;tres du patient</h2>
        <label>Temp&eacute;rature (&deg;C)</label>
        <input type="text" name="temperature" placeholder="37.5" value="<%= Html.e(f.getTemperature()) %>">

        <label>Pouls (battements / minute)</label>
        <input type="text" name="pouls" placeholder="72" value="<%= Html.e(f.getPouls()) %>">

        <label>Poids (kg)</label>
        <input type="text" name="poids" placeholder="65" value="<%= Html.e(f.getPoids()) %>">

        <label>Tension</label>
        <input type="text" name="tension" placeholder="12/8" value="<%= Html.e(f.getTension()) %>">

        <h2>Ordonnance</h2>
        <table>
            <tr><th>M&eacute;dicament</th><th>Posologie</th></tr>
            <% for (int i = 1; i <= FormulaireConsultation.NB_LIGNES_ORDONNANCE; i++) { %>
            <tr>
                <td><input type="text" name="medicament<%= i %>" list="liste-medicaments"
                           value="<%= Html.e(f.medicament(i)) %>"></td>
                <td><input type="text" name="posologie<%= i %>" placeholder="1 comprim&eacute; 3 fois par jour"
                           value="<%= Html.e(f.posologie(i)) %>"></td>
            </tr>
            <% } %>
        </table>

        <datalist id="liste-medicaments">
            <% for (String m : medicaments) { %>
                <option value="<%= Html.e(m) %>">
            <% } %>
        </datalist>

        <button type="submit">Enregistrer la consultation</button>
        <a href="<%= ctx %>/patients/fiche?id=<%= p.getId() %>">Annuler</a>
    </form>
</main>
</body>
</html>