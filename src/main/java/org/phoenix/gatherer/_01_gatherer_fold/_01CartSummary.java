package org.phoenix.gatherer._01_gatherer_fold;

public record _01CartSummary(
    double subTotal,         // araToplam
    double totalDiscount,    // toplamIndirim
    double tax,              // vergi
    double shipping,         // kargo
    double grandTotal,       // genelToplam
    int totalItems           // toplamUrun
) {}