package org.phoenix.gatherer;

import static org.phoenix.gatherer.BenchmarkUtil.NamedSupplier;
import static org.phoenix.gatherer.BenchmarkUtil.compareMethods;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;

public class GatherersMapConcurrent {

  void main() {
    int userCount = 10;
    List<Integer> userIds = IntStream.rangeClosed(1, userCount)
        .boxed()
        .toList();
    
    System.out.println("User sayısı: " + userCount);
    System.out.println("\nİlk çalıştırma örnekleri:");
    
    System.out.println("\nCompletableFuture kullanarak:");
    List<CompletableFuture<String>> futures = userIds.stream()
        .limit(3)
        .map(id -> CompletableFuture.supplyAsync(
            () -> fetchUserProfile(id, 100))
        )
        .toList();
    
    futures.stream()
        .map(CompletableFuture::join)
        .forEach(System.out::println);
    
    System.out.println("\nGatherers.mapConcurrent kullanarak:");
    userIds.stream()
        .limit(3)
        .gather(Gatherers.mapConcurrent(3, id -> fetchUserProfile(id, 100)))
        .forEach(System.out::println);
    
    compareMethods("\nCompletableFuture vs Gatherers.mapConcurrent karşılaştırması", List.of(
        NamedSupplier.of("CompletableFuture", () -> {
          List<CompletableFuture<String>> futureList = userIds.stream()
              .map(id -> CompletableFuture.supplyAsync(
                  () -> fetchUserProfile(id, 100))
              )
              .toList();
          
          return futureList.stream()
              .map(CompletableFuture::join)
              .toList();
        }),
        NamedSupplier.of("Gatherers.mapConcurrent(5)", () ->
            userIds.stream()
                .gather(Gatherers.mapConcurrent(5, id -> fetchUserProfile(id, 100)))
                .toList()
        ),
        NamedSupplier.of("Gatherers.mapConcurrent(10)", () ->
            userIds.stream()
                .gather(Gatherers.mapConcurrent(10, id -> fetchUserProfile(id, 100)))
                .toList()
        )
    ));
  }

  private static String fetchUserProfile(Integer id, long delayMillis) {
    try {
      TimeUnit.MILLISECONDS.sleep(delayMillis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    String threadName = Thread.currentThread().getName();
    return "Processed UserProfile-" + id + " by " + threadName;
  }
}
