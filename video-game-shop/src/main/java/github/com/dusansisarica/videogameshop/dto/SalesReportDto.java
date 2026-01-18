package github.com.dusansisarica.videogameshop.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesReportDto {
    private String fromDate;
    private String toDate;
    private long totalOrders;
    private long totalSoldGames;
    private BigDecimal totalRevenue;
    private BigDecimal averageOrderValue;
    private List<GameSalesDto> topGames;
    private List<GenrePlatformSalesDto> salesByGenres;
    private List<GenrePlatformSalesDto> salesByPlatform;
}
