package task_2.src;

import java.util.*;

/**
 * src.NLPUtils
 * --------
 * Lightweight, dependency-free NLP toolkit used by the chatbot:
 *   - Tokenization & normalization (lowercasing, punctuation stripping)
 *   - Stopword removal
 *   - Simple suffix-based stemming (Porter-lite)
 *   - TF-IDF vectorization
 *   - Cosine similarity for semantic-ish matching
 *
 * These are classic Information Retrieval / NLP techniques used by real
 * FAQ and search systems to match a user's free-text query against a
 * knowledge base without needing exact string matches.
 */
public final class NLPUtils {

    private NLPUtils() {}

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "is", "am", "are", "was", "were", "be", "been", "being",
            "i", "you", "he", "she", "it", "we", "they", "me", "him", "her", "us", "them",
            "my", "your", "his", "its", "our", "their", "this", "that", "these", "those",
            "do", "does", "did", "doing", "will", "would", "shall", "should", "can", "could",
            "may", "might", "must", "to", "of", "in", "on", "at", "for", "with", "about",
            "as", "by", "from", "and", "or", "but", "if", "so", "than", "then", "there",
            "here", "not", "no", "yes", "please", "just", "up", "out", "down", "into",
            "over", "again", "further", "how", "what", "when", "where", "which", "who",
            "whom", "why"
    ));

    /** Lowercase, strip punctuation, and split into raw tokens. */
    public static List<String> tokenize(String text) {
        if (text == null) return new ArrayList<>();
        String cleaned = text.toLowerCase()
                .replaceAll("[^a-z0-9'\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(cleaned.split(" ")));
    }

    /** Remove common stop words that carry little meaning for matching. */
    public static List<String> removeStopWords(List<String> tokens) {
        List<String> result = new ArrayList<>();
        for (String t : tokens) {
            if (!STOP_WORDS.contains(t) && !t.isEmpty()) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Very small suffix-stripping stemmer (not full Porter, but captures
     * common English morphology so "running"/"runs"/"run" normalize closer
     * together).
     */
    public static String stem(String word) {
        if (word.length() <= 4) return word;
        String w = word;
        if (w.endsWith("ies") && w.length() > 5) {
            w = w.substring(0, w.length() - 3) + "y";
        } else if (w.endsWith("ing") && w.length() > 6) {
            w = w.substring(0, w.length() - 3);
        } else if (w.endsWith("edly") && w.length() > 7) {
            w = w.substring(0, w.length() - 4);
        } else if (w.endsWith("ed") && w.length() > 5) {
            w = w.substring(0, w.length() - 2);
        } else if (w.endsWith("es") && w.length() > 5) {
            w = w.substring(0, w.length() - 2);
        } else if (w.endsWith("s") && !w.endsWith("ss") && w.length() > 4) {
            w = w.substring(0, w.length() - 1);
        } else if (w.endsWith("ly") && w.length() > 5) {
            w = w.substring(0, w.length() - 2);
        }
        return w;
    }

    /** Full preprocessing pipeline: tokenize -> remove stopwords -> stem. */
    public static List<String> preprocess(String text) {
        List<String> tokens = removeStopWords(tokenize(text));
        List<String> stemmed = new ArrayList<>();
        for (String t : tokens) stemmed.add(stem(t));
        return stemmed;
    }

    /** Raw term frequency map for a list of tokens. */
    public static Map<String, Double> termFrequency(List<String> tokens) {
        Map<String, Double> tf = new HashMap<>();
        for (String t : tokens) {
            tf.merge(t, 1.0, Double::sum);
        }
        // normalize by document length
        int total = Math.max(tokens.size(), 1);
        for (String key : tf.keySet()) {
            tf.put(key, tf.get(key) / total);
        }
        return tf;
    }

    /** Build the vocabulary (unique terms) across a corpus of tokenized documents. */
    public static Set<String> buildVocabulary(List<List<String>> documents) {
        Set<String> vocab = new HashSet<>();
        for (List<String> doc : documents) vocab.addAll(doc);
        return vocab;
    }

    /** Compute Inverse Document Frequency for each term in the vocabulary. */
    public static Map<String, Double> computeIDF(List<List<String>> documents, Set<String> vocab) {
        Map<String, Double> idf = new HashMap<>();
        int n = Math.max(documents.size(), 1);
        for (String term : vocab) {
            int docCount = 0;
            for (List<String> doc : documents) {
                if (doc.contains(term)) docCount++;
            }
            // smoothed IDF to avoid divide-by-zero and dampen extremes
            double value = Math.log((double) (n + 1) / (docCount + 1)) + 1.0;
            idf.put(term, value);
        }
        return idf;
    }

    /** Build a TF-IDF vector for a document given the corpus IDF map. */
    public static Map<String, Double> tfidfVector(List<String> tokens, Map<String, Double> idf) {
        Map<String, Double> tf = termFrequency(tokens);
        Map<String, Double> vector = new HashMap<>();
        for (Map.Entry<String, Double> e : tf.entrySet()) {
            double idfValue = idf.getOrDefault(e.getKey(), 1.0);
            vector.put(e.getKey(), e.getValue() * idfValue);
        }
        return vector;
    }

    /** Cosine similarity between two sparse TF-IDF vectors (0.0 - 1.0). */
    public static double cosineSimilarity(Map<String, Double> v1, Map<String, Double> v2) {
        if (v1.isEmpty() || v2.isEmpty()) return 0.0;
        Set<String> keys = new HashSet<>(v1.keySet());
        keys.retainAll(v2.keySet());

        double dot = 0.0;
        for (String k : keys) dot += v1.get(k) * v2.get(k);

        double norm1 = 0.0;
        for (double val : v1.values()) norm1 += val * val;
        double norm2 = 0.0;
        for (double val : v2.values()) norm2 += val * val;

        if (norm1 == 0.0 || norm2 == 0.0) return 0.0;
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
