package com.messagerie.client.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Socket client for network communication with server
 */
public class SocketClient {
    
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8888;
    
    private String host;
    private int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private MessageListener messageListener;
    private boolean connected;
    private Thread listenerThread;
    
    public SocketClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.connected = false;
    }
    
    public SocketClient() {
        this(DEFAULT_HOST, DEFAULT_PORT);
    }
    
    /**
     * Connect to server
     */
    public boolean connect() {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connected = true;
            
            // Start listener thread
            listenerThread = new Thread(this::listenForMessages);
            listenerThread.setDaemon(true);
            listenerThread.start();
            
            return true;
        } catch (IOException e) {
            System.err.println("Error connecting to server: " + e.getMessage());
            connected = false;
            return false;
        }
    }
    
    /**
     * Disconnect from server
     */
    public void disconnect() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Send message to server
     */
    public void sendMessage(String message) {
        if (out != null && connected) {
            out.println(message);
        }
    }
    
    /**
     * Listen for messages from server
     */
    private void listenForMessages() {
        try {
            String message;
            while (connected && (message = in.readLine()) != null) {
                System.out.println("SocketClient: Received message: " + message);
                if (messageListener != null) {
                    messageListener.onMessageReceived(message);
                } else {
                    System.out.println("SocketClient: Warning - message received but no listener set!");
                }
            }
        } catch (IOException e) {
            if (connected) {
                System.err.println("Error reading from server: " + e.getMessage());
                if (messageListener != null) {
                    messageListener.onConnectionLost();
                }
            }
        }
    }
    
    /**
     * Set message listener
     */
    public void setMessageListener(MessageListener listener) {
        this.messageListener = listener;
    }
    
    /**
     * Check if connected
     */
    public boolean isConnected() {
        return connected;
    }
    
    /**
     * Interface for message listener
     */
    public interface MessageListener {
        void onMessageReceived(String message);
        void onConnectionLost();
    }
}

