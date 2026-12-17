package com.example.linguaspace.words;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Reads the word packs once from the classpath and keeps them in memory.
 * No database, no external API - the whole feature costs nothing to host.
 */
@Service
public class WordPackService {

    static final String RESOURCE = "data/word-packs.json";

    private final Map<String, WordPack> packsById;

    @Autowired
    public WordPackService(ObjectMapper mapper) {
        this(mapper, RESOURCE);
    }

    WordPackService(ObjectMapper mapper, String resource) {
        this.packsById = load(mapper, resource);
    }

    private static Map<String, WordPack> load(ObjectMapper mapper, String resource) {
        ClassPathResource file = new ClassPathResource(resource);
        if (!file.exists()) {
            throw new IllegalStateException("Word pack file is missing: " + resource);
        }
        try (InputStream in = file.getInputStream()) {
            WordPack.Catalogue catalogue = mapper.readValue(in, WordPack.Catalogue.class);
            Map<String, WordPack> loaded = new LinkedHashMap<>();
            if (catalogue != null && catalogue.packs() != null) {
                for (WordPack pack : catalogue.packs()) {
                    loaded.put(pack.id(), pack);
                }
            }
            return Map.copyOf(loaded);
        } catch (Exception e) {
            throw new IllegalStateException("Could not read word pack file: " + resource, e);
        }
    }

    public List<WordPack.Summary> summaries() {
        return packsById.values().stream().map(WordPack.Summary::of).toList();
    }

    public Optional<WordPack> find(String id) {
        return Optional.ofNullable(packsById.get(id));
    }

    public int count() {
        return packsById.size();
    }
}
