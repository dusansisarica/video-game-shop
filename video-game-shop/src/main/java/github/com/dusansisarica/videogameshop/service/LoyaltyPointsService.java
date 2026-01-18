package github.com.dusansisarica.videogameshop.service;

import github.com.dusansisarica.videogameshop.dto.LoyaltyPointsDto;
import github.com.dusansisarica.videogameshop.enums.Tier;
import github.com.dusansisarica.videogameshop.model.LoyaltyPoints;
import github.com.dusansisarica.videogameshop.model.User;
import github.com.dusansisarica.videogameshop.repository.LoyaltyPointsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoyaltyPointsService {
    @Autowired
    private LoyaltyPointsRepository loyaltyPointsRepository;

    public LoyaltyPointsDto findByUserId(int userId) {
        LoyaltyPoints loyaltyPoints = loyaltyPointsRepository.findByUserID(userId);
        return new LoyaltyPointsDto(loyaltyPoints.getPoints(), loyaltyPoints.getTier());
    }

    public LoyaltyPointsDto updatePoints(int userId, int points) {
        LoyaltyPoints loyaltyPoints = loyaltyPointsRepository.findByUserID(userId);
        loyaltyPoints.setPoints(loyaltyPoints.getPoints() + points);
        loyaltyPoints = editTier(loyaltyPoints);
        loyaltyPointsRepository.save(loyaltyPoints);
        return new LoyaltyPointsDto(loyaltyPoints.getPoints(), loyaltyPoints.getTier());
    }

    public LoyaltyPoints editTier(LoyaltyPoints loyaltyPoints) {
        if (loyaltyPoints.getPoints() > 800 && loyaltyPoints.getPoints() < 2000 && loyaltyPoints.getTier().equals(Tier.BRONZE)) {
            loyaltyPoints.setTier(Tier.SILVER);
        }
        else if (loyaltyPoints.getPoints() > 2000 && loyaltyPoints.getTier().equals(Tier.SILVER)) {
            loyaltyPoints.setTier(Tier.GOLD);
        }
        return loyaltyPoints;
    }

    public void saveLoyaltyPoints(User user) {
        LoyaltyPoints loyaltyPoints = new LoyaltyPoints();
        loyaltyPoints.setTier(Tier.BRONZE);
        loyaltyPoints.setPoints(0);
        loyaltyPoints.setUser(user);
        loyaltyPointsRepository.save(loyaltyPoints);
    }
}
