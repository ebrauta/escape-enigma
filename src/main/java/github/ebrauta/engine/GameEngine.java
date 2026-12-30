package github.ebrauta.engine;

import github.ebrauta.models.*;
import github.ebrauta.models.objects.DarkCorner;
import github.ebrauta.models.objects.Door;
import github.ebrauta.models.objects.Drawer;
import github.ebrauta.models.objects.Terminal;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GameEngine {
    private final Room currentRoom;
    private final Inventory inventory;
    private boolean running = true;
    private final List<ItemRecipe> recipes = new ArrayList<>();

    public GameEngine(Room currentRoom, Inventory inventory) {
        this.currentRoom = currentRoom;
        this.inventory = inventory;
    }

    public void addRecipe(ItemRecipe recipe) {
        recipes.add(recipe);
    }

    public List<MenuOption> getAvailableOptions(Scanner scanner) {
        List<MenuOption> options = new ArrayList<>();
        options.add(new MenuOption("Examinar a sala", () -> {
            System.out.println(currentRoom.examine());
        }));
        options.add(new MenuOption("Abrir mochila (examinar itens)", this::showInventory));
        for (InteractiveObject obj : currentRoom.getAllObjects()) {
            options.add(new MenuOption("Interagir com: " + obj.getName(), () -> {
                interactWithObject(obj, scanner);
            }));
        }
        if (inventory.getItems().size() >= 2) {
            options.add(new MenuOption("Combinar dois itens da mochila", () -> combineItems(scanner)));
        }
        options.add(new MenuOption("Sair do jogo", () -> {
            System.out.println("Você desistiu do enigma.");
            this.running = false;
        }));
        return options;
    }

    private void combineItems(Scanner scanner) {
        List<Item> items = inventory.getItems();
        System.out.println("\nEscolha o item para combinar:");
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).name());
        }
        System.out.println("0. Cancelar");
        try {
            System.out.print("Item 1 > ");
            int first = Integer.parseInt(scanner.nextLine().trim());
            if (first == 0) return;
            System.out.print("Item 2 > ");
            int second = Integer.parseInt(scanner.nextLine().trim());
            if (second == 0) return;
            if (first == second || first < 1 || second < 1 || first > items.size() || second > items.size()) {
                System.out.println("Seleção inválida,");
                return;
            }
            Item itemA = items.get(first - 1);
            Item itemB = items.get(second - 1);
            recipes.stream()
                    .filter(r -> r.matches(itemA.id(), itemB.id()))
                    .findFirst()
                    .ifPresentOrElse(recipe -> {
                        inventory.removeItemById(itemA.id());
                        inventory.removeItemById(itemB.id());
                        inventory.addItem(recipe.resultItem());
                        System.out.println("\n[SUCESSO]: Você combinou " + itemA.name() + " + " + itemB.name() + " e obteve: " + recipe.resultItem().name() + "!");
                    }, () -> System.out.println("Esses dois itens não podem ser combinados."));
        } catch (NumberFormatException e) {
            System.out.println("Por favor, digite apenas o número do item.");
        }
    }

    public void executeOption(int choice, List<MenuOption> options) {
        int index = choice - 1;
        if (index >= 0 && index < options.size()) {
            options.get(index).action().run();
        } else {
            System.out.println("Opção inválida. Escolha um número entre 1 e " + options.size() + ".");
        }
    }

    private void interactWithObject(InteractiveObject obj, Scanner scanner) {
        System.out.println("\n[" + obj.getName() + "] " + obj.examine());
        if (obj instanceof Terminal terminal) {
            if (terminal.isClosed()) {
                System.out.println("Digite a senha do terminal: ");
                String pass = scanner.nextLine();
                System.out.println(terminal.tryPassword(pass, inventory));
            }
            return;
        }
        if (obj instanceof Drawer drawer && !drawer.isClosed()) {
            drawer.takeItem().ifPresentOrElse(
                    item -> {
                        inventory.addItem(item);
                        System.out.println("Você encontrou e guardou: " + item.name() + "!");
                    },
                    () -> System.out.println("A gaveta está vazia.")
            );
            return;
        }
        if (obj.isClosed()) {
            System.out.println("Qual item da mochila deseja usar em " + obj.getName() + "?");
            chooseItemAndUse(obj, scanner);
        }
    }

    private void chooseItemAndUse(InteractiveObject target, Scanner scanner) {
        List<Item> items = inventory.getItems();
        if (items.isEmpty()) {
            System.out.println("Sua mochila está vazia!");
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println(i + 1 + ". " + items.get(i).name());
        }
        System.out.println("0. Cancelar");
        System.out.println("Item > ");
        String input = scanner.nextLine();
        try {
            int choice = Integer.parseInt(input.trim());
            if (choice == 0) return;
            if (choice < 1 || choice > items.size()) {
                System.out.println("Seleção inválida.");
                return;
            }
            Item selectedItem = items.get(choice - 1);
            if (target instanceof DarkCorner corner) {
                System.out.println(corner.illuminate(selectedItem, inventory));
            } else {
                System.out.println(target.useItem(selectedItem));
                if (target instanceof Drawer drawer && !drawer.isClosed() && drawer.hasItem()) {
                    drawer.takeItem().ifPresent(item -> {
                        inventory.addItem(item);
                        System.out.println("[ITEM ENCONTRADO]: Você pegou e guardou: " + item.name() + "!");
                    });
                }
            }
            if (target instanceof Door door && door.isEscaped()) {
                this.running = false;
            }
        } catch (NumberFormatException e) {
            System.out.println("Por favors, digite apenas o número do item.");
        }
    }

    private void showInventory() {
        List<Item> items = inventory.getItems();
        if (items.isEmpty()) {
            System.out.println("\nSua mochila está vazia!");
            return;
        }
        System.out.println("\n--- ITENS NA MOCHILA ---\n");
        for (Item item : items) {
            System.out.println("- " + item.name() + ": " + item.description() + "\n");
        }
    }

    public boolean isRunning() {
        return running;
    }
}