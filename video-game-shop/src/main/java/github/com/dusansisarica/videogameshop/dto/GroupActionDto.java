package github.com.dusansisarica.videogameshop.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GroupActionDto {
    public DiscountDto discountDto;
    public List<Integer> gameIds;
    public List<String> platforms;
    public List<String> genres;
}
