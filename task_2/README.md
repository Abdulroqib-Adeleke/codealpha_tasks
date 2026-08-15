# CampusBot — Java NLP FAQ Chatbot

A desktop chatbot with a Swing GUI that answers frequently asked questions
using a mix of rule-based intents and lightweight NLP/IR techniques
(tokenization, stopword removal, stemming, TF-IDF, cosine similarity).
It can also **learn new answers on the fly** when it doesn't know something.

## Files

| File | Purpose |
|---|---|
| `task_2.src.NLPUtils.java` | Tokenizing, stopword removal, stemming, TF-IDF, cosine similarity |
| `task_2.src.FAQEntry.java` | One trained Q&A pair + its cached TF-IDF vector |
| `task_2.src.KnowledgeBase.java` | Loads/saves FAQ training data, builds the TF-IDF model, finds best match |
| `task_2.src.ChatEngine.java` | Rule-based intents (greetings/thanks/bye) + NLP matching + learning flow |
| `task_2.src.ChatBotGUI.java` | Swing chat window for real-time interaction |
| `task_2.src.Main.java` | Entry point |

## How to run

```bash
javac *.java
java src.Main
```

A GUI window titled "CampusBot" will open. On first run it auto-creates
`faqs.txt` with a starter set of trained questions (password reset,
office hours, enrollment, grades, library hours, etc.).

## How matching works

1. **Rule-based layer** — quick keyword/intent checks (with word-boundary
   matching) handle greetings, thanks, farewells, and "what's your name".
2. **NLP layer** — for everything else, your message is preprocessed
   (lowercased, punctuation stripped, stopwords removed, lightly stemmed),
   turned into a TF-IDF vector, and compared via cosine similarity against
   every trained FAQ question. The closest match above a confidence
   threshold (0.18) is returned.
3. **Learning fallback** — if nothing matches well, the bot asks you to
   teach it the answer. Type the answer (or "skip") and it's saved to
   `learned_faqs.txt`, so it remembers it in future sessions too.

## Extending the training data

Add more lines to `faqs.txt` in the format:

```
Question text | Answer text
```

Or just teach the bot live through the chat window — it appends new
pairs to `learned_faqs.txt` automatically and rebuilds its model.
