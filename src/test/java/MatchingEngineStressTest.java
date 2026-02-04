import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;
import com.velocitymatch.model.Order;
import com.velocitymatch.model.OrderFactory;
import com.velocitymatch.model.OrderSide;
import com.velocitymatch.service.MatchingEngine;
import com.velocitymatch.service.OrderProducer;
import org.junit.jupiter.api.Test;

public class MatchingEngineStressTest {

    @Test
    void performanceTest() throws InterruptedException {
        // CONFIGURAÇÃO EXTREMA
        int bufferSize = 4096; // Buffer maior para aguentar pressão
        long iterations = 1_000_000; // 1 Milhão de ordens

        // Configuração do Disruptor
        OrderFactory factory = new OrderFactory();
        Disruptor<Order> disruptor = new Disruptor<>(factory, bufferSize, DaemonThreadFactory.INSTANCE);
        disruptor.handleEventsWith(new MatchingEngine());
        disruptor.start();

        OrderProducer producer = new OrderProducer(disruptor.getRingBuffer());

        System.out.println(">>> INICIANDO STRESS TEST: " + iterations + " ORDENS <<<");
        long startTime = System.currentTimeMillis();

        // O LOOP DA MORTE
        for (long i = 0; i < iterations; i++) {
            // Alterna entre compra e venda para forçar matches
            OrderSide side = (i % 2 == 0) ? OrderSide.BUY : OrderSide.SELL;
            long price = 100; // Preço fixo para gerar matches constantes

            producer.onData(i, price, 1, side);
        }

           Thread.sleep(2000);

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("--- RESULTADOS ---");
        System.out.println("Total Ordens: " + iterations);
        System.out.println("Tempo Total (ms): " + duration);
        // Note: O tempo inclui o Thread.sleep, então o processamento real é ainda mais rápido.
        System.out.println("Throughput Estimado: " + (iterations / (duration / 1000.0)) + " ops/seg");
    }
}