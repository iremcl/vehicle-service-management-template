package edu.yeditepe.comp301.vehicle.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long partId, int requestedQuantity, int availableQuantity) {
        super("Not enough stock for part " + partId + ": requested " + requestedQuantity
                + ", available " + availableQuantity);
    }
}
