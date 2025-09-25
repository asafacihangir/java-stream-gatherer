package org.phoenix.gatherer;

import static org.phoenix.gatherer.BenchmarkUtil.NamedSupplier;
import static org.phoenix.gatherer.BenchmarkUtil.compareMethods;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;

public class GatherersWindowSliding {

  void main() {
    int listSize = 10_000_000;
    List<Integer> data = IntStream.range(0, listSize)
        .boxed()
        .toList();
    int windowSize = 50;
    
    System.out.println("Liste boyutu: " + listSize + " element");
    System.out.println("Window boyutu: " + windowSize);

    compareMethods("Manual sliding window vs Gatherers.windowSliding() karşılaştırması", List.of(
        NamedSupplier.of("Manual subList", () -> {
          List<List<Integer>> windows = new ArrayList<>();
          for (int i = 0; i <= data.size() - windowSize; i++) {
            windows.add(data.subList(i, i + windowSize));
          }
          return windows;
        }),
        NamedSupplier.of("IntStream + subList", () -> 
            IntStream.rangeClosed(0, data.size() - windowSize)
                .mapToObj(i -> data.subList(i, i + windowSize))
                .toList()
        ),
        NamedSupplier.of("Gatherers.windowSliding()", () -> 
            data.stream()
                .gather(Gatherers.windowSliding(windowSize))
                .toList()
        )
    ));

    // Küçük örnek ile doğrulama
    List<Integer> smallData = List.of(1, 2, 3, 4, 5, 6, 7);
    List<List<Integer>> slidingWindows = smallData.stream()
        .gather(Gatherers.windowSliding(3))
        .toList();
    
    System.out.println("\n=== Doğrulama ===");
    System.out.println("Örnek liste: " + smallData);
    System.out.println("Window size: 3");
    System.out.println("Sliding windows: " + slidingWindows);
    System.out.println("Toplam window sayısı: " + slidingWindows.size());
  }
}