package task_2.src;

import javax.swing.SwingUtilities;

/**
 * src.Main
 * ----
 * Entry point. Loads the FAQ knowledge base (creating a default training
 * file on first run), builds the TF-IDF model, and launches the Swing GUI.
 */
public class Main {
    public static void main(String[] args) {
        KnowledgeBase knowledgeBase = new KnowledgeBase("task_2/faqs.txt", "learned_faqs.txt");
        knowledgeBase.loadAll();

        ChatEngine chatEngine = new ChatEngine(knowledgeBase);

        SwingUtilities.invokeLater(() -> {
            ChatBotGUI gui = new ChatBotGUI(chatEngine);
            gui.setVisible(true);
        });
    }
}
