package github.ebrauta.models;

import github.ebrauta.models.objects.Drawer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DrawerTest {

    private Drawer drawer;
    private Item key;
    private Item wrongKey;
    private Item cipherNote;

    @BeforeEach
    void setUp() {
        key = new Item("drawer-key", "Chave de Latão", "Uma chave pequena.");
        wrongKey = new Item("wrong-key", "Chave Errada", "Não serve aqui.");
        cipherNote = new Item("cipher-note", "Bilhete Cifrado", "KHOOR ZRUOG");
        drawer = new Drawer("drawer", "Gaveta da Mesa", "Gaveta de madeira antiga.", true, "drawer-key", cipherNote);
    }

    @Test
    @DisplayName("Não deve destrancar a gaveta com a chave incorreta")
    void shouldNotUnlockWithWrongKey() {
        String message = drawer.useItem(wrongKey);

        assertTrue(drawer.isClosed());
        assertTrue(message.contains("Isso não parece funcionar"));
    }

    @Test
    @DisplayName("Deve destrancar a gaveta com a chave correta")
    void shouldUnlockWithCorrectKey() {
        String message = drawer.useItem(key);

        assertFalse(drawer.isClosed());
        assertTrue(message.contains("destrancou"));
    }

    @Test
    @DisplayName("Não deve permitir pegar o item enquanto a gaveta estiver trancada")
    void shouldNotTakeItemWhileClosed() {
        Optional<Item> result = drawer.takeItem();

        assertTrue(result.isEmpty());
        assertTrue(drawer.hasItem());
    }

    @Test
    @DisplayName("Deve entregar o item apenas uma vez após destrancar")
    void shouldTakeItemOnceWhenOpen() {
        drawer.useItem(key);

        Optional<Item> firstTake = drawer.takeItem();
        Optional<Item> secondTake = drawer.takeItem();

        assertTrue(firstTake.isPresent());
        assertEquals("cipher-note", firstTake.get().id());
        assertTrue(secondTake.isEmpty());
        assertFalse(drawer.hasItem());
    }
}
