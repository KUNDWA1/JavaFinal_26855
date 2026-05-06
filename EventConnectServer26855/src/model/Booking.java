package model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column
    private String message;

    @Column(name = "price_offered")
    private double priceOffered;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt = new Date();

    public enum BookingStatus {
        PENDING, ACCEPTED, REJECTED, CANCELLED
    }

    public Booking() {}

    public Booking(Event event, Vendor vendor, double priceOffered, String message) {
        this.event = event;
        this.vendor = vendor;
        this.priceOffered = priceOffered;
        this.message = message;
        this.status = BookingStatus.PENDING;
        this.createdAt = new Date();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
    public Vendor getVendor() { return vendor; }
    public void setVendor(Vendor vendor) { this.vendor = vendor; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public double getPriceOffered() { return priceOffered; }
    public void setPriceOffered(double priceOffered) { this.priceOffered = priceOffered; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Booking #" + id + " | " + (event != null ? event.getTitle() : "N/A")
                + " -> " + (vendor != null ? vendor.getBusinessName() : "N/A")
                + " [" + status + "]";
    }
}
