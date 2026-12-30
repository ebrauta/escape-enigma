package github.ebrauta;

import github.ebrauta.engine.GameEngine;
import github.ebrauta.engine.MenuOption;
import github.ebrauta.models.Inventory;
import github.ebrauta.models.Item;
import github.ebrauta.models.Room;
import github.ebrauta.models.objects.Door;
import github.ebrauta.models.objects.Drawer;
import github.ebrauta.models.objects.Terminal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    private GameEngine engine;
    private Inventory inventory;
    private Drawer drawer;
    private Terminal terminal;
    private Door exitDoor;

    @BeforeEach
    void setUp() {
        Item drawerKey = new Item("drawer-key", "Chave de Latão", "Abre a gaveta.");
        Item cipherNote = new Item("cipher-note", "Bilhete Cifrado", "KHOOR ZRUOG");
        Item exitKey = new Item("exit-key", "Chave Mestra", "Abre a porta principal.");

        drawer = new Drawer("drawer", "Gaveta da Mesa", "Gaveta antiga.", true, "drawer-key", cipherNote);
        terminal = new Terminal("terminal", "Terminal Verde", "Terminal antigo.", "HELLO WORLD", exitKey);
        exitDoor = new Door("exit-door", "Porta Principal", "Porta pesada.", "exit-key");

        Room room = new Room("Escritório Secreto", "Uma sala fria e escura.");
        room.addObject(drawer);
        room.addObject(terminal);
        room.addObject(exitDoor);

        inventory = new Inventory();
        inventory.addItem(drawerKey);

        engine = new GameEngine(room, inventory);
    }

    @Test
    @DisplayName("Deve gerar as opções de menu dinâmicas na ordem esperada")
    void shouldGenerateAvailableOptions() {
        List<MenuOption> options = engine.getAvailableOptions(new Scanner(""));

        // 1: Examinar, 2: Mochila, 3: Gaveta, 4: Terminal, 5: Porta, 6: Sair
        assertEquals(6, options.size());
        assertEquals("Examinar a sala", options.get(0).label());
        assertEquals("Sair do jogo", options.get(5).label());
    }

    @Test
    @DisplayName("Deve abrir a gaveta usando o item 1 da mochila e depois coletar o bilhete")
    void shouldUnlockDrawerAndTakeNoteViaMenu() {
        // Simula o jogador digitando "1" para escolher a chave de latão
        Scanner scannerUnlock = new Scanner("1\n");
        List<MenuOption> options = engine.getAvailableOptions(scannerUnlock);
        engine.executeOption(3, options); // Opção 3 = Gaveta da Mesa

        assertFalse(drawer.isClosed());

        // Interage novamente com a gaveta já aberta para coletar o bilhete
        List<MenuOption> optionsAfterOpen = engine.getAvailableOptions(new Scanner(""));
        engine.executeOption(3, optionsAfterOpen);

        assertTrue(inventory.getItemById("cipher-note").isPresent());
    }

    @Test
    @DisplayName("Deve desbloquear o terminal e receber a chave mestra")
    void shouldUnlockTerminalViaMenu() {
        Scanner scannerPassword = new Scanner("HELLO WORLD\n");
        List<MenuOption> options = engine.getAvailableOptions(scannerPassword);
        engine.executeOption(4, options); // Opção 4 = Terminal Verde

        assertFalse(terminal.isClosed());
        assertTrue(inventory.getItemById("exit-key").isPresent());
    }

    @Test
    @DisplayName("Deve vencer e encerrar o jogo ao usar a chave mestra na porta")
    void shouldWinGameViaMenu() {
        inventory.addItem(new Item("exit-key", "Chave Mestra", "Abre a porta."));

        // Item 1 é drawer-key, Item 2 é exit-key
        Scanner scannerKey = new Scanner("2\n");
        List<MenuOption> options = engine.getAvailableOptions(scannerKey);
        engine.executeOption(5, options); // Opção 5 = Porta Principal

        assertTrue(exitDoor.isEscaped());
        assertFalse(engine.isRunning());
    }

    @Test
    @DisplayName("Deve encerrar a execução ao escolher a opção Sair")
    void shouldStopRunningWhenSelectingExit() {
        List<MenuOption> options = engine.getAvailableOptions(new Scanner(""));
        engine.executeOption(6, options); // Opção 6 = Sair do jogo

        assertFalse(engine.isRunning());
    }
}
