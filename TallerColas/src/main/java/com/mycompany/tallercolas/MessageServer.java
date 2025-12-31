package com.mycompany.tallercolas;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * A simple in‑memory message server implemented with a BlockingQueue.
 *
 * <p>This class simulates a minimal message broker for demonstration
 * purposes. Messages are stored in an internal queue. The first
 * component that obtains a reference to this class effectively
 * "creates" the message server in the current JVM. Subsequent
 * components share the same queue. Messages remain in the queue
 * until removed by {@link #receive()}.</p>
 */
public final class MessageServer {

    /** The internal queue holding messages. */
    private static final BlockingQueue<String> QUEUE = new LinkedBlockingQueue<>();

    // Private constructor to prevent instantiation
    private MessageServer() {
    }

    /**
     * Sends a message to the server.
     *
     * @param message the message body to enqueue
     */
    public static void send(String message) {
        if (message == null) {
            return;
        }
        QUEUE.offer(message);
        // Print to console to emulate server‑side logging.
        System.out.println("[Servidor] Mensaje encolado: " + message);
    }

    /**
     * Receives a single message from the server.
     *
     * @return the message or {@code null} if the queue is empty
     */
    public static String receive() {
        String msg = QUEUE.poll();
        if (msg != null) {
            System.out.println("[Servidor] Mensaje entregado: " + msg);
        } else {
            System.out.println("[Servidor] No hay mensajes en cola");
        }
        return msg;
    }

    /**
     * Returns a snapshot of all messages currently in the queue without
     * removing them.
     *
     * @return list of queued messages
     */
    public static List<String> peekAll() {
        return new ArrayList<>(QUEUE);
    }
}