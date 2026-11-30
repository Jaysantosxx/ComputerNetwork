package org.chat.client;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.security.KeyStore;

public class ChatClient {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;
    private static final int MAX_RETRIES = 5;
    private static final int RETRY_DELAY_MS = 2000; // 2 segundos

    public static void main(String[] args) {
        startClient();
    }

    private static void startClient() {
        try {
            runClientSession();
        } catch (Exception e) {
            System.err.println("Erro ao executar o cliente: " + e.getMessage());
        }
        System.out.println("Cliente encerrado. Reinicie o programa para uma nova conexão.");
    }

    private static void runClientSession() throws Exception {
        SSLSocket socket = establishConnection();
        if (socket == null) {
            throw new Exception("Falha ao estabelecer conexão inicial com o servidor.");
        }

        try (
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                BufferedReader console = new BufferedReader(new InputStreamReader(System.in))
        ) {

            Thread receiveThread = new Thread(() -> {
                try {
                    String serverMessage;
                    while ((serverMessage = in.readLine()) != null) {
                        System.out.println(serverMessage);
                        if (serverMessage.startsWith("LOGOUT_SUCCESS") ||
                                serverMessage.startsWith("ACCOUNT_DELETED")) {
                            socket.close();
                            System.exit(0);
                        }
                    }
                } catch (IOException e) {
                    if (!socket.isClosed()) {
                        System.err.println("Conexão perdida: " + e.getMessage());
                    }
                }
            });
            receiveThread.start();

            String userInput;
            while ((userInput = console.readLine()) != null) {
                out.println(userInput);
                if ("LOGOUT".equalsIgnoreCase(userInput)) {
                    receiveThread.join(1000);
                    break;
                }
            }
        } finally {
            if (!socket.isClosed()) {
                socket.close();
            }
        }
    }

    private static SSLSocket establishConnection() throws Exception {
        char[] truststorePassword = "Segura@2025".toCharArray();
        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        trustStore.load(ChatClient.class.getClassLoader().getResourceAsStream("security/truststore.jks"), truststorePassword);
        System.out.println("Truststore carregado com sucesso.");

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);
        System.out.println("TrustManagerFactory inicializado com sucesso.");

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), null);
        System.out.println("SSLContext inicializado com sucesso.");

        // Tentativas de conexão
        int attempts = 0;
        while (attempts < MAX_RETRIES) {
            try {
                SSLSocket socket = (SSLSocket) sslContext.getSocketFactory().createSocket(HOST, PORT);
                System.out.println("Conectado ao servidor com TLS/SSL.");
                System.out.println("Protocolo SSL/TLS: " + socket.getSession().getProtocol());
                System.out.println("Cipher Suite: " + socket.getSession().getCipherSuite());
                return socket;
            } catch (IOException e) {
                attempts++;
                if (attempts == MAX_RETRIES) {
                    System.err.println("Não foi possível conectar ao servidor após " + MAX_RETRIES + " tentativas: " + e.getMessage());
                    return null;
                }
                System.out.println("Tentativa " + attempts + "/" + MAX_RETRIES + " falhou. Tentando novamente em " + (RETRY_DELAY_MS / 1000) + " segundos...");
                Thread.sleep(RETRY_DELAY_MS);
            }
        }
        return null;
    }
}