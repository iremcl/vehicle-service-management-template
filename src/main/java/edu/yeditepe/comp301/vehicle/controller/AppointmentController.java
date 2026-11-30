package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.math.*;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDetails create(@Valid @RequestBody AppointmentRequest r) {
        return AppointmentDetails.from(s.create(r));
    }

    @GetMapping("/appointments/{id}")
    public AppointmentDetails get(@PathVariable Long id) {
        return AppointmentDetails.from(s.get(id));
    }

    public record AppointmentDetails(Long id, LocalDate appointmentDate, String status, BigDecimal estimatedTotal,
                                     Customer customer, Vehicle vehicle, List<AppointmentItem> items) {
        static AppointmentDetails from(ServiceAppointment a) {
            return new AppointmentDetails(a.getId(), a.getAppointmentDate(), a.getStatus(), a.getEstimatedTotal(),
                    a.getCustomer(), a.getVehicle(), List.copyOf(a.getItems()));
        }
    }

    @GetMapping("/customers/{id}/appointments")
    public List<ServiceAppointment> customer(@PathVariable Long id) {
        return s.byCustomer(id);
    }

    @GetMapping("/vehicles/{id}/appointments")
    public List<ServiceAppointment> vehicle(@PathVariable Long id) {
        return s.byVehicle(id);
    }

    @GetMapping("/customers/{id}/appointments/total")
    public BigDecimal total(@PathVariable Long id) {
        return s.totalForCustomer(id);
    }

    @GetMapping("/appointments")
    public List<ServiceAppointment> byStatusAfter(@RequestParam String status,
                                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate after) {
        return s.byStatusAfter(status, after);
    }
}