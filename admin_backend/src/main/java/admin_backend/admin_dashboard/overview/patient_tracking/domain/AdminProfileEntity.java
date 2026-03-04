package admin_backend.admin_dashboard.overview.patient_tracking.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigInteger;

@Entity
@Table(name = "profiles")
public class AdminProfileEntity {

    @Id
    @Column(name = "uid")
    private String uid;

    @Column(name = "user_type")
    private String userType;

    @Column(name = "gender")
    private String gender;

    @Column(name = "profile_created_at")
    private BigInteger profileCreatedAt;

    protected AdminProfileEntity() {
    }

    public String getUid() {
        return uid;
    }

    public String getUserType() {
        return userType;
    }

    public String getGender() {
        return gender;
    }

    public BigInteger getProfileCreatedAt() {
        return profileCreatedAt;
    }
}
