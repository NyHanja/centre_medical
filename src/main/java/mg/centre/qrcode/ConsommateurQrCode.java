package mg.centre.qrcode;

import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

import mg.centre.dao.PatientDAO;
import mg.centre.messagerie.Rabbit;
import mg.centre.model.Patient;
import mg.centre.util.Config;

public class ConsommateurQrCode {

    public static void main(String[] args) throws Exception {
        String queue = (args.length > 0) ? args[0] : Config.get("rabbitmq.queue");

        PatientDAO dao = new PatientDAO();
        GenerateurQrCode generateur = new GenerateurQrCode();

        Connection connexion = Rabbit.fabrique().newConnection();
        Channel canal = connexion.createChannel();
        canal.queueDeclare(queue, true, false, false, null);
        canal.basicQos(1);

        System.out.println(" [*] Consommateur QR code en attente sur '" + queue + "'. CTRL+C pour quitter.");

        DeliverCallback reception = (consumerTag, livraison) -> {
            String message = new String(livraison.getBody(), StandardCharsets.UTF_8).trim();
            long numero = livraison.getEnvelope().getDeliveryTag();
            System.out.println(" [x] Message recu : id = " + message);

            try {
                int id = Integer.parseInt(message);
                Patient p = dao.findById(id);

                if (p == null) {
                    System.out.println("     Patient " + id + " introuvable : message ignore.");
                } else if (generateur.existe(p)) {
                    System.out.println("     Le QR code du patient " + id + " existe deja.");
                } else {
                    generateur.generer(p);
                }
                canal.basicAck(numero, false);

            } catch (Exception e) {
                System.err.println("     Erreur pour le message '" + message + "' : " + e.getMessage());
                canal.basicNack(numero, false, false);
            }
        };

        canal.basicConsume(queue, false, reception, consumerTag -> { });
    }
}