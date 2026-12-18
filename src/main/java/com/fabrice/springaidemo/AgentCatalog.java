package com.fabrice.springaidemo;

import java.util.List;

public record AgentCatalog(String name, String model, List<Item> skills, List<Item> tools, String memory) {
    public record Item(String name, String description) {}
}