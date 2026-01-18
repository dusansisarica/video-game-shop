package github.com.dusansisarica.videogameshop.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class GenrePlatformSalesDto {
    public String name;
    public Long totalSold;

    public GenrePlatformSalesDto(Enum<?> name, Long totalSold) {
        this.name = name.toString();
        this.totalSold = totalSold;
    }

}
