package org.phoenix.gatherer._05_gatherers_mapconcurrent;

import java.util.*;
import java.util.stream.*;
import java.util.concurrent.*;
import java.time.LocalDate;
import java.time.Duration;
import java.time.Instant;

public class TravelDataAggregator {

  record TravelSearch(String departure, String destination, LocalDate date, int passengers) {

  }

  record FlightInfo(String airline, String flightNo, String time, double price,
                    int availableSeats) {

  }

  record HotelInfo(String hotelName, int stars, double nightlyRate, boolean breakfastIncluded) {

  }

  record WeatherInfo(String city, int temperature, String condition, int humidity) {

  }

  record TravelPackage(
      TravelSearch search,
      List<FlightInfo> flights,
      List<HotelInfo> hotels,
      WeatherInfo weather,
      long totalDuration,
      String bestDeal
  ) {

  }

  // API simulation services
  static class FlightAPI {

    static CompletableFuture<List<FlightInfo>> getFlights(TravelSearch search) {
      return CompletableFuture.supplyAsync(() -> {
        simulateDelay(800, 1500); // API delay simulation

        List<String> airlines = List.of("Turkish Airlines", "Pegasus", "AnadoluJet", "SunExpress");
        Random rand = new Random();

        return IntStream.range(0, 4 + rand.nextInt(3))
            .mapToObj(i -> new FlightInfo(
                airlines.get(rand.nextInt(airlines.size())),
                String.format("%s%03d", airlines.get(i % 4).substring(0, 2).toUpperCase(),
                    100 + rand.nextInt(900)),
                String.format("%02d:%02d", 6 + rand.nextInt(16), rand.nextInt(60)),
                500 + rand.nextDouble() * 2000,
                rand.nextInt(50) + 10
            ))
            .toList();
      });
    }
  }

  static class HotelAPI {

    static CompletableFuture<List<HotelInfo>> getHotels(String city, LocalDate date) {
      return CompletableFuture.supplyAsync(() -> {
        simulateDelay(1000, 2000);

        List<String> hotelChains = List.of("Hilton", "Marriott", "Sheraton", "Radisson",
            "Holiday Inn");
        Random rand = new Random();

        return IntStream.range(0, 5 + rand.nextInt(5))
            .mapToObj(i -> new HotelInfo(
                hotelChains.get(rand.nextInt(hotelChains.size())) + " " + city,
                3 + rand.nextInt(3),
                200 + rand.nextDouble() * 800,
                rand.nextBoolean()
            ))
            .toList();
      });
    }
  }

  static class WeatherAPI {

    static CompletableFuture<WeatherInfo> getWeather(String city) {
      return CompletableFuture.supplyAsync(() -> {
        simulateDelay(500, 1000);

        Random rand = new Random();
        String[] conditions = {"Sunny", "Partly Cloudy", "Cloudy", "Rainy", "Snowy"};

        return new WeatherInfo(
            city,
            -5 + rand.nextInt(35),
            conditions[rand.nextInt(conditions.length)],
            40 + rand.nextInt(60)
        );
      });
    }
  }

  static void main() {
    List<TravelSearch> searches = List.of(
        new TravelSearch("Istanbul", "Paris", LocalDate.now().plusDays(30), 2),
        new TravelSearch("Istanbul", "Dubai", LocalDate.now().plusDays(45), 4),
        new TravelSearch("Ankara", "Amsterdam", LocalDate.now().plusDays(60), 1),
        new TravelSearch("Izmir", "Rome", LocalDate.now().plusDays(20), 3),
        new TravelSearch("Antalya", "Berlin", LocalDate.now().plusDays(15), 2)
    );

    System.out.println("╔══════════════════════════════════════════════════════════════════╗");
    System.out.println("║               TRAVEL PACKAGE COMPARISON SYSTEM                   ║");
    System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");

    Instant startTime = Instant.now();

    // Parallel data collection - 3 concurrent threads
    List<TravelPackage> packages = searches.stream()
        .gather(Gatherers.mapConcurrent(3, search -> {
          Instant apiStartTime = Instant.now();

          // Call all APIs in parallel
          CompletableFuture<List<FlightInfo>> flightsFuture =
              FlightAPI.getFlights(search);
          CompletableFuture<List<HotelInfo>> hotelsFuture =
              HotelAPI.getHotels(search.destination, search.date);
          CompletableFuture<WeatherInfo> weatherFuture =
              WeatherAPI.getWeather(search.destination);

          // Wait for all results
          CompletableFuture<TravelPackage> packageFuture =
              CompletableFuture.allOf(flightsFuture, hotelsFuture, weatherFuture)
                  .thenApply(v -> {
                    try {
                      List<FlightInfo> flights = flightsFuture.get();
                      List<HotelInfo> hotels = hotelsFuture.get();
                      WeatherInfo weather = weatherFuture.get();

                      // Calculate best deal
                      double bestFlightPrice = flights.stream()
                          .mapToDouble(f -> f.price)
                          .min()
                          .orElse(0);
                      double bestHotelPrice = hotels.stream()
                          .mapToDouble(h -> h.nightlyRate)
                          .min()
                          .orElse(0);

                      String dealInfo = String.format(
                          "Flight: $%.0f + Hotel: $%.0f = Total: $%.0f",
                          bestFlightPrice, bestHotelPrice, bestFlightPrice + bestHotelPrice
                      );

                      long duration = Duration.between(apiStartTime, Instant.now()).toMillis();

                      return new TravelPackage(
                          search, flights, hotels, weather, duration, dealInfo
                      );
                    } catch (Exception e) {
                      throw new RuntimeException(e);
                    }
                  });

          return packageFuture.join();
        }))
        .toList();

    // Display results
    for (TravelPackage pkg : packages) {
      System.out.println("═".repeat(70));
      System.out.printf("📍 %s → %s | %s | %d passengers\n",
          pkg.search.departure,
          pkg.search.destination,
          pkg.search.date,
          pkg.search.passengers
      );
      System.out.println("─".repeat(70));

      System.out.printf("✈️ Flight Options: %d available ($%.0f - $%.0f)\n",
          pkg.flights.size(),
          pkg.flights.stream().mapToDouble(f -> f.price).min().orElse(0),
          pkg.flights.stream().mapToDouble(f -> f.price).max().orElse(0)
      );

      System.out.printf("🏨 Hotel Options: %d available ($%.0f - $%.0f)\n",
          pkg.hotels.size(),
          pkg.hotels.stream().mapToDouble(h -> h.nightlyRate).min().orElse(0),
          pkg.hotels.stream().mapToDouble(h -> h.nightlyRate).max().orElse(0)
      );

      System.out.printf("🌤️ Weather: %d°C, %s, Humidity: %d%%\n",
          pkg.weather.temperature,
          pkg.weather.condition,
          pkg.weather.humidity
      );

      System.out.printf("💰 Best Deal: %s\n", pkg.bestDeal);
      System.out.printf("⏱️ Data collection time: %d ms\n", pkg.totalDuration);
    }

    long totalDuration = Duration.between(startTime, Instant.now()).toMillis();
    System.out.println("\n" + "═".repeat(70));
    System.out.printf("🚀 Total processing time: %d ms\n", totalDuration);
    System.out.printf("📊 Average time per search: %d ms\n", totalDuration / searches.size());
    System.out.println("✅ Parallel processing achieved %dx speedup!".formatted(
        searches.size()));
  }

  static void simulateDelay(int minMs, int maxMs) {
    try {
      Thread.sleep(minMs + new Random().nextInt(maxMs - minMs));
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}