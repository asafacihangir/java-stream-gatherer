package org.phoenix.gatherer;

import static org.phoenix.gatherer.BenchmarkUtil.NamedSupplier;
import static org.phoenix.gatherer.BenchmarkUtil.compareMethods;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;

public class GatherersWindowFixed {

  void main() {
    int listSize = 10_0000_000;
    List<Integer> orders = IntStream.range(0, listSize)
        .boxed()
        .toList();
    int batchSize = 100;
    
    System.out.println("Liste boyutu: " + listSize + " element");
    System.out.println("Batch boyutu: " + batchSize);

    compareMethods("Manual batching vs Gatherers.windowFixed() karşılaştırması", List.of(
        NamedSupplier.of("Manual subList", () -> {
          List<List<Integer>> batches = new ArrayList<>();
          for (int i = 0; i < orders.size(); i += batchSize) {
            batches.add(orders.subList(i, Math.min(i + batchSize, orders.size())));
          }
          return batches;
        }),
        NamedSupplier.of("IntStream range + subList", () -> 
            IntStream.range(0, (orders.size() + batchSize - 1) / batchSize)
                .mapToObj(i -> orders.subList(i * batchSize, 
                    Math.min((i + 1) * batchSize, orders.size())))
                .toList()
        ),
        NamedSupplier.of("Gatherers.windowFixed()", () -> 
            orders.stream()
                .gather(Gatherers.windowFixed(batchSize))
                .toList()
        )
    ));

    // Küçük örnek ile doğrulama
    List<Integer> smallOrders = List.of(101, 102, 103, 104, 105, 106, 107);
    List<List<Integer>> batchedOrders = smallOrders.stream()
        .gather(Gatherers.windowFixed(3))
        .toList();
    
    System.out.println("\n=== Doğrulama ===");
    System.out.println("Örnek liste: " + smallOrders);
    System.out.println("Batch size: 3");
    System.out.println("Sonuç: " + batchedOrders);
  }
}