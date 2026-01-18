package github.com.dusansisarica.videogameshop.model;

import github.com.dusansisarica.videogameshop.enums.Tier;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class LoyaltyPoints {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @NotNull
    private User user;

    @NotNull
    private Integer points;
    @Enumerated(EnumType.STRING)
    @NotNull
    private Tier tier;
}
