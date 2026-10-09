package org.example.demo.dto;

import java.math.BigDecimal;
import org.example.demo.model.Role;
import org.example.demo.model.User;

public class UserSummaryDto {
    private Long id;
    private String email;
    private Role role;
    private BigDecimal bonusBalance;

    public UserSummaryDto() {}

    public UserSummaryDto(Long id, String email, Role role, BigDecimal bonusBalance) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.bonusBalance = bonusBalance;
    }

    public static UserSummaryDto fromEntity(User user) {
        if (user == null) return null;
        return new UserSummaryDto(user.getId(), user.getEmail(), user.getRole(), user.getBonusBalance());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public BigDecimal getBonusBalance() { return bonusBalance; }
    public void setBonusBalance(BigDecimal bonusBalance) { this.bonusBalance = bonusBalance; }
}
