package mg.centre.messagerie;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.MessageProperties;

public class Producteur {

    public static void envoyer(String queue, String message) throws IOException, TimeoutException {
        try (Connection connexion = Rabbit.fabrique().newConnection();
             Channel canal = connexion.createChannel()) {

            canal.queueDeclare(queue, true, false, false, null);

            canal.basicPublish("", queue,
                    MessageProperties.PERSISTENT_TEXT_PLAIN,
                    message.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage : Producteur <queue> <message>");
            System.exit(1);
        }
        envoyer(args[0], args[1]);
        System.out.println(" [x] Envoye dans '" + args[0] + "' : " + args[1]);
    }
}