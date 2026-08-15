package task_2.src;

import java.util.*;

/**
 * src.ChatEngine
 * ----------
 * The chatbot's "brain". Combines two response strategies:
 *
 *  1. RULE-BASED: fast keyword/intent matching for small-talk
 *     (greetings, thanks, farewells, identity questions).
 *
 *  2. NLP / ML-STYLE MATCHING: for anything else, the user's message is
 *     preprocessed and compared against every trained FAQ question using
 *     TF-IDF + cosine similarity (a standard IR/NLP technique). The
 *     closest match above a confidence threshold is returned.
 *
 * If neither strategy is confident, the bot enters a lightweight
 * "learning" mode: it asks the user to teach it the answer, and stores
 * the new Q&A pair in the knowledge base for future conversations.
 */
public class ChatEngine {

    private final KnowledgeBase knowledgeBase;
    private String pendingLearnQuestion = null; // question awaiting a taught answer
    private final Random random = new Random();

    private static final List<String> GREETINGS = Arrays.asList(
            "hi", "hello", "hey", "greetings", "good morning", "good afternoon", "good evening", "yo");
    private static final List<String> FAREWELLS = Arrays.asList(
            "bye", "goodbye", "see you", "farewell", "exit", "quit", "later");
    private static final List<String> THANKS = Arrays.asList(
            "thanks", "thank you", "appreciate it", "thx", "much appreciated");

    public ChatEngine(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    public String respond(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return "Could you say that again? I didn't catch anything.";
        }
        String input = rawInput.trim();
        String lower = input.toLowerCase();

        // --- Handle an in-progress "teach me" flow first ---
        if (pendingLearnQuestion != null) {
            if (lower.equals("skip") || lower.equals("no") || lower.equals("never mind")) {
                pendingLearnQuestion = null;
                return "No problem, I'll leave that one for now. Ask me something else!";
            }
            String question = pendingLearnQuestion;
            pendingLearnQuestion = null;
            knowledgeBase.learn(question, input);
            return "Got it! I've learned how to answer: \"" + question + "\". Try asking me again!";
        }

        // --- Rule-based intents ---
        if (containsAny(lower, FAREWELLS)) {
            return pickRandom(
                    "Goodbye! Have a great day.",
                    "See you next time!",
                    "Bye! Feel free to come back with more questions.");
        }
        if (containsAny(lower, GREETINGS)) {
            return pickRandom(
                    "Hello! How can I help you today?",
                    "Hi there! Ask me a question and I'll do my best to answer.",
                    "Hey! What would you like to know?");
        }
        if (containsAny(lower, THANKS)) {
            return pickRandom("You're welcome!", "Happy to help!", "Anytime!");
        }
        if (lower.contains("your name")) {
            return "I'm CampusBot, your Java-based FAQ assistant.";
        }
        if (lower.equals("help") || lower.contains("what can you do")) {
            return "I can answer frequently asked questions. If I don't know something, "
                    + "I'll ask you to teach me the answer so I can learn it for next time!";
        }

        // --- NLP-based FAQ matching ---
        KnowledgeBase.MatchResult match = knowledgeBase.findBestMatch(input);
        if (match.entry != null && match.score >= KnowledgeBase.MATCH_THRESHOLD) {
            return match.entry.getAnswer();
        }

        // --- Fallback: offer to learn ---
        pendingLearnQuestion = input;
        return "I'm not sure how to answer that yet. Could you teach me the answer? "
                + "(type it below, or say \"skip\" to move on)";
    }

    private boolean containsAny(String text, List<String> keywords) {
        for (String k : keywords) {
            // Word-boundary match so short keywords like "hi" or "yo" don't
            // false-positive inside unrelated words like "your" or "this".
            String pattern = "\\b" + java.util.regex.Pattern.quote(k) + "\\b";
            if (java.util.regex.Pattern.compile(pattern).matcher(text).find()) {
                return true;
            }
        }
        return false;
    }

    private String pickRandom(String... options) {
        return options[random.nextInt(options.length)];
    }
}
