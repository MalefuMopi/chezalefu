package com.example.chezmopi.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MODEL — The current order in progress.
 * Tracks quantities and computes totals.
 */
public class Order {

    private static final double TAX_RATE = 0.10;
    private final Map<String, Integer> quantities = new LinkedHashMap<>();

    public Order() {
        MenuData.allItems().forEach(m -> quantities.put(m.getName(), 0));
    }

    public void increment(String name) { quantities.merge(name, 1, Integer::sum); }
    public void decrement(String name) { quantities.merge(name, -1, (a, b) -> Math.max(0, a + b)); }

    public int getQuantity(String name)          { return quantities.getOrDefault(name, 0); }
    public Map<String, Integer> getQuantities()  { return quantities; }

    public double getSubtotal() {
        return MenuData.allItems().stream()
               .mapToDouble(m -> m.getPrice() * getQuantity(m.getName()))
               .sum();
    }

    public double getTax()   { return getSubtotal() * TAX_RATE; }
    public double getTotal() { return getSubtotal() + getTax(); }
    public boolean isEmpty() { return quantities.values().stream().allMatch(q -> q == 0); }

    public void reset() { quantities.replaceAll((k, v) -> 0); }
}
