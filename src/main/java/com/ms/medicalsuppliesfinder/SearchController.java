package com.ms.medicalsuppliesfinder;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

@RestController
public class SearchController {

    @GetMapping("/search")
    public ArrayList<Item> search(
            @RequestParam String city,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "true") boolean inStockOnly
    ) {
        ArrayList<Store> stores = loadStores("data/stores.csv");
        ArrayList<Item> items = loadItems("data/items.csv", stores);

        return searchItems(items, city, keyword, inStockOnly);
    }

    private ArrayList<Item> searchItems(ArrayList<Item> items, String city, String keyword, boolean inStockOnly) {
        ArrayList<Item> results = new ArrayList<>();

        for (Item item : items) {
            boolean cityMatches = item.store.city.equalsIgnoreCase(city);
            boolean nameMatches = item.name.toLowerCase().contains(keyword.toLowerCase());
            boolean stockOk = !inStockOnly || item.quantity > 0;

            if (cityMatches && nameMatches && stockOk) {
                results.add(item);
            }
        }

        return results;
    }

    private ArrayList<Store> loadStores(String path) {
        ArrayList<Store> stores = new ArrayList<>();

        try (
                InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path)
        ) {
            if (inputStream == null) {
                throw new RuntimeException("Could not find file: " + path);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                String line = br.readLine(); // skip header

                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split(",");

                    Store s = new Store();
                    s.id = Integer.parseInt(parts[0].trim());
                    s.name = parts[1].trim();
                    s.city = parts[2].trim();

                    stores.add(s);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return stores;
    }

    private ArrayList<Item> loadItems(String path, ArrayList<Store> stores) {
        ArrayList<Item> items = new ArrayList<>();

        try (
                InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path)
        ) {
            if (inputStream == null) {
                throw new RuntimeException("Could not find file: " + path);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
                String line = br.readLine(); // skip header

                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    String[] parts = line.split(",");

                    int itemId = Integer.parseInt(parts[0].trim());
                    int storeId = Integer.parseInt(parts[1].trim());
                    String name = parts[2].trim();
                    int price = Integer.parseInt(parts[3].trim());
                    int quantity = Integer.parseInt(parts[4].trim());

                    Store store = findStoreById(stores, storeId);
                    if (store == null) continue;

                    Item it = new Item();
                    it.id = itemId;
                    it.name = name;
                    it.price = price;
                    it.quantity = quantity;
                    it.store = store;

                    items.add(it);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return items;
    }

    private Store findStoreById(ArrayList<Store> stores, int id) {
        for (Store s : stores) {
            if (s.id == id) return s;
        }
        return null;
    }
}