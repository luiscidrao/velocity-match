package com.velocitymatch.service;

import com.lmax.disruptor.EventHandler;
import com.velocitymatch.model.Order;
import com.velocitymatch.model.OrderSide;

import java.util.Comparator;
import java.util.PriorityQueue;

public class MatchingEngine implements EventHandler<Order> {

    // LIVROS DE OFERTAS (Order Books)

    // Compradores: Ordenados por PREÇO DESCENDENTE (Quem paga mais fica no topo).
    private final PriorityQueue<Order> buyBook = new PriorityQueue<>(
            Comparator.comparingLong(Order::getPrice).reversed()
    );

    // Vendedores: Ordenados por PREÇO ASCENDENTE (Quem vende barato fica no topo).
    private final PriorityQueue<Order> sellBook = new PriorityQueue<>(
            Comparator.comparingLong(Order::getPrice)
    );

    // Este método é chamado automaticamente pelo Disruptor para cada evento que passa na esteira.
    // Ocorre em uma Thread separada e super rápida.
    @Override
    public void onEvent(Order event, long sequence, boolean endOfBatch) {

        // Regra de Negócio: Tentar casar a ordem imediatamente (Aggressive Matching)
        if (event.getSide() == OrderSide.BUY) {
            processBuyOrder(event);
        } else {
            processSellOrder(event);
        }
    }

    private void processBuyOrder(Order buyOrder) {
        // Enquanto houver vendedores e o preço do vendedor for aceitável (menor ou igual ao que eu pago)
        while (!sellBook.isEmpty() && sellBook.peek().getPrice() <= buyOrder.getPrice()) {

            Order bestSell = sellBook.peek();

            // Lógica de Match (Execução)
            long matchedQuantity = Math.min(buyOrder.getQuantity(), bestSell.getQuantity());

            // Aqui simularíamos o registro do trade (log, banco de dados, callback)
            System.out.println("MATCH EXECUTADO: Compra ID " + buyOrder.getId() +
                    " vs Venda ID " + bestSell.getId() +
                    " | Qtd: " + matchedQuantity +
                    " | Preço Executado: " + bestSell.getPrice());

            // Atualiza as quantidades restantes
            buyOrder.setQuantity(buyOrder.getQuantity() - matchedQuantity);
            bestSell.setQuantity(bestSell.getQuantity() - matchedQuantity);

            // Se o vendedor vendeu tudo, removemos ele do livro
            if (bestSell.getQuantity() == 0) {
                sellBook.poll();
            }

            // Se o comprador comprou tudo o que queria, paramos de procurar
            if (buyOrder.getQuantity() == 0) {
                return; // Ordem totalmente preenchida
            }
        }

             if (buyOrder.getQuantity() > 0) {
            addOrderToBook(buyOrder, buyBook);
        }
    }

    private void processSellOrder(Order sellOrder) {
        // Procura compradores pagando MUITO (Preço >= Meu Preço)
        while (!buyBook.isEmpty() && buyBook.peek().getPrice() >= sellOrder.getPrice()) {

            Order bestBuy = buyBook.peek();
            long matchedQuantity = Math.min(sellOrder.getQuantity(), bestBuy.getQuantity());

            System.out.println("MATCH EXECUTADO: Venda ID " + sellOrder.getId() +
                    " vs Compra ID " + bestBuy.getId() +
                    " | Qtd: " + matchedQuantity +
                    " | Preço Executado: " + bestBuy.getPrice()); // Executa no preço de quem estava na fila (Maker)

            sellOrder.setQuantity(sellOrder.getQuantity() - matchedQuantity);
            bestBuy.setQuantity(bestBuy.getQuantity() - matchedQuantity);

            if (bestBuy.getQuantity() == 0) {
                buyBook.poll();
            }

            if (sellOrder.getQuantity() == 0) {
                return;
            }
        }

        if (sellOrder.getQuantity() > 0) {
            addOrderToBook(sellOrder, sellBook);
        }
    }

    // Simula a persistência no livro de ofertas
    private void addOrderToBook(Order order, PriorityQueue<Order> book) {

        Order bookEntry = new Order();
        bookEntry.set(order.getId(), order.getPrice(), order.getQuantity(), order.getSide());
        book.add(bookEntry);

        System.out.println("ORDEM PENDENTE: Adicionada ao livro " + order.getSide() + " ID: " + order.getId());
    }
    // Métodos auxiliares para Testes (Getter do estado interno)
    public int getBuyBookSize() {
        return buyBook.size();
    }

    public int getSellBookSize() {
        return sellBook.size();
    }
}
