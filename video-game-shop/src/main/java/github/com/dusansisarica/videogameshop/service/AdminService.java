package github.com.dusansisarica.videogameshop.service;

import github.com.dusansisarica.videogameshop.dto.GameSalesDto;
import github.com.dusansisarica.videogameshop.dto.GenrePlatformSalesDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {
    @Autowired
    private OrderService orderService;

    public List<GameSalesDto> getGameSales() {
        return orderService.getGameSales();
    }

    public List<GenrePlatformSalesDto> getTopGenres() {
        return orderService.getTopGenres();
    }

    public List<GenrePlatformSalesDto> getTopPlatforms() {
        return orderService.getTopPlatforms();
    }
}
