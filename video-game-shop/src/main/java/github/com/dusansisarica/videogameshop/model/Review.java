package github.com.dusansisarica.videogameshop.model;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @NotNull
    private User user;

    @ManyToOne
    @JoinColumn(name = "game_id")
    @NotNull
    private VideoGame game;

    @Column(nullable = false)
    private int rating;

    @Column(columnDefinition = "TEXT")
    @NotNull
    private String comment;

    @Column
    @NotNull
    private boolean approved;

    @Column
    @NotNull
    private boolean deleted;
    @Column
    @NotNull
    private boolean denied;
}
