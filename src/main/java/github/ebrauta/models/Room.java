package github.ebrauta.models;

import java.util.*;

public class Room {
    private final String name;
    private final String description;
    private final Map<String, InteractiveObject> objects = new LinkedHashMap<>();

    public Room(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void addObject(InteractiveObject object) {
        if (object != null) {
            objects.put(object.getId().toLowerCase(), object);
        }
    }

    public Optional<InteractiveObject> getObject(String id) {
        return Optional.ofNullable(objects.get(id.toLowerCase()));
    }

    public Collection<InteractiveObject> getAllObjects() {
        return objects.values();
    }

    public String examine() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n[").append(name).append("]\n").append(description);
        if(!objects.isEmpty()) {
            sb.append("\nVocê observa: ").append(String.join(", ", objects.values().stream().map(InteractiveObject::getName).toList())).append(".\n");
        }
        return sb.toString();
    }

    public String getName() {
        return name;
    }
}
