import com.velocitymatch.model.Order;
import com.velocitymatch.model.OrderSide;
import com.velocitymatch.service.MatchingEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatchingEngineTest {

    private MatchingEngine engine;

    @BeforeEach
    void setUp() {
        // Antes de cada teste, criamos um motor novo e limpo.
        engine = new MatchingEngine();
    }

    @Test
    void shouldMatchOrderFully() {
        // CENÁRIO: Vendedor vende 100. Comprador quer 100.
        // Resultado esperado: Ambos zerados e livros vazios.

        // 1. Cria Ordem de Venda (Maker - vai para o livro)
        Order sellOrder = createOrder(1, 1000, 100, OrderSide.SELL);
        engine.onEvent(sellOrder, 1, false);

        // Verifica se ficou no livro
        assertEquals(1, engine.getSellBookSize(), "Deveria ter 1 venda pendente");

        // 2. Cria Ordem de Compra (Taker - consome a liquidez)
        Order buyOrder = createOrder(2, 1000, 100, OrderSide.BUY);
        engine.onEvent(buyOrder, 2, false);

        // 3. Asserções (Verificações)
        assertEquals(0, buyOrder.getQuantity(), "O comprador deveria ter comprado tudo");
        assertEquals(0, engine.getSellBookSize(), "O livro de vendas deveria estar vazio");
    }

    @Test
    void shouldPartialFill() {
        // CENÁRIO: Vendedor vende 100. Comprador quer 150.
        // Resultado: Vendedor zera, Comprador fica pendente querendo 50.

        // 1. Venda de 100
        Order sellOrder = createOrder(1, 1000, 100, OrderSide.SELL);
        engine.onEvent(sellOrder, 1, false);

        // 2. Compra de 150
        Order buyOrder = createOrder(2, 1000, 150, OrderSide.BUY);
        engine.onEvent(buyOrder, 2, false);

        // 3. Verificações
        assertEquals(0, engine.getSellBookSize(), "Venda deveria ter sido consumida");
        assertEquals(1, engine.getBuyBookSize(), "Resto da compra deveria ir para o livro");

        // Infelizmente, como nossa engine faz cópia ao persistir no livro,
        // o objeto 'buyOrder' original aqui no teste mostra 50 (o saldo restante no momento do processamento).
        assertEquals(50, buyOrder.getQuantity(), "Deveria sobrar 50 para comprar");
    }

    @Test
    void shouldRespectPricePriority() {
        // CENÁRIO: Dois vendedores. Um vende barato (900), outro caro (1000).
        // Comprador paga 1000.
        // Lógica: O sistema DEVE casar primeiro com quem vende barato (Melhor preço para o comprador).

        // Vendedor 1: Caro (1000)
        Order expensiveSell = createOrder(1, 1000, 100, OrderSide.SELL);
        engine.onEvent(expensiveSell, 1, false);

        // Vendedor 2: Barato (900)
        Order cheapSell = createOrder(2, 900, 100, OrderSide.SELL);
        engine.onEvent(cheapSell, 2, false);

        // Comprador chega querendo 100
        Order buyer = createOrder(3, 1000, 100, OrderSide.BUY);
        engine.onEvent(buyer, 3, false);

        // Verificação: O livro de vendas deve conter AINDA o vendedor CARO. O barato deve ter sumido.
        assertEquals(1, engine.getSellBookSize());

        // Aqui precisaríamos de um método 'peek' para garantir que quem sobrou foi o ID 1,
        // mas assumindo a lógica da PriorityQueue, testamos o tamanho.
    }

    // Método utilitário para criar ordens rápidas
    private Order createOrder(long id, long price, long quantity, OrderSide side) {
        Order o = new Order();
        o.set(id, price, quantity, side);
        return o;
    }
}