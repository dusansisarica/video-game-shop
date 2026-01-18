package github.com.dusansisarica.videogameshop.strategy;

import github.com.dusansisarica.videogameshop.dto.DiscountDto;
import github.com.dusansisarica.videogameshop.dto.PriceDiscountDto;
import github.com.dusansisarica.videogameshop.dto.PriceDto;
import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.enums.ActionType;
import github.com.dusansisarica.videogameshop.mapper.PriceDtoMapper;
import github.com.dusansisarica.videogameshop.model.Discount;
import github.com.dusansisarica.videogameshop.repository.DiscountRepository;
import github.com.dusansisarica.videogameshop.service.PriceService;
import github.com.dusansisarica.videogameshop.service.VideoGameService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Getter
@Setter
public class PercentageDiscount implements DiscountStrategy {
    @Autowired
    private PriceService priceService;
    @Autowired
    private PriceDtoMapper priceDtoMapper;
    @Autowired
    private VideoGameService videoGameService;
    @Autowired
    private DiscountRepository discountRepository;

    @Override
    public PriceDiscountDto calculatePriceWithDiscount(PriceDiscountDto priceDiscountDto, float totalPrice) {
        if (priceDiscountDto.flagPercentageDiscount){
            return priceDiscountDto;
        }
        List<VideoGameDto> games = priceDiscountDto.games;
        for (VideoGameDto game : priceDiscountDto.games){
            if (game.getDiscounts().size() > 0) {
                //PROVERITI DA NIJE SLUCAJNO NULL
//            Discount discount = videoGameService.getActiveDiscountsModel(videoGameService.findByIdModel(game.getID())).stream().findFirst().orElse(null);
                Discount discount = discountRepository.findById(game.getDiscounts().stream().findFirst().get().getId()).orElse(null);
                if (discount != null && discount.getActionType() == ActionType.PERCENTAGE_DISCOUNT) {
                    games = calculateDiscount(games, games.indexOf(game), discount);
                }
            }
        }
        priceDiscountDto.flagPercentageDiscount = true;
        priceDiscountDto.setGames(games);
        priceDiscountDto.setTotalPrice(sumPrices(priceDiscountDto.games));
        return priceDiscountDto;
    }

    @Override
    public PriceDiscountDto calculatePriceForMapEntry(List<VideoGameDto> games){
        //TO-DO: MOZDA IZMENITI CENU SVAKE IGRE I TAKVU LISTU VRATITI
        PriceDiscountDto priceDiscountDto = new PriceDiscountDto();
        List<VideoGameDto> gamesDiscount = new ArrayList<>();
        float totalPrice = 0;
        for (VideoGameDto game : games){
            PriceDto price = priceDtoMapper.fromModeltoDto(priceService.getActivePrice(game.getID()));
            DiscountDto discount = game.discounts.stream().findFirst().orElse(null);
            price.price = Math.round((price.price - price.price * (discount.getDiscountValue()/100)) * 100.0) / 100.0;
            totalPrice += price.price;
            VideoGameDto gameDto = game;
            gameDto.setPrice(price);

            gamesDiscount.add(gameDto);
        }
        priceDiscountDto.games = gamesDiscount;
        priceDiscountDto.setTotalPrice(totalPrice);
        return priceDiscountDto;
    }

    private List<VideoGameDto> calculateDiscount(List<VideoGameDto> games, int index, Discount discount) {
        List<VideoGameDto> discountedGames = games;
        VideoGameDto game = discountedGames.get(index);
        PriceDto price = priceDtoMapper.fromModeltoDto(priceService.getActivePrice(game.getID()));
        price.setPrice(Math.round((price.price - price.price * (discount.getDiscountValue()/100)) * 100.0) / 100.0);
        game.setPrice(price);
        return discountedGames;
    }

    public float sumPrices(List<VideoGameDto> games) {
        float totalPrice = 0.0f;
        for(VideoGameDto game : games) {
            totalPrice += game.price.price;
        }
        return totalPrice;
    }


//    private double percentage;
//
//    public PercentageDiscount(double percentage1){
//        this.percentage = percentage1;
//    }

//    @Override
//    public float applyDiscount(List<VideoGame> game) {
////        float totalPrice = game.getPrice
//        return 0;
//    }
}
