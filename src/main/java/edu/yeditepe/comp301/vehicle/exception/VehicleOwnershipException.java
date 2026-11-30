package edu.yeditepe.comp301.vehicle.exception;

public class VehicleOwnershipException extends RuntimeException {
    public VehicleOwnershipException(Long vehicleId, Long customerId) {
        super("Vehicle " + vehicleId + " does not belong to customer " + customerId);
    }
}
