package fr.uge.booqin.service.payment;

@FunctionalInterface
public interface AmountCalculationStrategy {
    long calculateAmount(String username);
}
