package mg.centre.messagerie;

import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

public class Consommateur {

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage : Consommateur <queue>");
            System.exit(1);
        }
        String queue = args[0];

        Connection connexion = Rabbit.fabrique().newConnection();
        Channel canal = connexion.createChannel();
        canal.queueDeclare(queue, true, false, false, null);

        System.out.println(" [*] En attente de messages sur '" + queue + "'. CTRL+C pour quitter.");

        DeliverCallback reception = (consumerTag, livraison) -> {
            String message = new String(livraison.getBody(), StandardCharsets.UTF_8);
            System.out.println(" [x] Recu : " + message);
        };

        canal.basicConsume(queue, true, reception, consumerTag -> { });
    }
}