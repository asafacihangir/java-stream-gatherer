package org.phoenix.gatherer._03_gatherer_windowfixed;

import java.util.*;
import java.util.stream.*;
import java.util.concurrent.TimeUnit;
import java.time.LocalDateTime;

public class BulkSMSSystem {


  record Customer(String id, String phone, String name, String segment) {}

    record SMSBatch(
        int batchNumber,
        List<Customer> recipients,
        LocalDateTime sentTime,
        String status,
        int successCount,
        int failureCount
    ) {}

    static void main() throws InterruptedException {
      List<Customer> customers = IntStream.rangeClosed(1, 273)
            .mapToObj(i -> new Customer(
                "C" + String.format("%04d", i),
                "555" + String.format("%07d", 1000000 + i),
                "Customer " + i,
                i % 3 == 0 ? "Premium" : i % 2 == 0 ? "Standard" : "New"
            ))
            .toList();

        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("           BULK SMS SENDING SYSTEM");
        System.out.println("═══════════════════════════════════════════════════");
        System.out.printf("Total Customers: %d\n", customers.size());
        System.out.println("Batch Size: 100 customers/batch");
        System.out.println("═══════════════════════════════════════════════════\n");

        List<SMSBatch> smsBatches = customers.stream()
            .gather(Gatherers.windowFixed(100))
            .map(new BatchCreator())
            .toList();

        // Send each batch sequentially (simulate API limits)
        for (SMSBatch batch : smsBatches) {
            System.out.printf("📤 Sending Batch #%d...\n", batch.batchNumber);
            System.out.printf("   Recipients: %d\n", batch.recipients.size());

            // Simulate SMS sending
            SMSBatch result = sendSMS(batch);

            System.out.printf("   ✅ Successful: %d\n", result.successCount);
            System.out.printf("   ❌ Failed: %d\n", result.failureCount);
            System.out.printf("   Status: %s\n", result.status);
            System.out.println("   " + "-".repeat(40));

            // API rate limiting simulation
            TimeUnit.SECONDS.sleep(1);
        }

        // Summary report
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("                SUMMARY REPORT");
        System.out.println("═══════════════════════════════════════════════════");

        int totalSuccess = smsBatches.stream()
            .mapToInt(b -> b.successCount)
            .sum();
        int totalFailure = smsBatches.stream()
            .mapToInt(b -> b.failureCount)
            .sum();

        System.out.printf("Total Batches: %d\n", smsBatches.size());
        System.out.printf("Total Successful: %d (%.1f%%)\n",
            totalSuccess,
            (totalSuccess * 100.0) / customers.size());
        System.out.printf("Total Failed: %d (%.1f%%)\n",
            totalFailure,
            (totalFailure * 100.0) / customers.size());

        // Segment distribution
        System.out.println("\nSegment Distribution:");
        customers.stream()
            .collect(Collectors.groupingBy(Customer::segment, Collectors.counting()))
            .forEach((segment, count) ->
                System.out.printf("  %s: %d customers\n", segment, count));
    }

    static class BatchCreator implements java.util.function.Function<List<Customer>, SMSBatch> {
        private int batchCounter = 0;

        @Override
        public SMSBatch apply(List<Customer> customers) {
            batchCounter++;
            return new SMSBatch(
                batchCounter,
                customers,
                LocalDateTime.now(),
                "Pending",
                0,
                0
            );
        }
    }

    static SMSBatch sendSMS(SMSBatch batch) {
        Random random = new Random();
        int successful = 0;
        int failed = 0;

        for (Customer customer : batch.recipients) {
            // 95% success rate simulation
            if (random.nextDouble() < 0.95) {
                successful++;
            } else {
                failed++;
            }
        }

        return new SMSBatch(
            batch.batchNumber,
            batch.recipients,
            LocalDateTime.now(),
            "Completed",
            successful,
            failed
        );
    }
}