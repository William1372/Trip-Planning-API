package dat.entities;

import dat.dtos.TripDTO;
import dat.enums.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "trip")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trip_id", nullable = false, unique = true)
    private Integer tripId;

    @Setter
    @Column(name = "trip_name", nullable = false)
    private String tripName;

    @Setter
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Setter
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Setter
    @Column(name = "location_coordinates", nullable = false)
    private String locationCoordinates;

    @Setter
    @Column(name = "price", nullable = false)
    private double price;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private Category category;

    @Setter
    @ManyToOne
    @JoinColumn(name = "guide_id", nullable = false)
    private Guide guide;

    public Trip(String tripName, LocalDateTime startTime, LocalDateTime endTime, String locationCoordinates, double price, Category category) {
        this.tripName = tripName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.locationCoordinates = locationCoordinates;
        this.price = price;
        this.category = category;
    }

    public Trip(TripDTO tripDTO) {
        this.tripId = tripDTO.getTripId();
        this.tripName = tripDTO.getTripName();
        this.startTime = tripDTO.getStartTime();
        this.endTime = tripDTO.getEndTime();
        this.locationCoordinates = tripDTO.getLocationCoordinates();
        this.price = tripDTO.getPrice();
        this.category = tripDTO.getCategory();
        // guide sættes separat af Guide.setTrips()
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Trip trip = (Trip) o;
        return Objects.equals(tripId, trip.tripId) && Objects.equals(guide, trip.guide);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tripId, guide);
    }
}
