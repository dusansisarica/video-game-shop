package github.com.dusansisarica.videogameshop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import github.com.dusansisarica.videogameshop.enums.Genre;
import github.com.dusansisarica.videogameshop.enums.Platform;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Getter
@Setter
public class VideoGame {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull
    private Integer ID;
    @Column
    @NotNull
    private String title;
    @Column
    @NotNull
    private String description;
    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL)
    private List<Price> price = new ArrayList<>();
    @Column
    @JsonFormat(pattern = "dd/MM/yyyy")
    @NotNull
    private LocalDateTime release_date;
    @ElementCollection(targetClass = Platform.class)
    @CollectionTable
    @Enumerated(EnumType.STRING)
    @NotNull
    private Set<Platform> platforms;
    @ElementCollection(targetClass = Genre.class)
    @CollectionTable
    @Enumerated(EnumType.STRING)
    @NotNull
    private Set<Genre> genres;
    @Column
    @NotNull
    private boolean deleted;
    @Column
    @NotNull
    private String image;
    @OneToMany(mappedBy = "game")
    private List<Review> reviews;
    @OneToMany(mappedBy = "videoGame")
    private List<ItemsForInventory> inventoryItems;
    @OneToMany(mappedBy = "videoGame")
    private List<GameQuantity> gameQuantities;
    @ManyToMany
    @JoinTable(
            name = "game_discount",
            joinColumns = @JoinColumn(name = "game_id"),
            inverseJoinColumns = @JoinColumn(name = "discount_id")
    )
    private List<Discount> discounts;

    public double calculateAverageRating() {
        List<Review> reviews = this.reviews;
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }

        double sum = 0.0;
        for (Review review : reviews) {
            sum += review.getRating();
        }

        return sum / reviews.size();
    }


}
