package dev.iravest.gamehub.user.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    private UUID id;

    //personal name
    @Column(name= "full_name", length = 120, nullable = false)
    private String fullName;

    @Column(length = 255, unique = true, nullable = false)
    private String email;

    @Column(length = 30, unique = true, nullable = false)
    private String phone;

    //Status predefined as Active for every user
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt; // Does not depends of local hour

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt; // Does not depends of local hour

    @PrePersist//Before making any Insert, Hibernate calls this method to register createdAt and updatedAt as the same exact time/hour
    protected void onCreate(){
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate //Before making any Update, Hibernate calls this method and only updates updatedAt
    protected void onUpdate(){
        this.updatedAt = Instant.now();
    }


    protected User(){
    }

    public User(UUID id, String fullName, String email, String phone, UserStatus status){
        this.id = id;
        this.status = UserStatus.ACTIVE;
        update(fullName, email, phone, status);
    }

    public void update(String fullName, String email, String phone, UserStatus status) {
        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.phone = phone.trim();
        this.status = status != null ? status : this.status;
    }

    public UUID getId() {return id;}
    public String getFullName() {return fullName;}
    public String getEmail() {return email;}
    public String getPhone() {return phone;}
    public UserStatus getStatus() {return status;}
    public Instant getCreatedAt() {return createdAt;}
    public Instant getUpdatedAt() {return updatedAt;}
}
