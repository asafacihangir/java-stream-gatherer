package org.phoenix.gatherer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class BenchmarkUtil {

  public static class BenchmarkResult {

    private final String name;
    private final long durationNanos;
    private final Object result;

    public BenchmarkResult(String name, long durationNanos, Object result) {
      this.name = name;
      this.durationNanos = durationNanos;
      this.result = result;
    }

    public long toMillis() {
      return TimeUnit.NANOSECONDS.toMillis(durationNanos);
    }

    public double toSeconds() {
      return durationNanos / 1_000_000_000.0;
    }

    @Override
    public String toString() {
      return String.format("%s: %d ms", name, toMillis());
    }
  }

  public static <T> BenchmarkResult measure(String name, Supplier<T> operation) {
    // Warmup
    for (int i = 0; i < 3; i++) {
      operation.get();
    }

    // Actual measurement
    long startTime = System.nanoTime();
    T result = operation.get();
    long endTime = System.nanoTime();

    return new BenchmarkResult(name, endTime - startTime, result);
  }

  public static void compare(BenchmarkResult... results) {
    if (results.length < 2) {
      System.out.println("En az 2 sonuç gerekli!");
      return;
    }

    System.out.println("\n=== BENCHMARK SONUÇLARI ===");
    for (BenchmarkResult result : results) {
      System.out.println(result);
    }
  }

  public static <T> void compareMethods(String description, List<NamedSupplier<T>> methods) {
    System.out.println("\n" + description);
    System.out.println("=".repeat(description.length()));

    List<BenchmarkResult> results = new ArrayList<>();
    for (NamedSupplier<T> method : methods) {
      BenchmarkResult result = measure(method.name, method.supplier);
      results.add(result);
    }

    compare(results.toArray(new BenchmarkResult[0]));
  }

  public static class NamedSupplier<T> {

    public final String name;
    public final Supplier<T> supplier;

    public NamedSupplier(String name, Supplier<T> supplier) {
      this.name = name;
      this.supplier = supplier;
    }

    public static <T> NamedSupplier<T> of(String name, Supplier<T> supplier) {
      return new NamedSupplier<>(name, supplier);
    }
  }
}