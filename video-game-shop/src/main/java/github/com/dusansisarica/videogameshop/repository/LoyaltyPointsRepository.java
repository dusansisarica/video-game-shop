package github.com.dusansisarica.videogameshop.repository;

import github.com.dusansisarica.videogameshop.model.LoyaltyPoints;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyPointsRepository extends JpaRepository<LoyaltyPoints, Integer> {
    LoyaltyPoints findByUserID(Integer userID);

}
