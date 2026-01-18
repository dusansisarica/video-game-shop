package github.com.dusansisarica.videogameshop.model;

import github.com.dusansisarica.videogameshop.enums.ActionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
//@AllArgsConstructor
@NoArgsConstructor
public class Discount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotNull
    private String name;
    @NotNull
    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    @Column(nullable = false)
    private double discountValue;

    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @ManyToMany(mappedBy = "discounts")
    private List<VideoGame> games;
    private String imageUrl;


    public Discount(Integer id, String name, ActionType actionType, double discountValue, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.name = name;
        this.actionType = actionType;
        //this.games = games;
        this.discountValue = discountValue;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public boolean isDiscountActive() {
        LocalDate currentDateTime = LocalDate.now(); // Trenutni datum i vreme

        // Proveravamo da li je trenutni datum i vreme između startDate i endDate
        return (currentDateTime.isEqual(startDate) || currentDateTime.isAfter(startDate)) &&
                (currentDateTime.isEqual(endDate) || currentDateTime.isBefore(endDate));
    }


}
