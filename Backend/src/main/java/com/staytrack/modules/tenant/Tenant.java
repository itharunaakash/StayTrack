package com.staytrack.modules.tenant;

import com.staytrack.common.enums.TenantStatus;
//import com.staytrack.modules.room.Room;
//import com.staytrack.modules.user.User;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tenants")
public class Tenant {

    @Id
    @GeneratedValue
    private UUID id;
    // @ManyToOne
    // @JoinColumn(name = "user_id")
    // private User user;

    // @ManyToOne
    // @JoinColumn(name = "room_id")
    // private Room room;

    @Column(nullable = false)
    private String name;
    private String phone;
    private String email;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    @Enumerated(EnumType.STRING)
    private TenantStatus status;

    //@ManyToOne
    //@JoinColumn(name = "room_id")
    //private Room room;  

    public Tenant() {}

    // Getters and setters
    public UUID getId() { return id; }
    //public User getUser() { return user; }
    //public void setUser(User user) { this.user = user; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public TenantStatus getStatus() { return status; }
    public void setStatus(TenantStatus status) { this.status = status; }
    //public Room getRoom() { return room; }
    //public void setRoom(Room room) { this.room = room; }
}