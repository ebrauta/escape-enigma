package github.ebrauta.models.objects;

import github.ebrauta.models.InteractiveObject;
import github.ebrauta.models.Inventory;
import github.ebrauta.models.Item;

public class DarkCorner extends InteractiveObject {
    private Item hiddenItem;

    public DarkCorner(String id, String name, String description, String neededItemId, Item hiddenItem) {
        super(id, name, description, true, neededItemId);
        this.hiddenItem = hiddenItem;
    }
    public String illuminate(Item usedItem, Inventory inventory) {
        String baseMessage = useItem(usedItem);
        if(!isClosed() && hiddenItem != null){
            inventory.addItem(hiddenItem);
            String rewardMsg = "\n[ITEM ENCONTRADO]: Com a luz UV você enxerga e recolhe: " + hiddenItem.name() + "!";
            hiddenItem = null;
            return baseMessage + rewardMsg;
        }
        return baseMessage;
    }

    @Override
    protected String uponUnlocking(Item usedItem) {
        setDescription("Canto iluminado na parede. Nada mais escondido aqui.");
        return "Você apontou " + usedItem.name() + " para o canto escuro e uma escrita fluorescente surgiu na parede.";
    }
}
