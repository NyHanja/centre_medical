package mg.centre.messagerie;

import com.rabbitmq.client.ConnectionFactory;

import mg.centre.util.Config;

/**
 * Prepare la connexion au serveur RabbitMQ (parametres lus dans db.properties).
 */
public final class Rabbit {

    private Rabbit() {
    }

    public static ConnectionFactory fabrique() {
        ConnectionFactory fabrique = new ConnectionFactory();
        fabrique.setHost(Config.get("rabbitmq.host"));
        fabrique.setPort(Integer.parseInt(Config.get("rabbitmq.port")));
        fabrique.setUsername(Config.get("rabbitmq.user"));
        fabrique.setPassword(Config.get("rabbitmq.password"));
        return fabrique;
    }
}