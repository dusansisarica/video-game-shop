package github.com.dusansisarica.videogameshop.dto;


import github.com.dusansisarica.videogameshop.enums.ActionType;
import github.com.dusansisarica.videogameshop.model.Discount;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DiscountDto {
    public Integer id;
    public String name;
    @Enumerated(EnumType.STRING)
    public ActionType actionType;
    public double discountValue;

    public LocalDate startDate;
    public LocalDate endDate;
    public String imageUrl;

    public DiscountDto(DiscountDto other) {
        this.id = other.id;
        this.name = other.name;
        this.discountValue = other.discountValue;
        this.actionType = other.actionType;
        this.startDate = other.startDate;
        this.endDate = other.endDate;
        this.imageUrl = other.imageUrl;
    }

    public DiscountDto(Discount discount) {
        this.id = discount.getId();
        this.name = discount.getName();
        this.discountValue = discount.getDiscountValue();
        this.actionType = discount.getActionType();
        this.startDate = discount.getStartDate();
        this.endDate = discount.getEndDate();
        this.imageUrl = discount.getImageUrl();

    }

}
