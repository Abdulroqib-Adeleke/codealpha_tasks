package task_2.src;

import java.util.List;
import java.util.Map;

/**
 * src.FAQEntry
 * --------
 * Represents one trained Q&A pair in the chatbot's knowledge base,
 * along with its preprocessed tokens and TF-IDF vector (populated
 * when the model is (re)built by src.KnowledgeBase).
 */
public class FAQEntry {
    private final String question;
    private final String answer;
    private List<String> tokens;
    private Map<String, Double> tfidfVector;

    public FAQEntry(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    public List<String> getTokens() {
        return tokens;
    }

    public void setTokens(List<String> tokens) {
        this.tokens = tokens;
    }

    public Map<String, Double> getTfidfVector() {
        return tfidfVector;
    }

    public void setTfidfVector(Map<String, Double> tfidfVector) {
        this.tfidfVector = tfidfVector;
    }
}
