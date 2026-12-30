package github.ebrauta.models.objects;

import github.ebrauta.models.InteractiveObject;
import github.ebrauta.models.Item;

import java.util.Optional;

public class Drawer extends InteractiveObject {
    private Item containedItem;

    public Drawer(String id, String name, String description, boolean closed, String neededItemId, Item containedItem) {
        super(id, name, description, closed,neededItemId);
        this.containedItem = containedItem;
    }

    @Override
    protected String uponUnlocking(Item usedItem) {
        return "Você usou o " + usedItem.name() + " e abriu a " + getName() + "! Nela está o " + containedItem.name() + ".";
    }

    public Optional<Item> takeItem() {
        if (isClosed() || containedItem == null){
            return Optional.empty();
        }
        Item item = this.containedItem;
        this.containedItem = null;
        setDescription(getName() + "(vazia)");
        return Optional.of(item);
    }

    public boolean hasItem(){
        return containedItem != null;
    }
}
