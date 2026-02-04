package com.velocitymatch.service;

import com.lmax.disruptor.RingBuffer;
import com.velocitymatch.model.Order;
import com.velocitymatch.model.OrderSide;

import java.nio.ByteBuffer;

public class OrderProducer {

    // O RingBuffer é a nossa estrutura de dados circular de alta performance.
    private final RingBuffer<Order> ringBuffer;

    public OrderProducer(RingBuffer<Order> ringBuffer) {
        this.ringBuffer = ringBuffer;
    }

    // Este é o método que o "mundo externo" (API, Socket) vai chamar para criar uma ordem.
    public void onData(long id, long price, long quantity, OrderSide side) {

        // 1. Reivindicamos o próximo slot disponível na sequência do anel.
        // É como pegar uma senha na fila.
        long sequence = ringBuffer.next();

        try {
            // 2. Pegamos o objeto "Order" que já existe naquele slot.
            // Não criamos nada novo (new), apenas recuperamos o que a Factory criou lá no início.
            Order order = ringBuffer.get(sequence);

            // 3. Preenchemos o objeto com os dados novos (Mutabilidade).
            // O objeto antigo é sobrescrito com os dados da nova transação.
            order.set(id, price, quantity, side);

        } finally {
            // 4. Publicamos a sequência.
            // Isso avisa aos Consumidores (Matching Engine) que existe uma nova ordem pronta para ser processada.
            // É obrigatório estar no bloco "finally" para garantir que a sequência nunca fique presa.
            ringBuffer.publish(sequence);
        }
    }
}