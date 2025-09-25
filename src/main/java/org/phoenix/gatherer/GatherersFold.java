package org.phoenix.gatherer;

import static org.phoenix.gatherer.BenchmarkUtil.NamedSupplier;
import static org.phoenix.gatherer.BenchmarkUtil.compareMethods;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Gatherers;

public class GatherersFold {

  void main() {
    int listSize = 10_000_000;
    List<Integer> numbers = generateRandomList(listSize);
    System.out.println("Liste boyutu: " + listSize + " element");

    compareMethods("reduce() vs Gatherers.fold() karşılaştırması", List.of(
        NamedSupplier.of("reduce()", () -> 
            numbers.stream()
                .reduce(0, Integer::sum)
        ),
        NamedSupplier.of("Gatherers.fold()", () -> 
            numbers.stream()
                .gather(Gatherers.fold(() -> 0, Integer::sum))
                .findFirst()
                .orElse(0)
        )
    ));
  }

  private List<Integer> generateRandomList(int size) {
    List<Integer> list = new ArrayList<>(size);
    Random random = new Random();
    for (int i = 0; i < size; i++) {
      list.add(random.nextInt(100));
    }
    return list;
  }
}