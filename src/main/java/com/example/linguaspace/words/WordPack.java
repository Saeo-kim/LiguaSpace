package com.example.linguaspace.words;

import java.util.List;

/**
 * A pack of confusing words, stored as a server resource (data/word-packs.json)
 * instead of a database table, so deploying the feature needs no schema work.
 */
public record WordPack(String id,
                       String title,
                       String name,
                       String level,
                       String description,
                       List<WordCard> cards,
                       List<QuizItem> quiz) {

    /** One card: two (or more) readings of the same or a similar-looking word. */
    public record WordCard(String id, String label, String hint, List<WordVariant> variants) {
    }

    public record WordVariant(String spelling,
                              String ipa,
                              String pos,
                              String meaning,
                              String example,
                              String exampleKo,
                              String speak) {
    }

    public record QuizItem(String id, String sentence, List<String> options, int answer, String explanation) {
    }

    /** What the pack list shows before a pack is opened. */
    public record Summary(String id, String title, String name, String level, String description,
                          int cardCount, int quizCount) {
        public static Summary of(WordPack pack) {
            return new Summary(pack.id(), pack.title(), pack.name(), pack.level(), pack.description(),
                    pack.cards() == null ? 0 : pack.cards().size(),
                    pack.quiz() == null ? 0 : pack.quiz().size());
        }
    }

    /** File shape of data/word-packs.json. */
    public record Catalogue(List<WordPack> packs) {
    }
}
