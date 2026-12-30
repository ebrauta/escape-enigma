package github.ebrauta.models;

import github.ebrauta.models.objects.Terminal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalTest {

    private Terminal terminal;
    private Inventory inventory;
    private Item exitKey;

    @BeforeEach
    void setUp() {
        exitKey = new Item("exit-key", "Chave Mestra", "Abre a porta principal.");
        terminal = new Terminal("terminal", "Terminal Verde", "Computador antigo.", "HELLO WORLD", exitKey);
        inventory = new Inventory();
    }

    @Test
    @DisplayName("Deve negar acesso com senha incorreta")
    void shouldDenyAccessWithWrongPassword() {
        String message = terminal.tryPassword("SENHA ERRADA", inventory);

        assertTrue(terminal.isClosed());
        assertTrue(inventory.getItemById("exit-key").isEmpty());
        assertTrue(message.contains("ACESSO NEGADO"));
    }

    @Test
    @DisplayName("Deve desbloquear e adicionar a chave na mochila com senha correta (case-insensitive)")
    void shouldUnlockAndAddRewardToInventory() {
        String message = terminal.tryPassword("hello world", inventory);

        assertFalse(terminal.isClosed());
        assertTrue(inventory.getItemById("exit-key").isPresent());
        assertTrue(message.contains("ITEM RECEBIDO"));
    }

    @Test
    @DisplayName("Não deve entregar a recompensa duas vezes se o terminal já estiver aberto")
    void shouldNotDeliverRewardTwice() {
        terminal.tryPassword("HELLO WORLD", inventory);
        String secondAttempt = terminal.tryPassword("HELLO WORLD", inventory);

        assertEquals(1, inventory.getItems().size());
        assertTrue(secondAttempt.contains("já está desbloqueado"));
    }
}
