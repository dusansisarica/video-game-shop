package github.com.dusansisarica.videogameshop.repository;

import github.com.dusansisarica.videogameshop.dto.GenrePlatformSalesDto;
import github.com.dusansisarica.videogameshop.enums.OrderStatus;
import github.com.dusansisarica.videogameshop.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import github.com.dusansisarica.videogameshop.dto.GameSalesDto;
import org.springframework.data.repository.query.Param;


import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findAllByUserID(Integer id);

    @Query("SELECT new github.com.dusansisarica.videogameshop.dto.GameSalesDto(p.cartItem.game.title, SUM(p.cartItem.quantity)) " +
            "FROM PurchasedItem p " +
            "GROUP BY p.cartItem.game.title " +
            "ORDER BY SUM(p.cartItem.quantity) DESC")
    List<GameSalesDto> getTotalSalesPerGame();

    @Query("SELECT new github.com.dusansisarica.videogameshop.dto.GenrePlatformSalesDto(g, SUM(p.cartItem.quantity)) " +
            "FROM PurchasedItem p JOIN p.cartItem.game vg JOIN vg.genres g " +
            "GROUP BY g " +
            "ORDER BY SUM(p.cartItem.quantity) DESC")
    List<GenrePlatformSalesDto> getTopGenres();

    @Query("SELECT new github.com.dusansisarica.videogameshop.dto.GenrePlatformSalesDto(pl, SUM(p.cartItem.quantity)) " +
            "FROM PurchasedItem p JOIN p.cartItem.game vg JOIN vg.platforms pl " +
            "GROUP BY pl " +
            "ORDER BY SUM(p.cartItem.quantity) DESC")
    List<GenrePlatformSalesDto> getTopPlatforms();



    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :from AND :to")
    List<Order> findAllBetweenDates(@Param("from") Date from, @Param("to") Date to);

    List<Order> findAllByOrderStatus(OrderStatus orderStatus);

    Page<Order> findByOrderStatus(OrderStatus status, Pageable pageable);

}
