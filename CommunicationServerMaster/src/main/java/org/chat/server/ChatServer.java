package org.chat.server;
import jakarta.persistence.EntityManagerFactory;
import org.chat.server.config.DatabaseManager;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
import java.net.Socket;
import java.security.KeyStore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private static final int PORT = 12345;
    private static final Map<String, List<ClientHandler>> rooms = new HashMap<>();

    public static void main(String[] args) {
        EntityManagerFactory emf = DatabaseManager.getEntityManagerFactory();
        System.out.println("Conexão com o banco de dados estabelecida com sucesso!");

        try {
            char[] keystorePassword = "Segura@2025".toCharArray();
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(ChatServer.class.getClassLoader().getResourceAsStream("security/keystore.jks"), keystorePassword);
            System.out.println("Keystore carregado com sucesso.");

            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(keyStore, keystorePassword);
            System.out.println("KeyManagerFactory inicializado com sucesso.");

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(kmf.getKeyManagers(), null, null);
            System.out.println("SSLContext inicializado com sucesso.");

            SSLServerSocket serverSocket = (SSLServerSocket) sslContext.getServerSocketFactory().createServerSocket(PORT);
            System.out.println("Servidor de chat iniciado na porta " + PORT + " com TLS/SSL...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                if (clientSocket instanceof SSLSocket sslSocket) {
                    System.out.println("Novo cliente conectado: " + sslSocket.getInetAddress());
                    System.out.println("Protocolo SSL/TLS: " + sslSocket.getSession().getProtocol());
                    System.out.println("Cipher Suite: " + sslSocket.getSession().getCipherSuite());
                }
                ClientHandler clientHandler = new ClientHandler(clientSocket, rooms);
                Thread clientThread = new Thread(clientHandler);
                clientThread.start();
            }
        } catch (Exception e) {
            System.err.println("Erro ao iniciar o servidor SSL: " + e.getMessage());
            e.printStackTrace();
        } finally {
            emf.close();
            System.out.println("Conexão com o banco fechada.");
        }
    }

    public static synchronized void addToRoom(String roomId, ClientHandler client) {
        rooms.computeIfAbsent(roomId, k -> new CopyOnWriteArrayList<>()).add(client);
    }

    public static synchronized void removeFromRoom(String roomName, ClientHandler client) {
        List<ClientHandler> clients = rooms.get(roomName);
        if (clients != null) {
            clients.remove(client);
            if (clients.isEmpty()) {
                rooms.remove(roomName);
            }
        }
    }

    public static synchronized void removeRoom(String roomName) {
        rooms.remove(roomName);
    }

    public static synchronized void broadcastMessage(String roomName, String message) {
        List<ClientHandler> clients = rooms.get(roomName);
        if (clients != null) {
            for (ClientHandler client : clients) {
                client.sendMessage(message);
            }
        }
    }
}