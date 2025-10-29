package dat.entities;

import dat.dtos.GuideDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
@Getter
@NoArgsConstructor
@Entity
@Table(name = "guide")

public class Guide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "guide_id", nullable = false, unique = true)
    private Integer id;

    @Setter
    @Column(name = "guide_name", nullable = false, unique = true)
    private String guideName;

    @Setter
    @Column(name = "guide_email", nullable = false, unique = true)
    private String guideMail;

    @Setter
    @Column(name = "guide_phone", nullable = false, unique = true)
    private String guidePhoneNumber;

    @Setter
    @Column(name = "years_of_experience", nullable = false, unique = false)
    private int yearsOfExperience;

    @OneToMany(mappedBy = "guide", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<Trip> trips = new HashSet<>();

    public Guide(String guideName, String guidePhoneNumber, String guideMail){

        this.guideName = guideName;
        this.guidePhoneNumber = guidePhoneNumber;
        this.guideMail = guideMail;

    }

    public Guide(GuideDTO guideDTO){

        this.id = guideDTO.getId();
        this.guideName = guideDTO.getGuideName();
        this.guidePhoneNumber = guideDTO.getGuidePhoneNumber();
        this.guideMail = guideDTO.getGuideEmail();
        if(guideDTO.getTrips() != null){

            guideDTO.getTrips().forEach(tripDTO -> trips.add(new Trip(tripDTO)));

        }

    }

    public void setTrips(Set<Trip> trips){

        if(trips != null){

            this.trips = trips;
            for(Trip trip : trips){
                trip.setGuide(this);
            }
        }
    }

    public void addTrip(Trip trip){

        if(trip != null){
            this.trips.add(trip);
            trip.setGuide(this);
        }
    }

    @Override
    public boolean equals(Object o){

        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Guide guide = (Guide) o;
        return Objects.equals(guideName, guide.guideName);

    }

    @Override
    public int hashCode(){ return Objects.hash(guideName); }

}
