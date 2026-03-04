package admin_backend.admin_dashboard.patient_management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "profiles")
public class PatientProfileEntity {

    @Id
    @Column(name = "uid")
    private String uid;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "phone_code")
    private String phoneCode;

    @Column(name = "phone_no")
    private String phoneNo;

    @Column(name = "speciality")
    private String speciality;

    @Column(name = "user_type")
    private String userType;

    protected PatientProfileEntity() {
    }

    public String getUid() {
        return uid;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneCode() {
        return phoneCode;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public String getSpeciality() {
        return speciality;
    }

    public String getUserType() {
        return userType;
    }
}
