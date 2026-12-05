package io.github.arvide.searchengine.service.dto;

import java.util.List;

public record Page(String title, String category, List<Integer> wordIds) {

}
