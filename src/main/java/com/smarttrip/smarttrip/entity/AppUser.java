
package com.smarttrip.smarttrip.entity;

import com.smarttrip.smarttrip.enums.Role;
import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class AppUser extends BaseEntity {

    // ============================================
    // 1. שיוך לבית ספר
    // ============================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id")
    private School school;


    // ============================================
    // 2. פרטי המשתמש
    // ============================================

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(length = 150)
    private String email;

    @Column(length = 30)
    private String phone;


    // ============================================
    // 3. הרשאות ואבטחה
    // ============================================

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private boolean mustChangePassword = true;


    // ============================================
    // 4. Constructor
    // ============================================

    public AppUser() {
    }


    // ============================================
    // 5. Getters and Setters
    // ============================================

    // School

    public School getSchool() {
        return school;
    }

    public void setSchool(School school) {
        this.school = school;
    }


    // Username

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }


    // Password Hash

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }


    // Full Name

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }


    // Email

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    // Phone

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }


    // Role

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }


    // Enabled

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }


    // Must Change Password

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(
            boolean mustChangePassword) {

        this.mustChangePassword = mustChangePassword;
    }


    // ============================================
    // 6. בדיקת תקינות שיוך המשתמש לבית ספר
    // ============================================

    @PrePersist
    @PreUpdate
    private void validateSchool() {

        // מנהל מערכת ראשי אינו משויך לבית ספר
        if (role == Role.SUPER_ADMIN && school != null) {

            throw new IllegalStateException(
                    "SUPER_ADMIN cannot belong to a school"
            );
        }

        // כל משתמש אחר חייב להיות משויך לבית ספר
        if (role != Role.SUPER_ADMIN && school == null) {

            throw new IllegalStateException(
                    "School is required for this role"
            );
        }
    }
}
