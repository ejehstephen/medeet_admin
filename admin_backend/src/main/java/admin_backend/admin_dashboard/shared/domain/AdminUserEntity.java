package admin_backend.admin_dashboard.shared.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class AdminUserEntity {

    @Id
    @Column(name = "uid", nullable = false, unique = true)
    private String uid;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "user_type", nullable = false)
    private String userType;

    @Column(name = "account_status", nullable = false)
    private String accountStatus;

    @Column(name = "user_created_at")
    private java.math.BigInteger userCreatedAt;

    // Getters and Setters
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public java.math.BigInteger getUserCreatedAt() {
        return userCreatedAt;
    }

    public void setUserCreatedAt(java.math.BigInteger userCreatedAt) {
        this.userCreatedAt = userCreatedAt;
    }
}
