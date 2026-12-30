package github.ebrauta.models;

public record ItemRecipe(String firstItemId, String secondItemId, Item resultItem) {
    public boolean matches(String idA, String idB){
        return (firstItemId.equalsIgnoreCase(idA) && secondItemId.equalsIgnoreCase(idB)) || (firstItemId.equalsIgnoreCase(idB) && secondItemId.equalsIgnoreCase(idA));
    }
}
