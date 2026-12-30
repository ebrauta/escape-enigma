package github.ebrauta.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Inventory {
    private final List<Item> items = new ArrayList<>();

    public void addItem(Item item) {
        if (item != null) items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public boolean removeItemById(String id) {
        return items.removeIf(item -> item.id().equalsIgnoreCase(id));
    }

    public Optional<Item> getItemById(String id) {
        return items.stream()
                .filter(item -> item.id().equalsIgnoreCase(id))
                .findFirst();
    }

    public List<Item> getItems() {
        return items;
    }
}
