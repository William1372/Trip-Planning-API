package dat.dtos;

import dat.entities.Guide;
import dat.entities.Trip;
import lombok.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@Data
@AllArgsConstructor
@Builder
public class GuideDTO {

    private Integer id;
    private String guideName;
    private String guideEmail;
    private String guidePhoneNumber;
    private int yearsOfExperience;
    private Set<TripDTO> trips = new HashSet<>();

    public GuideDTO(Guide guide){

        this.id = guide.getId();
        this.guideName = guide.getGuideName();
        this.guideEmail = guide.getGuideMail();
        this.guidePhoneNumber = guide.getGuidePhoneNumber();
        this.yearsOfExperience = guide.getYearsOfExperience();
        if (guide.getTrips() != null) {
            guide.getTrips().forEach(trip -> trips.add(new TripDTO(trip)));
        }

    }

    public GuideDTO(String guideName, String guideEmail, String guidePhoneNumber){

        this.guideName = guideName;
        this.guideEmail = guideEmail;
        this.guidePhoneNumber = guidePhoneNumber;

    }

    public static List<GuideDTO> toGuideDTOList(List<Guide> guides){

        return guides.stream().map(GuideDTO::new).collect(Collectors.toList());

    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof GuideDTO guideDTO)) return false;

        return getId().equals(guideDTO.getId());
    }

    @Override
    public int hashCode(){ return getId().hashCode(); }

}
