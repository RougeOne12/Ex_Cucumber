package org.example.model;

public class FoodProduct {
    private final Long id;
    private final String name;
    private final String type;
    private final boolean exotic;

    public FoodProduct(Long id, String name, String type, boolean exotic) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.exotic = exotic;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public boolean isExotic() { return exotic; }

    @Override
    public String toString() {
        return String.format("FoodProduct{id=%d, name='%s', type='%s', exotic=%s}",
                id, name, type, exotic);
    }
}