package github.com.dusansisarica.videogameshop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import github.com.dusansisarica.videogameshop.enums.Genre;
import github.com.dusansisarica.videogameshop.enums.Platform;
import github.com.dusansisarica.videogameshop.model.Price;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VideoGameDto {
    public Integer ID;
    public String title;
    public String description;
    public PriceDto price;
    public PriceDto noDiscountPrice;
    //@JsonFormat(shape= JsonFormat.Shape.STRING, pattern="EEE MMM dd")
    public LocalDateTime release_date;
    public Set<Platform> platforms = new HashSet<>();
    public Set<Genre> genres = new HashSet<>();
    public String image;
    public double rating;
    public boolean deleted;
    public List<DiscountDto> discounts = new ArrayList<>();

//    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (o == null || getClass() != o.getClass()) return false;
//        VideoGameDto that = (VideoGameDto) o;
//        return Objects.equals(title, that.title) &&
//                Objects.equals(price.price, that.price.price);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(title, price.price);
//    }

    public VideoGameDto(VideoGameDto other) {
        this.ID = other.ID;
        this.title = other.title;
        this.description = other.description;

        this.price = (other.price != null) ? new PriceDto(other.price) : null;

        this.release_date = other.release_date;

        this.platforms = (other.platforms != null) ? new HashSet<>(other.platforms) : null;
        this.genres = (other.genres != null) ? new HashSet<>(other.genres) : null;

        this.image = other.image;
        this.rating = other.rating;
        this.deleted = other.deleted;

        if (other.discounts != null) {
            this.discounts = new ArrayList<>();
            for (DiscountDto d : other.discounts) {
                this.discounts.add(new DiscountDto(d));
            }
        } else {
            this.discounts = null;
        }
    }

}
