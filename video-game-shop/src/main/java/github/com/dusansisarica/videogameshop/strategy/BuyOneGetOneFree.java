package github.com.dusansisarica.videogameshop.strategy;

import github.com.dusansisarica.videogameshop.dto.PriceDiscountDto;
import github.com.dusansisarica.videogameshop.dto.PriceDto;
import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.enums.ActionType;
import github.com.dusansisarica.videogameshop.mapper.PriceDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.VideoGameDtoMapper;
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

@Getter
@Setter
@Component
public class BuyOneGetOneFree implements DiscountStrategy {

    private final PriceService priceService;
    @Autowired
    private VideoGameService videoGameService;
    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private VideoGameDtoMapper videoGameDtoMapper;
    @Autowired
    private PriceDtoMapper priceDtoMapper;


    @Autowired
    public BuyOneGetOneFree(PriceService priceService){
        this.priceService = priceService;
    }
    @Override
    public PriceDiscountDto calculatePriceWithDiscount(PriceDiscountDto priceDiscountDto, float totalPrice) {
//        int counter = 0;
//        if (priceDiscountDto.flagBuyOneGetOneFree){
//            return priceDiscountDto;
//        }
//        for (VideoGameDto game : priceDiscountDto.games){
//            if (game.getDiscounts().size() > 0) {
////            Discount discount = videoGameService.getActiveDiscountsModel(videoGameService.findByIdModel(game.getID())).stream().findFirst().orElse(null);
//                Discount discount = discountRepository.findById(game.getDiscounts().stream().findFirst().orElse(null).getId()).orElse(null);
//                //PROVERITI DA NIJE SLUCAJNO NULL
//                if (discount != null && discount.getActionType() == ActionType.BUY_ONE_GET_ONE_FREE) {
//                    counter++;
//                }
//            }
//        }
//        if (counter >= 2) {
//            priceDiscountDto.flagBuyOneGetOneFree = true;
//            priceDiscountDto.totalPrice = calculateDiscount(priceDiscountDto.games, 0);
//            return priceDiscountDto;
//        }
//        return priceDiscountDto;
        return null;
    }

    @Override
    public PriceDiscountDto calculatePriceForMapEntry(List<VideoGameDto> games) {
        float totalPrice = 0;
        //SLUCAJ 1 : NEMA DOVOLJNO IGARA ZA POPUST
        if (games.size() < 3) {
            for (VideoGameDto game : games) {
                totalPrice += game.price.price;
            }
            return new PriceDiscountDto();
        }

        int freeGamesCnt = games.size() / 3;

        return calculateDiscount(games, freeGamesCnt);
    }

    public PriceDiscountDto calculateDiscount(List<VideoGameDto> games, int freeGamesCnt) {
        //VideoGameDto cheapestGame = findCheapestGame(games);
        PriceDiscountDto priceDiscountDto = new PriceDiscountDto();
        List<VideoGameDto> discountedGames = new ArrayList<>();
        for (int i = 0; i < games.size(); i++) {
            Integer gameId = games.get(i).ID;
            VideoGameDto game = videoGameDtoMapper.fromModeltoDTO(videoGameService.findByIdModel(gameId));
            game.price = priceDtoMapper.fromModeltoDto(priceService.getActivePrice(gameId));
            discountedGames.add(game);
        }
        for (int i = 0; i < freeGamesCnt; i++) {
            discountedGames = changePriceDiscount(discountedGames, findCheapestGame(discountedGames));
        }
//        List<VideoGameDto> discountedGames = changePriceDiscount(games, findCheapestGame(games));
        for (VideoGameDto game : discountedGames){
            System.out.println("--------------------------IGRA---------------------" + game.getTitle());
            System.out.println(priceService.getActivePrice(game.getID()).getPrice());
            System.out.println("---------------------------------------------------");
        }
        priceDiscountDto.setGamesList(discountedGames);
        float totalPrice = sumPrices(discountedGames);
        priceDiscountDto.setTotalPrice(totalPrice);
        //float price = (float)priceService.getActivePrice(cheapestGame.getID()).getPrice();
        return priceDiscountDto;
    }

    public int findCheapestGame(List<VideoGameDto> games){
        VideoGameDto cheapestGame = null;
        int index = 0;
        for (VideoGameDto game : games){
//            Discount discount = videoGameService.getActiveDiscountsModel(videoGameService.findByIdModel(game.getID())).stream().findFirst().orElse(null);
            Discount discount = discountRepository.findById(game.getDiscounts().stream().findFirst().orElse(null).getId()).orElse(null);
                if (discount != null && discount.getActionType()== ActionType.BUY_ONE_GET_ONE_FREE && game.price.price > 0){
                    if (cheapestGame == null || priceService.getActivePrice(game.getID()).getPrice() < priceService.getActivePrice(cheapestGame.getID()).getPrice()){
                        cheapestGame = game;
                    }
                }
                index++;
        }

        return games.indexOf(cheapestGame);
    }

    public List<VideoGameDto> changePriceDiscount(List<VideoGameDto> games, int index){
//        List<VideoGameDto> discountedGames = games;
//        for (VideoGameDto game : games){
//            if (game.equals(cheapestGame)){
//                priceService.changeActivePrice(game.getID(), 0.0f);
//            }
//            discountedGames.add(game);
//        }

        List<VideoGameDto> discountedGames = new ArrayList<>();
        for (VideoGameDto g : games) {
            VideoGameDto copy = new VideoGameDto(g);
            discountedGames.add(copy);
        }

        VideoGameDto game = discountedGames.get(index);
        game.price.setPrice(0.0f);
//        PriceDto price = new PriceDto();
//        price.setPrice(0.0f);
//        game.setPrice(price);
        return discountedGames;
    }

    public float sumPrices(List<VideoGameDto> games) {
        float totalPrice = 0.0f;
        for(VideoGameDto game : games) {
            totalPrice += game.price.price;
        }
        return totalPrice;
    }
}
