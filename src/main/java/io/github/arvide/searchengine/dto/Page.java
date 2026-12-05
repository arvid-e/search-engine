package io.github.arvide.searchengine.dto;

import java.util.List;

public record Page(String title, String category, List<Integer> wordIds) {

}
