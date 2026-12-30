package github.ebrauta.models;

public abstract class InteractiveObject {
    private final String id;
    private final String name;
    private String description;
    private boolean closed;
    private final String neededItemId;

    protected InteractiveObject(String id, String name, String description, boolean closed, String neededItemId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.closed = closed;
        this.neededItemId = neededItemId != null ? neededItemId.toLowerCase() : null;
    }

    public String examine() {
        return description + (closed ? " está trancado." : "está aberto.");
    }

    public String useItem(Item item) {
        if (!closed) {
            return "Nada acontece. " + name + " já está destrancado.";
        }
        if (item == null || neededItemId == null || !neededItemId.equalsIgnoreCase(item.id())) {
            return "Isso não parece funcionar em " + name + ".";
        }
        this.closed = false;
        return uponUnlocking(item);
    }

    protected abstract String uponUnlocking(Item usedItem);

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isClosed() {
        return closed;
    }

    protected void setClosed(boolean closed) {
        this.closed = closed;
    }

    public String getNeededItemId() {
        return neededItemId;
    }
}
