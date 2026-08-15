package task_2.src;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * src.ChatBotGUI
 * ----------
 * A simple, real-time Swing chat window. Messages are appended to a
 * styled JTextPane (bot messages in blue, user messages in dark gray),
 * each with a timestamp. Enter or the Send button submits a message.
 */
public class ChatBotGUI extends JFrame {

    private final ChatEngine chatEngine;
    private final JTextPane chatPane;
    private final JTextField inputField;
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

    public ChatBotGUI(ChatEngine chatEngine) {
        super("CampusBot - Java NLP FAQ Chatbot");
        this.chatEngine = chatEngine;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 640);
        setMinimumSize(new Dimension(420, 400));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        chatPane = new JTextPane();
        chatPane.setEditable(false);
        chatPane.setBackground(new Color(245, 247, 250));
        chatPane.setMargin(new Insets(12, 12, 12, 12));
        chatPane.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(chatPane);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.setBackground(Color.WHITE);

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JButton sendButton = new JButton("Send");
        sendButton.setFocusPainted(false);
        sendButton.setBackground(new Color(37, 99, 235));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 14));

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        JLabel title = new JLabel("  CampusBot", SwingConstants.LEFT);
        title.setOpaque(true);
        title.setBackground(new Color(37, 99, 235));
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(12, 4, 12, 4));
        add(title, BorderLayout.NORTH);

        ActionListener sendAction = e -> handleSend();
        sendButton.addActionListener(sendAction);
        inputField.addActionListener(sendAction);

        appendMessage("CampusBot", "Hi! I'm CampusBot. Ask me a frequently asked question, "
                + "or say hello to get started.", new Color(29, 78, 216));

        inputField.requestFocusInWindow();
    }

    private void handleSend() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        inputField.setText("");

        appendMessage("You", text, new Color(55, 65, 81));

        // Run the (lightweight) NLP matching off the input a beat later so the
        // UI updates immediately; for heavier ML models this keeps the GUI responsive.
        SwingUtilities.invokeLater(() -> {
            String response = chatEngine.respond(text);
            appendMessage("CampusBot", response, new Color(29, 78, 216));
        });
    }

    private void appendMessage(String sender, String message, Color color) {
        try {
            StyledDocument doc = chatPane.getStyledDocument();

            SimpleAttributeSet nameStyle = new SimpleAttributeSet();
            StyleConstants.setForeground(nameStyle, color);
            StyleConstants.setBold(nameStyle, true);
            StyleConstants.setFontSize(nameStyle, 13);

            SimpleAttributeSet timeStyle = new SimpleAttributeSet();
            StyleConstants.setForeground(timeStyle, new Color(150, 150, 150));
            StyleConstants.setFontSize(timeStyle, 11);

            SimpleAttributeSet bodyStyle = new SimpleAttributeSet();
            StyleConstants.setForeground(bodyStyle, new Color(31, 41, 55));
            StyleConstants.setFontSize(bodyStyle, 14);

            String time = LocalTime.now().format(timeFormat);
            doc.insertString(doc.getLength(), sender + "  ", nameStyle);
            doc.insertString(doc.getLength(), time + "\n", timeStyle);
            doc.insertString(doc.getLength(), message + "\n\n", bodyStyle);

            chatPane.setCaretPosition(doc.getLength());
        } catch (BadLocationException ex) {
            // Extremely unlikely for simple appends; ignore.
        }
    }
}
