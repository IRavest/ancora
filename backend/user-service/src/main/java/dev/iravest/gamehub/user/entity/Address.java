package dev.iravest.gamehub.user.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //Full Direction Data
    @Column(length = 150, nullable = false)
    private String street;
    @Column(name = "street_number", length = 20, nullable = false)
    private String streetNumber;
    @Column(length = 100, nullable = false)
    private String commune;
    @Column(length = 100, nullable = false)
    private String city;
    @Column(length = 100, nullable = false)
    private String region;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt; // Does not depends of local hour

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt; // Does not depends of local hour

    @PrePersist//Before making any Insert, Hibernate calls this method to register createdAt and updatedAt as the same exact time/hour
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void softDelete() {
        this.deletedAt = Instant.now();
        this.isDefault = false;
    }

    public boolean isDeleted() {
        return this.deletedAt != null;
    }
    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    protected Address(){
    }

    public Address(User user, String street, String streetNumber, String commune, String city, String region, boolean isDefault){
        this.user = user;
        update(street, streetNumber, commune, city, region, isDefault);
    }

    public void update(String street, String streetNumber, String commune, String city, String region, boolean isDefault){
        this.street = street.trim();
        this.streetNumber = streetNumber.trim();
        this.commune = commune.trim();
        this.city = city.trim();
        this.region = region.trim();
        this.isDefault = isDefault;
    }

    public User getUser() {return user;}
    public UUID getId() {return id;}
    public String getStreet() {return street;}
    public String getStreetNumber() {return streetNumber;}
    public String getCommune() {return commune;}
    public String getCity() {return city;}
    public String getRegion() {return region;}
    public boolean isDefault() {return isDefault;}
    public Instant getCreatedAt() {return createdAt;}
    public Instant getUpdatedAt() {return updatedAt;}
    public Instant getDeletedAt() {return deletedAt;}


}
