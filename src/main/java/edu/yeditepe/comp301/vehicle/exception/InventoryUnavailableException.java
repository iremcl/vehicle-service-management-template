package edu.yeditepe.comp301.vehicle.exception;

public class InventoryUnavailableException extends RuntimeException {
    public InventoryUnavailableException(Throwable cause) {
        super("Parts Inventory Service is unavailable", cause);
    }
}
