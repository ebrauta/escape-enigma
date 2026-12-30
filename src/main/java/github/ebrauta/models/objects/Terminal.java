package github.ebrauta.models.objects;

import github.ebrauta.models.InteractiveObject;
import github.ebrauta.models.Inventory;
import github.ebrauta.models.Item;

public class Terminal extends InteractiveObject {
    private final String expectedPassword;
    private Item rewardItem;

    public Terminal(String id, String name, String description, String expectedPassword, Item rewardItem) {
        super(id, name, description, true, null);
        this.expectedPassword = expectedPassword.toUpperCase();
        this.rewardItem = rewardItem;
    }

    public String tryPassword(String inputCode, Inventory inventory) {
        if (!isClosed()) {
            return "O terminal já está desbloqueado.";
        }
        if (inputCode != null && inputCode.trim().equalsIgnoreCase(expectedPassword)) {
            setClosed(false);
            String msg = uponUnlocking(null);
            if(rewardItem != null) {
                inventory.addItem(rewardItem);
                msg += "\n[ITEM RECEBIDO]: " + rewardItem.name() + " foi adicionado à sua mochila.";
                rewardItem = null;
            }
            return msg;
        }
        return "ACESSO NEGADO: Senha incorreta!";
    }
    @Override
    public String useItem(Item item) {
        return "O " + getName() + " não tem fechadura física. Ele possui um teclado alfanumérico.";
    }
    @Override
    protected String uponUnlocking(Item usedItem) {
        setDescription(getName() + "(SISTEMA DESBLOQUEADO)");
        return "ACESSO CONCEDIDO! O " + getName() + " emitiu um sinal sonoro e liberou o acesso.";
    }
}
