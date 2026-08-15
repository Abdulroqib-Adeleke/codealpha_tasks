package task_2.src;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * src.KnowledgeBase
 * -------------
 * Holds the set of trained FAQ entries and the TF-IDF model built from
 * them. Supports:
 *   - Loading base FAQ training data from a pipe-delimited text file
 *   - Loading/saving entries the bot has "learned" at runtime
 *   - Rebuilding the TF-IDF model whenever new entries are added
 *   - Finding the best-matching FAQ entry for a user's query
 */
public class KnowledgeBase {

    public static final double MATCH_THRESHOLD = 0.18;

    private final List<FAQEntry> entries = new ArrayList<>();
    private Map<String, Double> idf = new HashMap<>();

    private final String baseFilePath;
    private final String learnedFilePath;

    public KnowledgeBase(String baseFilePath, String learnedFilePath) {
        this.baseFilePath = baseFilePath;
        this.learnedFilePath = learnedFilePath;
    }

    /** Load base + learned FAQ data from disk, creating defaults if missing. */
    public void loadAll() {
        ensureBaseFileExists();
        loadFromFile(baseFilePath);
        if (Files.exists(Paths.get(learnedFilePath))) {
            loadFromFile(learnedFilePath);
        }
        buildModel();
    }

    private void loadFromFile(String path) {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    entries.add(new FAQEntry(parts[0].trim(), parts[1].trim()));
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: could not read " + path + " (" + e.getMessage() + ")");
        }
    }

    /** Rebuild TF-IDF vocabulary/IDF/vectors after entries change. */
    public void buildModel() {
        List<List<String>> allTokens = new ArrayList<>();
        for (FAQEntry entry : entries) {
            List<String> tokens = NLPUtils.preprocess(entry.getQuestion());
            entry.setTokens(tokens);
            allTokens.add(tokens);
        }
        Set<String> vocab = NLPUtils.buildVocabulary(allTokens);
        idf = NLPUtils.computeIDF(allTokens, vocab);
        for (FAQEntry entry : entries) {
            entry.setTfidfVector(NLPUtils.tfidfVector(entry.getTokens(), idf));
        }
    }

    /** Result of a knowledge-base lookup: the matched entry and confidence score. */
    public static class MatchResult {
        public final FAQEntry entry;
        public final double score;

        MatchResult(FAQEntry entry, double score) {
            this.entry = entry;
            this.score = score;
        }
    }

    /** Find the FAQ entry whose question is most similar to the user's input. */
    public MatchResult findBestMatch(String userInput) {
        List<String> queryTokens = NLPUtils.preprocess(userInput);
        Map<String, Double> queryVector = NLPUtils.tfidfVector(queryTokens, idf);

        FAQEntry best = null;
        double bestScore = -1.0;
        for (FAQEntry entry : entries) {
            double score = NLPUtils.cosineSimilarity(queryVector, entry.getTfidfVector());
            if (score > bestScore) {
                bestScore = score;
                best = entry;
            }
        }
        return new MatchResult(best, Math.max(bestScore, 0.0));
    }

    /** Train the bot on a brand-new Q&A pair and persist it for future sessions. */
    public void learn(String question, String answer) {
        entries.add(new FAQEntry(question, answer));
        buildModel();
        appendToLearnedFile(question, answer);
    }

    private void appendToLearnedFile(String question, String answer) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(learnedFilePath, true))) {
            writer.write(question.replace("|", " ") + " | " + answer.replace("|", " "));
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Warning: could not save learned entry (" + e.getMessage() + ")");
        }
    }

    public int size() {
        return entries.size();
    }

    /** Create a starter FAQ training file if one doesn't already exist. */
    private void ensureBaseFileExists() {
        File file = new File(baseFilePath);
        if (file.exists()) return;
        String defaults = String.join("\n",
                "# Format: Question | Answer",
                "What is your name? | I'm CampusBot, a Java-based FAQ chatbot.",
                "What can you do? | I can answer frequently asked questions and learn new ones you teach me.",
                "How do I reset my password? | Go to Settings > Account > Reset Password and follow the emailed link.",
                "What are your office hours? | Our support desk is open Monday to Friday, 9 AM to 5 PM.",
                "How do I contact support? | You can email support@example.com or call our helpline.",
                "Where is the campus located? | The main campus is located at 123 University Avenue.",
                "How do I enroll in a course? | Log into the student portal, go to Course Registration, and select your course.",
                "What is the tuition fee? | Tuition fees vary by program; check the Fees section of the portal for details.",
                "How can I check my grades? | Grades are posted on the student portal under the Grades tab.",
                "What is the library timing? | The library is open from 8 AM to 10 PM every day.",
                "How do I apply for a scholarship? | Visit the Financial Aid office page and submit the scholarship application form.",
                "Who created you? | I was built as a Java NLP chatbot project using rule-based and TF-IDF matching techniques."
        );
        try {
            Files.write(Paths.get(baseFilePath), defaults.getBytes());
        } catch (IOException e) {
            System.err.println("Warning: could not create default FAQ file (" + e.getMessage() + ")");
        }
    }
}
