package com.example.linguaspace.words;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * "헷갈리는 단어 팩" (confusing words pack).
 * The page renders from JSON fetched from /api/word-packs, so the same data
 * can later feed a mobile view or an ad capture without touching the server.
 */
@Controller
public class WordPackController {

    private final WordPackService packs;

    public WordPackController(WordPackService packs) {
        this.packs = packs;
    }

    @GetMapping("/word-packs")
    public String page(Model model) {
        model.addAttribute("packCount", packs.count());
        return "word-packs";
    }

    @GetMapping("/api/word-packs")
    @ResponseBody
    public List<WordPack.Summary> list() {
        return packs.summaries();
    }

    @GetMapping("/api/word-packs/{id}")
    @ResponseBody
    public WordPack one(@PathVariable String id) {
        return packs.find(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "단어 팩을 찾을 수 없습니다."));
    }
}
