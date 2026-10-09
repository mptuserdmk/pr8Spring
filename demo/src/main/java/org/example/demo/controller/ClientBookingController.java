package org.example.demo.controller;

import org.example.demo.model.Appointment;
import org.example.demo.model.Service;
import org.example.demo.model.User;
import org.example.demo.service.AppointmentService;
import org.example.demo.service.ServiceService;
import org.example.demo.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ClientBookingController {

    private final AppointmentService appointmentService;
    private final ServiceService serviceService;
    private final UserService userService;

    public ClientBookingController(AppointmentService appointmentService,
                                   ServiceService serviceService,
                                   UserService userService) {
        this.appointmentService = appointmentService;
        this.serviceService = serviceService;
        this.userService = userService;
    }

    @GetMapping("/booking")
    public String bookingForm(@RequestParam(value = "serviceId", required = false) Long preselectedServiceId,
                              Model model) {
        model.addAttribute("services", serviceService.findAll());
        model.addAttribute("masters", userService.findAll());
        model.addAttribute("selectedServiceId", preselectedServiceId);
        return "client/booking";
    }

    private User resolveUser(org.springframework.security.core.Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        Object principal = auth.getPrincipal();
        if (principal instanceof User user) {
            return user;
        }
        return userService.findByEmail(auth.getName());
    }

    @PostMapping("/booking")
    public String createBooking(@RequestParam("serviceId") Long serviceId,
                                @RequestParam("masterId") Long masterId,
                                @RequestParam("dateTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTime,
                                org.springframework.security.core.Authentication auth,
                                RedirectAttributes redirectAttributes) {
        User currentUser = resolveUser(auth);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            Service service = serviceService.findById(serviceId);
            if (service == null) {
                redirectAttributes.addFlashAttribute("error", "Выбранная услуга не найдена");
                return "redirect:/booking";
            }

            User master = userService.findById(masterId);
            if (master == null) {
                redirectAttributes.addFlashAttribute("error", "Выбранный мастер не найден");
                return "redirect:/booking";
            }

            appointmentService.bookAppointment(currentUser, master, service, dateTime);
            redirectAttributes.addFlashAttribute("success", "Поздравляем! Вы успешно записались на услугу: " + service.getName());
            return "redirect:/my-appointments";

        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/booking";
        }
    }

    @GetMapping("/my-appointments")
    public String myAppointments(org.springframework.security.core.Authentication auth, Model model) {
        User currentUser = resolveUser(auth);
        if (currentUser == null) {
            return "redirect:/login";
        }
        List<Appointment> appointments = appointmentService.findByClient(currentUser);
        model.addAttribute("appointments", appointments);
        return "client/my-appointments";
    }

    @PostMapping("/my-appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id,
                                    org.springframework.security.core.Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        User currentUser = resolveUser(auth);
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            appointmentService.cancelByClient(id, currentUser);
            redirectAttributes.addFlashAttribute("success", "Запись #" + id + " успешно отменена");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my-appointments";
    }
}
