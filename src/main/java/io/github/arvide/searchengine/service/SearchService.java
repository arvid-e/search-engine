package io.github.arvide.searchengine.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import io.github.arvide.searchengine.dto.Link;
import io.github.arvide.searchengine.dto.PageMatchCount;
import io.github.arvide.searchengine.entity.Page;

@Service
public class SearchService {
    DataLoader dataLoader;

    public SearchService(DataLoader dataLoader) {
        this.dataLoader = dataLoader;
    }

    public List<Link> search(String query) {

        Integer wordId = dataLoader.findWordId(query);
        if (wordId == null) {
            return List.of();
        }

        List<Page> pages = this.dataLoader.getPages();

        return getLinksWithMostMatches(pages, wordId);
    }

    private List<PageMatchCount> getWordMatchesPerPage(List<Page> pages, int wordId) {
        List<PageMatchCount> pageMatches = new ArrayList<>();

        for (Page page : pages) {
            int count = 0;
            for (int id : page.wordIds()) {
                if (id == wordId) {
                    count++;
                }
            }
            pageMatches.add(new PageMatchCount(page.title(), count));
        }

        return pageMatches;

    }

    private List<Link> getLinksWithMostMatches(List<Page> pages, int wordId) {
        List<PageMatchCount> pageMatches = getWordMatchesPerPage(pages, wordId);

        pageMatches.sort(Comparator.comparingInt(PageMatchCount::count).reversed());

        List<Link> topMatches = new ArrayList<>();
        int maxScore = Math.max(pageMatches.get(0).count(), 1);
        for (int i = 0; i < Math.min(5, pageMatches.size()); i++) {
            PageMatchCount pageMatchCount = pageMatches.get(i);
            double normalizedScore = normalize(pageMatchCount.count(), maxScore);
            topMatches.add(new Link(pageMatchCount.title(), normalizedScore));
        }

        return topMatches;
    }

    private double normalize(int value, int max) {
        return (double) value / max;
    }

}
