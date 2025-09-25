package org.phoenix.gatherer;

import static org.phoenix.gatherer.BenchmarkUtil.NamedSupplier;
import static org.phoenix.gatherer.BenchmarkUtil.compareMethods;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Gatherers;

public class GatherersScan {

  void main() {
    int listSize = 10_000_000;
    List<Integer> transactions = generateTransactionList(listSize);
    System.out.println("Transaction sayısı: " + listSize);

    compareMethods("map() + AtomicInteger vs Gatherers.scan() karşılaştırması", List.of(
        NamedSupplier.of("map() + AtomicInteger", () -> {
          AtomicInteger runningTotal = new AtomicInteger(0);
          return transactions.stream()
              .map(runningTotal::addAndGet)
              .toList();
        }),
        NamedSupplier.of("Gatherers.scan()", () ->
            transactions.stream()
                .gather(Gatherers.scan(() -> 0, Integer::sum))
                .toList()
        )
    ));

    // Doğruluk kontrolü için ilk 10 değeri göster
    AtomicInteger total = new AtomicInteger(0);
    List<Integer> mapResult = transactions.stream()
        .limit(10)
        .map(total::addAndGet)
        .toList();

    List<Integer> scanResult = transactions.stream()
        .limit(10)
        .gather(Gatherers.scan(() -> 0, Integer::sum))
        .toList();

    System.out.println("\nİlk 10 transaction: " + transactions.stream().limit(10).toList());
    System.out.println("İlk 10 bakiye (map): " + mapResult);
    System.out.println("İlk 10 bakiye (scan): " + scanResult);
  }

  private List<Integer> generateTransactionList(int size) {
    List<Integer> list = new ArrayList<>(size);
    Random random = new Random();
    for (int i = 0; i < size; i++) {
      list.add(random.nextInt(1001) - 500);
    }
    return list;
  }
}