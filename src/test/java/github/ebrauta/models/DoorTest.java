package github.ebrauta.models;

import github.ebrauta.models.objects.Door;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoorTest {

    private Door exitDoor;
    private Item exitKey;
    private Item wrongKey;

    @BeforeEach
    void setUp() {
        exitDoor = new Door("exit-door", "Porta Principal", "Uma porta pesada de ferro.", "exit-key");
        exitKey = new Item("exit-key", "Chave Mestra", "Abre a porta principal.");
        wrongKey = new Item("drawer-key", "Chave de Latão", "Chave de gaveta.");
    }

    @Test
    @DisplayName("Não deve abrir a porta com a chave incorreta")
    void shouldNotOpenWithWrongKey() {
        String message = exitDoor.useItem(wrongKey);

        assertTrue(exitDoor.isClosed());
        assertFalse(exitDoor.isEscaped());
        assertTrue(message.contains("Isso não parece funcionar"));
    }

    @Test
    @DisplayName("Deve abrir a porta e sinalizar vitória com a chave correta")
    void shouldOpenAndEscapeWithCorrectKey() {
        String message = exitDoor.useItem(exitKey);

        assertFalse(exitDoor.isClosed());
        assertTrue(exitDoor.isEscaped());
        assertTrue(message.contains("VOCÊ ESCAPOU COM SUCESSO"));
    }
}
