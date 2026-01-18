package github.com.dusansisarica.videogameshop.repository;

import github.com.dusansisarica.videogameshop.model.Discount;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DiscountRepository extends JpaRepository<Discount, Integer> {

    @Query("SELECT d FROM Discount d where d.startDate <= :today AND d.endDate >= :today")
    List<Discount> findByDateRange(@Param("today") LocalDate today);

    @Query("SELECT d.games FROM Discount d WHERE d.id = :discountId")
    List<VideoGame> findGamesByDiscountId(@Param("discountId") Integer discountId);

}
