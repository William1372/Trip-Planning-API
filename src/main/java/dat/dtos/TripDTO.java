package dat.dtos;

import dat.entities.Guide;
import dat.entities.Trip;
import dat.enums.Category;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
@Data
@AllArgsConstructor
@Builder
public class TripDTO {

    private Integer tripId;
    private String tripName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String locationCoordinates;
    private double price;
    private Category category;
    private Integer guideId;

    public TripDTO(Trip trip){

        this.tripId = trip.getTripId();
        this.tripName = trip.getTripName();
        this.startTime = trip.getStartTime();
        this.endTime = trip.getEndTime();
        this.locationCoordinates = trip.getLocationCoordinates();
        this.price = trip.getPrice();
        this.category = trip.getCategory();
        this.guideId = trip.getGuide() != null ? trip.getGuide().getId() : null;

    }

    public static List<TripDTO> toTripDTOList(List<Trip> trips){
        return List.of(trips.stream().map(TripDTO::new).toArray(TripDTO[]::new));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TripDTO tripDTO = (TripDTO) o;
        return Double.compare(tripDTO.price, price) == 0 &&
                java.util.Objects.equals(tripId, tripDTO.tripId) &&
                java.util.Objects.equals(tripName, tripDTO.tripName) &&
                java.util.Objects.equals(startTime, tripDTO.startTime) &&
                java.util.Objects.equals(endTime, tripDTO.endTime) &&
                java.util.Objects.equals(locationCoordinates, tripDTO.locationCoordinates) &&
                category == tripDTO.category &&
                java.util.Objects.equals(guideId, tripDTO.guideId);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(tripId, tripName, startTime, endTime, locationCoordinates, price, category, guideId);
    }


}
