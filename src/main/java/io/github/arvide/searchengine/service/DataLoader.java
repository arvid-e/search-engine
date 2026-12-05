
package io.github.arvide.searchengine.service;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import io.github.arvide.searchengine.service.dto.Page;

@Service
public class DataLoader {
    private Map<String, Integer> wordIds = new HashMap<>();
    private List<Page> pages = new ArrayList<>();

    public DataLoader() throws IOException {
        pages.addAll(loadWords("games"));
        pages.addAll(loadWords("programming"));
    }

    /**
     * Get the equivalent ID for a word.
     * 
     * @return the word's ID.
     */
    private int getWordId(String word) {
        Integer id = wordIds.get(word);
        if (id != null) {
            return id;
        }

        id = wordIds.size();
        wordIds.put(word, id);
        return id;
    }

    /**
     * Extracts all words from a file and return a Page object with a list of the
     * words.
     */
    private Page extractWords(Path file, String category) throws IOException {
        String content = Files.readString(file);
        String[] words = content.trim().split("\\s+");
        List<Integer> extractedWordIds = new ArrayList<>();

        for (int i = 0; i < words.length; i++) {
            extractedWordIds.add(getWordId(words[i]));
        }

        return new Page(file.getFileName().toString(), category, extractedWordIds);
    }

    /**
     * Load all words from all the files in the directory.
     */
    private List<Page> loadWords(String category) throws IOException {
        String path = "data/words/" + category;
        Path dir = Path.of(path);
        List<Page> categoryPages = new ArrayList<>();

        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir)) {
            for (Path file : files) {
                categoryPages.add(extractWords(file, category));
            }
        }

        return categoryPages;
    }

    public List<Page> getPages() {
        return pages;
    }

    public Integer findWordId(String word) {
        return wordIds.get(word);
    }
}
