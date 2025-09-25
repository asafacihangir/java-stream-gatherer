package org.phoenix.gatherer._01_gatherer_fold;

import java.util.List;
import java.util.stream.Gatherers;

public class _01GathererFoldMainApp {

  void main(){

    List<_01ProductRow> cart = List.of(
        new _01ProductRow("Apple", 100.0, 2, 10.0),
        new _01ProductRow("Banana", 150.0, 1, 15.0),
        new _01ProductRow("Orange", 120.0, 3, 20.0),
        new _01ProductRow("Pear", 110.0, 1, 10.0),
        new _01ProductRow("Grapes", 120.0, 1, 10.0)
    );

    _01CartSummary summary = cart.stream().gather(Gatherers.fold(
        () -> new _01CartSummary(0d, 0d, 0d, 0d, 0d, 0),

        ((cartSummary, productRow) -> {
          double itemTotal = productRow.price() * productRow.quantity();
          double discountAmount = itemTotal * (productRow.discountPercentage() / 100);
          double discountedTotal = itemTotal - discountAmount;

          double newSubTotal = cartSummary.subTotal() + discountedTotal;
          double newTotalDiscount = cartSummary.totalDiscount() + discountAmount;
          int newTotalItems = cartSummary.totalItems() + productRow.quantity();

          // VAT 20%
          double newTax = newSubTotal * 0.20;

          // Shipping: Free over $500, $50 otherwise
          double newShipping = newSubTotal > 500 ? 0 : 50;

          double newGrandTotal = newSubTotal + newTax + newShipping;

          return new _01CartSummary(
              newSubTotal,
              newTotalDiscount,
              newTax,
              newShipping,
              newGrandTotal,
              newTotalItems
          );
        })
    )).findFirst().orElseThrow();

    System.out.println("═══════════════════════════════════");
    System.out.println("         CART SUMMARY");
    System.out.println("═══════════════════════════════════");
    System.out.printf("Subtotal:          $%,10.2f\n", summary.subTotal());
    System.out.printf("Total Discount:    $%,10.2f\n", summary.totalDiscount());
    System.out.printf("VAT (20%%):         $%,10.2f\n", summary.tax());
    System.out.printf("Shipping:          $%,10.2f\n", summary.shipping());
    System.out.println("───────────────────────────────────");
    System.out.printf("GRAND TOTAL:       $%,10.2f\n", summary.grandTotal());
    System.out.printf("Total Items:       %d\n", summary.totalItems());
    System.out.println("═══════════════════════════════════");


  }

}
