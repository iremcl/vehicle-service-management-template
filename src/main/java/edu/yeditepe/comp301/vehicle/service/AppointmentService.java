package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;

import java.math.*;
import java.util.*;
import java.time.LocalDate;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.exception.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    public ServiceAppointment create(AppointmentRequest r) {
        Customer customer = customers.findById(r.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer " + r.customerId() + " not found"));
        Vehicle vehicle = vehicles.findById(r.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle " + r.vehicleId() + " not found"));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new VehicleOwnershipException(vehicle.getId(), customer.getId());
        }

        List<AppointmentItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (AppointmentRequest.ItemRequest item : r.items()) {
            PartsInventoryClient.PartResponse part;
            PartsInventoryClient.AvailabilityResponse stock;
            try {
                part = inventory.getPart(item.partId());
                stock = inventory.checkAvailability(item.partId(), item.quantity());
            } catch (HttpClientErrorException.NotFound e) {
                throw new ResourceNotFoundException("Part " + item.partId() + " not found in inventory");
            } catch (RestClientException e) {
                throw new InventoryUnavailableException(e);
            }
            if (!stock.available()) {
                throw new InsufficientStockException(item.partId(), item.quantity(), stock.availableQuantity());
            }
            items.add(new AppointmentItem(item.description(), item.partId(), item.quantity(), part.unitPrice()));
            total = total.add(part.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }

        ServiceAppointment appointment = new ServiceAppointment(r.appointmentDate(), "SCHEDULED", customer, vehicle);
        items.forEach(appointment::addItem);
        appointment.setEstimatedTotal(total.setScale(2, RoundingMode.HALF_UP));
        return appointments.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment get(Long id) {
        ServiceAppointment appointment = appointments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment " + id + " not found"));
        appointment.getItems().size();
        return appointment;
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }

    public List<ServiceAppointment> byStatusAfter(String status, LocalDate after) {
        return appointments.findByStatusAndDateAfter(status, after);
    }
}