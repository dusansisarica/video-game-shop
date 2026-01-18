package github.com.dusansisarica.videogameshop.dto;

import github.com.dusansisarica.videogameshop.enums.Tier;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoyaltyPointsDto {
    public Integer points;
    public Tier tier;
}
