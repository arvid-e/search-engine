package io.github.arvide.searchengine.entity;

import java.util.List;

public record Page(String title, String category, List<Integer> wordIds) {

}
