package com.mycompany.tallercolas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Simple Swing GUI that demonstrates sending and receiving messages via
 * {@link MessageServer}. This application defines two panels: one for
 * composing a message (invoice number, client and value) and another
 * for displaying received messages. A third button allows the user to
 * inspect the contents of the message queue.
 */
public class MessageClientGUI extends JFrame {
    // Fields for sending
    private final JTextField numFacturaSendField = new JTextField(15);
    private final JTextField clienteSendField = new JTextField(15);
    private final JTextField valorSendField = new JTextField(15);

    // Fields for receiving
    private final JTextField numFacturaRecvField = new JTextField(15);
    private final JTextField clienteRecvField = new JTextField(15);
    private final JTextField valorRecvField = new JTextField(15);

    // Constructor sets up the UI
    public MessageClientGUI() {
        super("Demo Servidor de Mensajería Java");
        initUI();
    }

    /**
     * Initialise the user interface components and layout.
     */
    private void initUI() {
        // Panels for grouping components
        JPanel sendPanel = new JPanel(new GridBagLayout());
        sendPanel.setBorder(BorderFactory.createTitledBorder("Enviar Mensaje"));
        JPanel recvPanel = new JPanel(new GridBagLayout());
        recvPanel.setBorder(BorderFactory.createTitledBorder("Mensaje Recibido"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Sending panel fields
        gbc.gridx = 0;
        gbc.gridy = 0;
        sendPanel.add(new JLabel("Número Factura:"), gbc);
        gbc.gridx = 1;
        sendPanel.add(numFacturaSendField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        sendPanel.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1;
        sendPanel.add(clienteSendField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        sendPanel.add(new JLabel("Valor:"), gbc);
        gbc.gridx = 1;
        sendPanel.add(valorSendField, gbc);

        JButton enviarButton = new JButton("Enviar Mensaje");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        sendPanel.add(enviarButton, gbc);

        // Receiving panel fields
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = 0;
        recvPanel.add(new JLabel("Número Factura:"), gbc);
        gbc.gridx = 1;
        recvPanel.add(numFacturaRecvField, gbc);
        numFacturaRecvField.setEditable(false);

        gbc.gridx = 0;
        gbc.gridy = 1;
        recvPanel.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1;
        recvPanel.add(clienteRecvField, gbc);
        clienteRecvField.setEditable(false);

        gbc.gridx = 0;
        gbc.gridy = 2;
        recvPanel.add(new JLabel("Valor:"), gbc);
        gbc.gridx = 1;
        recvPanel.add(valorRecvField, gbc);
        valorRecvField.setEditable(false);

        JButton recibirButton = new JButton("Recibir Mensaje");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        recvPanel.add(recibirButton, gbc);

        // Button to view queue contents
        JButton verColaButton = new JButton("Ver Cola");

        // Add action listeners
        enviarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                enviarMensaje();
            }
        });

        recibirButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recibirMensaje();
            }
        });

        verColaButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarCola();
            }
        });

        // Layout main frame
        setLayout(new BorderLayout(10, 10));
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.add(sendPanel);
        centerPanel.add(recvPanel);
        add(centerPanel, BorderLayout.CENTER);
        add(verColaButton, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /**
     * Gather input fields and send the composed message to the server.
     */
    private void enviarMensaje() {
        String factura = numFacturaSendField.getText().trim();
        String cliente = clienteSendField.getText().trim();
        String valor = valorSendField.getText().trim();
        if (factura.isEmpty() || cliente.isEmpty() || valor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos para enviar el mensaje.",
                    "Campos faltantes", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Compose a simple delimited message
        String message = factura + "|" + cliente + "|" + valor;
        MessageServer.send(message);
        JOptionPane.showMessageDialog(this, "Mensaje enviado al servidor de colas.");
        // Optionally, clear send fields
        numFacturaSendField.setText("");
        clienteSendField.setText("");
        valorSendField.setText("");
    }

    /**
     * Retrieve a message from the server and populate the receive fields.
     */
    private void recibirMensaje() {
        String message = MessageServer.receive();
        if (message == null) {
            JOptionPane.showMessageDialog(this, "No hay mensajes para recibir.");
            return;
        }
        // Parse the message
        String[] parts = message.split("\\|");
        if (parts.length >= 3) {
            numFacturaRecvField.setText(parts[0]);
            clienteRecvField.setText(parts[1]);
            valorRecvField.setText(parts[2]);
        } else {
            numFacturaRecvField.setText("");
            clienteRecvField.setText("");
            valorRecvField.setText("");
        }
    }

    /**
     * Display the current contents of the message queue to the user.
     */
    private void mostrarCola() {
        java.util.List<String> mensajes = MessageServer.peekAll();
        if (mensajes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "La cola está vacía.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String msg : mensajes) {
                sb.append(msg).append("\n");
            }
            JTextArea textArea = new JTextArea(sb.toString());
            textArea.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(textArea),
                    "Contenido de la Cola", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Entry point of the application.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        // Ensure the UI is created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new MessageClientGUI().setVisible(true);
        });
    }
}