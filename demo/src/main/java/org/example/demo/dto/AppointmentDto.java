package org.example.demo.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import org.example.demo.model.Appointment;

public class AppointmentDto {
    private Long id;
    private LocalDateTime dateTime;
    private String status;
    private Long clientId;
    private String clientEmail;
    private Long masterId;
    private String masterEmail;
    private Long serviceId;
    private String serviceName;
    private java.math.BigDecimal servicePrice;

    public AppointmentDto() {}

    public AppointmentDto(Long id, LocalDateTime dateTime, String status, Long clientId, String clientEmail,
                          Long masterId, String masterEmail, Long serviceId, String serviceName, java.math.BigDecimal servicePrice) {
        this.id = id;
        this.dateTime = dateTime;
        this.status = status;
        this.clientId = clientId;
        this.clientEmail = clientEmail;
        this.masterId = masterId;
        this.masterEmail = masterEmail;
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.servicePrice = servicePrice;
    }

    public static AppointmentDto fromEntity(Appointment appointment) {
        if (appointment == null) return null;
        Long cId = appointment.getClient() != null ? appointment.getClient().getId() : null;
        String cEmail = appointment.getClient() != null ? appointment.getClient().getEmail() : null;
        Long mId = appointment.getMaster() != null ? appointment.getMaster().getId() : null;
        String mEmail = appointment.getMaster() != null ? appointment.getMaster().getEmail() : null;
        Long sId = appointment.getService() != null ? appointment.getService().getId() : null;
        String sName = appointment.getService() != null ? appointment.getService().getName() : null;
        java.math.BigDecimal sPrice = appointment.getService() != null ? appointment.getService().getPrice() : null;

        return new AppointmentDto(
                appointment.getId(),
                appointment.getDateTime(),
                appointment.getStatus(),
                cId,
                cEmail,
                mId,
                mEmail,
                sId,
                sName,
                sPrice
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public String getClientEmail() { return clientEmail; }
    public void setClientEmail(String clientEmail) { this.clientEmail = clientEmail; }
    public Long getMasterId() { return masterId; }
    public void setMasterId(Long masterId) { this.masterId = masterId; }
    public String getMasterEmail() { return masterEmail; }
    public void setMasterEmail(String masterEmail) { this.masterEmail = masterEmail; }
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public java.math.BigDecimal getServicePrice() { return servicePrice; }
    public void setServicePrice(java.math.BigDecimal servicePrice) { this.servicePrice = servicePrice; }

    public static class CreateRequest {
        @NotNull(message = "Укажите дату и время")
        @Future(message = "Можно записаться только на будущее время")
        private LocalDateTime dateTime;

        @NotNull(message = "Укажите услугу")
        private Long serviceId;

        @NotNull(message = "Укажите мастера")
        private Long masterId;

        // Опционально для админов (если не передан, берется текущий авторизованный)
        private Long clientId;

        public CreateRequest() {}

        public CreateRequest(LocalDateTime dateTime, Long serviceId, Long masterId, Long clientId) {
            this.dateTime = dateTime;
            this.serviceId = serviceId;
            this.masterId = masterId;
            this.clientId = clientId;
        }

        public LocalDateTime getDateTime() { return dateTime; }
        public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
        public Long getServiceId() { return serviceId; }
        public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
        public Long getMasterId() { return masterId; }
        public void setMasterId(Long masterId) { this.masterId = masterId; }
        public Long getClientId() { return clientId; }
        public void setClientId(Long clientId) { this.clientId = clientId; }
    }

    public static class UpdateStatusRequest {
        @NotBlank(message = "Статус не может быть пустым")
        private String status;

        public UpdateStatusRequest() {}
        public UpdateStatusRequest(String status) { this.status = status; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
