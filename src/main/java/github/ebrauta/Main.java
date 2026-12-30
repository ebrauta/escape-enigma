package github.ebrauta;

import github.ebrauta.engine.GameEngine;
import github.ebrauta.engine.MenuOption;
import github.ebrauta.models.Inventory;
import github.ebrauta.models.Item;
import github.ebrauta.models.ItemRecipe;
import github.ebrauta.models.Room;
import github.ebrauta.models.objects.DarkCorner;
import github.ebrauta.models.objects.Door;
import github.ebrauta.models.objects.Drawer;
import github.ebrauta.models.objects.Terminal;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Item drawerKey = new Item("drawer-key", "Chave de Latão", "Uma chave pequena e gasta.");
        Item flashlight = new Item("uv-flashlight", "Lanterna UV", "Parece funcionar, mas está sem pilha.");
        Item battery = new Item("battery-9v", "Pilha 9V", "Uma pilha nova.");
        Item workingFlashlight = new Item("working-flashlight", "Lanterna UV Funcional", "Emite uma luz roxa forte.");
        Item cipherNote = new Item("cipher-note", "Bilhete Cifrado", "O papel diz: 'KHOOR ZRUOG' (Shift: 3).");
        Item exitKey = new Item("exit-key", "Chave Mestra", "Uma chave pesada de ferro.");

        Drawer drawer = new Drawer("drawer", "Gaveta da Mesa", "Gaveta de madeira antiga.", true, "drawer-key", battery);
        DarkCorner darkCorner = new DarkCorner("dark-corner", "Canto Escuro", "Um canto da parede onde a luz não chega.", "working-flashlight", cipherNote);
        Terminal terminal = new Terminal("terminal", "Terminal Verde", "Um computador antigo emitindo luz verde.", "HELLO WORLD", exitKey);
        Door exitDoor = new Door("exit-door", "Porta Principal", "Uma porta pesada de ferro trancada.", "exit-key");

        Room room = new Room("Escritório Secreto", "Você está em uma sala fria com cheiro de mofo. Há uma mesa com uma gaveta, um terminal na parede e uma porta de ferro.");
        room.addObject(drawer);
        room.addObject(terminal);
        room.addObject(darkCorner);
        room.addObject(exitDoor);

        Inventory inventory = new Inventory();
        inventory.addItem(drawerKey);
        inventory.addItem(flashlight);

        GameEngine engine = new GameEngine(room, inventory);
        Scanner scanner = new Scanner(System.in);

        engine.addRecipe(new ItemRecipe("uv-flashlight", "battery-9v", workingFlashlight));

        System.out.println("==========================================");
        System.out.println("         BEM-VINDO AO ESCAPE-ENIGMA       ");
        System.out.println("==========================================");
        System.out.println(room.examine());

        // Loop principal do jogo
        while (engine.isRunning()) {
            System.out.print("\n--- O que deseja fazer? ---\n");
            List<MenuOption> options = engine.getAvailableOptions(scanner);
            for (int i = 0; i < options.size(); i++) {
                System.out.println((i + 1) + ". " + options.get(i).label());
            }
            System.out.println("\n> ");
            String input = scanner.nextLine();
            try {
                int choice = Integer.parseInt(input.trim());
                engine.executeOption(choice, options);
            } catch (NumberFormatException e) {
                System.out.println("Por favor, digite apenas o número da opção.");
            }
        }
        System.out.println("\nObrigado por jogar o Escape-Enigma!");
        scanner.close();
    }
}