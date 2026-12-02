package com.connected.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

@Entity
@Table(name = "teachers")
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private Integer age;
    private String experience;
    private String degree;
    private LocalDate joiningDate;

    @Column(length = 1000)
    private String objective;

    private String subject;

    @Column(nullable = false, unique = true)
    private String email;

    private String contact;
    private String photoUrl;
    private String address;
    private Integer salary;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    @JsonProperty("exp")
    public String getExp() { return experience; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }

    @JsonProperty("joining")
    public Date getJoining() {
        return joiningDate != null
                ? Date.from(joiningDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
                : null;
    }

    public String getObjective() { return objective; }
    public void setObjective(String objective) { this.objective = objective; }

    @JsonProperty("message")
    public String getMessage() { return objective; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Integer getSalary() { return salary; }
    public void setSalary(Integer salary) { this.salary = salary; }
}
