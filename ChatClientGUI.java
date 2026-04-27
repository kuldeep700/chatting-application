import java.awt.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class ChatClientGUI extends JFrame {

    private JTextArea chatArea;
    private JTextField messageField;
    private PrintWriter out;

    public ChatClientGUI() {
        setTitle("Chat App");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        chatArea = new JTextArea();
        chatArea.setEditable(false);

        messageField = new JTextField();
        JButton sendButton = new JButton("Send");

        JScrollPane scrollPane = new JScrollPane(chatArea);

        add(scrollPane, BorderLayout.CENTER);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add(messageField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);

        add(panel, BorderLayout.SOUTH);

        // Connect to server
        try {
            Socket socket = new Socket("localhost", 1234);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Read messages thread
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        chatArea.append(msg + "\n");
                    }
                } catch (Exception e) {}
            }).start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Server not running!");
        }

        // Send button action
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        setVisible(true);
    }

    private void sendMessage() {
        String msg = messageField.getText();
        if (!msg.isEmpty()) {
            out.println(msg);
            messageField.setText("");
        }
    }

    public static void main(String[] args) {
        new ChatClientGUI();
    }
}