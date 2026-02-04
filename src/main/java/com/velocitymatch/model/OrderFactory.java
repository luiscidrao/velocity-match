package com.velocitymatch.model;

import com.lmax.disruptor.EventFactory;

// A Fábrica de Eventos.
// Responsável por criar as instâncias vazias que vão povoar o RingBuffer (memória circular)
// antes mesmo do processamento começar.
public class OrderFactory implements EventFactory<Order> {

    //  chamado pelo Disruptor durante a inicialização.
    // Ele preenche cada "slot" do anel com um objeto Order vazio.
    @Override
    public Order newInstance() {
        // Retorna um objeto "virgem" que será reutilizado infinitamente.
        // Isso garante que não ficaremos alocando memória durante o trading (Zero GC).
        return new Order();
    }
}