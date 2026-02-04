package com.velocitymatch;

import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;
import com.velocitymatch.model.Order;
import com.velocitymatch.model.OrderFactory;
import com.velocitymatch.model.OrderSide;
import com.velocitymatch.service.MatchingEngine;
import com.velocitymatch.service.OrderProducer;

import java.nio.ByteBuffer;
import java.util.concurrent.Executors;

public class VelocityMatchApplication {

    public static void main(String[] args) throws InterruptedException {
        System.out.println(">>> INICIANDO VELOCITY MATCH ENGINE (JAVA 25) <<<");

        // 1. Configuração do "Ring Buffer"
        // Deve ser potência de 2. Define quantas ordens cabem na memória antes de processar.
        int bufferSize = 1024;

        // 2. Criação da Fábrica
        OrderFactory factory = new OrderFactory();

        // 3. Instanciação do Disruptor (O Motor)
        // - factory: Quem cria os objetos vazios.
        // - bufferSize: Tamanho da esteira.
        // - DaemonThreadFactory: Cria threads que rodam em background e morrem quando o main acaba.
        Disruptor<Order> disruptor = new Disruptor<>(
                factory,
                bufferSize,
                DaemonThreadFactory.INSTANCE
        );

        // 4. Conectando os Cabos
        // Dizemos ao Disruptor: "Quando chegar um evento, passe para o MatchingEngine resolver".
        disruptor.handleEventsWith(new MatchingEngine());

        // 5. Ligar o motor
        disruptor.start();

        // 6. Preparar o Produtor (Nossa interface de entrada de dados)
        OrderProducer producer = new OrderProducer(disruptor.getRingBuffer());

        // --- SIMULAÇÃO DE MERCADO ---
        System.out.println("--- Cenário 1: Vendedor coloca oferta no livro ---");
        // Vendedor quer vender 100 ações da Apple a R$ 50,00
        producer.onData(1, 5000, 100, OrderSide.SELL);
        Thread.sleep(100); // Pausa dramática para vermos o log

        System.out.println("\n--- Cenário 2: Comprador faz oferta baixa (Sem Match) ---");
        // Comprador quer pagar só R$ 49,00. Não vai dar negócio.
        producer.onData(2, 4900, 50, OrderSide.BUY);
        Thread.sleep(100);

        System.out.println("\n--- Cenário 3: Comprador aceita pagar o preço (MATCH!) ---");
        // Comprador quer 60 ações a R$ 50,00.
        // Deve consumir 60 das 100 do Vendedor ID 1.
        producer.onData(3, 5000, 60, OrderSide.BUY);
        Thread.sleep(100);

        System.out.println("\n--- Cenário 4: Outro comprador leva o resto ---");
        // Comprador quer 50 ações, mas só sobraram 40 do Vendedor ID 1.
        // Deve levar as 40 e ficar pendente esperando mais 10.
        producer.onData(4, 5000, 50, OrderSide.BUY);
        Thread.sleep(1000);

        System.out.println("\n>>> FIM DA SIMULAÇÃO <<<");
        // Encerra o motor (Importante para liberar recursos)
        disruptor.shutdown();
    }
}