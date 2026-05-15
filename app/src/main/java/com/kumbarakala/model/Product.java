package com.kumbarakala.model;

import java.util.List;

public class Product {
    private final String id;
    private final String name;
    private final String imageUrl;
    private final String description;
    private final List<String> benefits;

    public Product(String id, String name, String imageUrl, String description, List<String> benefits) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.description = description;
        this.benefits = benefits;
    }

    public String getId()          { return id; }
    public String getName()        { return name; }
    public String getImageUrl()    { return imageUrl; }
    public String getDescription() { return description; }
    public List<String> getBenefits() { return benefits; }
}
