package github.com.dusansisarica.videogameshop.service;

import github.com.dusansisarica.videogameshop.dto.*;
import github.com.dusansisarica.videogameshop.enums.ActionType;
import github.com.dusansisarica.videogameshop.mapper.ActionDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.DiscountDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.PriceDtoMapper;
import github.com.dusansisarica.videogameshop.model.Discount;
import github.com.dusansisarica.videogameshop.model.Price;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import github.com.dusansisarica.videogameshop.repository.DiscountRepository;
import github.com.dusansisarica.videogameshop.repository.PriceRepository;
import github.com.dusansisarica.videogameshop.repository.VideoGameRepository;
import github.com.dusansisarica.videogameshop.strategy.DiscountFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PriceService {
    @Autowired
    private PriceRepository priceRepository;
    @Autowired
    private VideoGameRepository videoGameRepository;
    @Autowired
    private PriceDtoMapper priceDtoMapper;
    @Autowired
    @Lazy
    private DiscountFactory discountFactory;

    @Autowired
    private ActionDtoMapper discountDtoMapper;
    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private ActionDtoMapper actionDtoMapper;
//    @Autowired
//    private VideoGameDtoMapper videoGameDtoMapper;
//    @Autowired
//    private VideoGameService videoGameService;
//    @Autowired
//    private VideoGameDtoMapper videoGameDtoMapper;
//    @Autowired
//    private VideoGameService videoGameService;

    @Transactional
    public PriceDto makePrice(Integer gameId, PriceDto priceDto) {
        if (priceDto.price < 0) {
            throw new IllegalArgumentException("Cena mora biti veća od 0");
        }
        VideoGame game = videoGameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));

        Price priceList = new Price();
        priceList.setPrice(priceDto.price);
        priceList.setStartDate(priceDto.startDate);
        priceList.setEndDate(null);
        priceList.setGame(game);

//        if (priceDto.getAction() != null && !"NO_DISCOUNT".equals(priceDto.getAction().name)) {
//            Discount discount = discountDtoMapper.fromDTOtoModel(priceDto.getAction());
//            discount = discountRepository.save(discount);
//            priceList.setDiscount(discount);
//        }

//        addPrice(game, priceList);

        Optional<Price> currentPriceOpt = game.getPrice().stream()
                .filter(p -> p.getEndDate() == null)
                .findFirst();

        currentPriceOpt.ifPresent(currentPrice -> {
            currentPrice.setEndDate(priceList.getStartDate().minusDays(1));
            priceRepository.save(currentPrice);
        });


        Price savedPrice = priceRepository.save(priceList);
        return priceDtoMapper.fromModeltoDto(savedPrice);
    }

//    public void setGroupDiscount(GroupActionDto groupActionDto) {
//        DiscountDto discountDto = groupActionDto.getDiscountDto();
//        Discount discount = new Discount();
//        discount.setName(discountDto.getName());
//        discount.setActionType(discountDto.getActionType());
//        discount.setDiscountValue(discountDto.getDiscountValue());
//        discount.setStartDate(discount.getStartDate());
//        discount.setEndDate(discount.getEndDate());
//        for (Integer id : groupActionDto.getGameIds()){
//            VideoGame game = videoGameRepository.findById(gameId)
//                    .orElseThrow(() -> new RuntimeException("Game not found"));
//            Price price = game.getPrice();
//        }
//    }

    public Price getActivePrice(Integer gameId) {
        LocalDate today = LocalDate.now();
        return priceRepository.findByGameID(gameId).stream()
                .filter(p -> !p.getStartDate().isAfter(today))
                .filter(p -> p.getEndDate() == null || !p.getEndDate().isBefore(today))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No active price found for the given game."));
    }

    public PriceDto getActivePriceDto(Integer gameId) {
        return priceDtoMapper.fromModeltoDto(getActivePrice(gameId));
    }

//    public Price getActivePriceWithDiscount(Integer gameId) {
//        Price price = getActivePrice(gameId);
//        Discount discount = videoGameService.getActiveDiscountsModel(videoGameService.findByIdModel(gameId)).stream().findFirst().orElse(null);
//        if (discount != null) {
//            PriceDiscountDto priceDiscountDto = new PriceDiscountDto();
//            priceDiscountDto
//            price.setPrice(discountFactory.getDiscountStrategy(discount.getActionType()).calculatePriceWithDiscount());
//        }
//    }

    public void changeActivePrice(Integer gameId, float newPrice) {
        LocalDate today = LocalDate.now();
        priceRepository.findByGameIDAndStartDateBeforeAndEndDateAfter(gameId,today, today)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No active price found for the given game."))
                .setPrice(newPrice);
    }


    public PriceDiscountDto calculateTotalPrice(PriceDiscountDto priceDiscountDto){
        float totalPrice = 0.0f;
        for (VideoGameDto game : priceDiscountDto.games){
            totalPrice += getActivePrice(game.getID()).getPrice();
        }
        return calculateDiscountedPrice(priceDiscountDto, totalPrice);
    }

    public PriceDiscountDto calculateDiscountedPrice(PriceDiscountDto priceDiscountDto, float totalPrice){
        PriceDiscountDto newPriceDiscount = priceDiscountDto;
        newPriceDiscount.setTotalPrice(totalPrice);
        Map<Integer, List<Integer>> discountGroup = new HashMap<>();
        List<VideoGameDto> dtos = new ArrayList<>();
        for (VideoGameDto game : priceDiscountDto.games){
            //PROMENITI I URADITI LOGIKU STA AKO IIMA VISE AKTIVNIH POPUSTA
//            Discount discount = videoGameRepository.findActiveDiscountsForGame(game.ID, LocalDate.now()).stream().findFirst().orElse(null);
//            if (discount != null){
//                newPriceDiscount = discountFactory.getDiscountStrategy(discount.getActionType()).calculatePriceWithDiscount(newPriceDiscount, newPriceDiscount.totalPrice);
//            }
            List<Discount> discounts = videoGameRepository.findActiveDiscountsForGame(game.ID, LocalDate.now());
            if (discounts.isEmpty()){
                dtos.add(game);
            }
            else {
                for (Discount d : discounts) {
                    discountGroup.computeIfAbsent(d.getId(), k -> new ArrayList<>()).add(game.ID);
                }

            }
        }
        discountGroup = chooseDiscountForGame(discountGroup);
        for (Map.Entry<Integer, List<Integer>> entry : discountGroup.entrySet()) {
            if (entry.getKey() != -1){
                Discount discount = discountRepository.findById(entry.getKey()).get();
                List<Integer> gamesId = entry.getValue();
                for (Integer id : gamesId) {
                    VideoGameDto videoGameDto = newPriceDiscount.games.stream().filter(g -> g.getID().equals(id)).findFirst().get();
                    List<DiscountDto> discountDtos = new ArrayList<>();
                    discountDtos.add(discountDtoMapper.fromModeltoDtoDiscount(discount));
                    videoGameDto.setDiscounts(discountDtos);
                    dtos.add(videoGameDto);
                }
            }
            else {
                List<Integer> gamesId = entry.getValue();
                for (Integer id : gamesId) {
                    //Ovde dva puta uzme prvu umesto prvu, pa drugu, jer je isti id
                    VideoGameDto videoGameDto = newPriceDiscount.games.stream().filter(g -> g.getID().equals(id)).findFirst().get();
                    List<DiscountDto> discountDtos = new ArrayList<>();
                    videoGameDto.setDiscounts(discountDtos);
                    dtos.add(videoGameDto);
                }

            }
        }

        //Imam mapu <Popust, igre> -> Za svaki popust izracunati cenu igara i kasnije sve to sabrati ?
        //Filtrirati mapu da se samo izracuna popust
        Map<Integer, List<Integer>> filteredDiscounts = new HashMap<>();

        for (VideoGameDto game : dtos) {
            DiscountDto firstDiscount = game.getDiscounts().stream().findFirst().orElse(null);
            if (firstDiscount != null) {
                filteredDiscounts.computeIfAbsent(firstDiscount.id, k -> new ArrayList<>()).add(game.ID);
            }
            else {
                filteredDiscounts.computeIfAbsent(-1, k -> new ArrayList<>()).add(game.ID);
            }
        }

        float totalPriceTest = 0;
        PriceDiscountDto priceDiscountDtoTest = new PriceDiscountDto();
        List<VideoGameDto> gameDtoTest = new ArrayList<>();
        for (Map.Entry<Integer, List<Integer>> entry : filteredDiscounts.entrySet()) {
            Integer discountId = entry.getKey();
            List<VideoGameDto> games = new ArrayList<>();
            for (Integer gameId : entry.getValue()) {
                games.add(newPriceDiscount.games.stream().filter(g -> g.getID().equals(gameId)).findFirst().get());
            }
            if (discountId != -1){
                Discount discount = discountRepository.findById(discountId).stream().findFirst().orElse(null);
                priceDiscountDtoTest = discountFactory.getDiscountStrategy(discount.getActionType()).calculatePriceForMapEntry(games);
                totalPriceTest += priceDiscountDtoTest.getTotalPrice();
                List<DiscountDto> discountDtos = new ArrayList<>();
                discountDtos.add(actionDtoMapper.fromModeltoDtoDiscount(discount));
                List<VideoGameDto> gameDtos = new ArrayList<>();
                for (VideoGameDto game : priceDiscountDtoTest.games) {
                    VideoGameDto newGame = game;
                    newGame.setDiscounts(discountDtos);
                    gameDtos.add(newGame);
                }

                gameDtoTest.addAll(gameDtos);
            }
            else {
                for (VideoGameDto game : games) {
                    gameDtoTest.add(game);
                    totalPriceTest += game.price.price;
                }
            }

        }

        newPriceDiscount.setGames(gameDtoTest);

//        for (VideoGameDto game : priceDiscountDto.games) {
//            if (game.getDiscounts().size() > 0){
//                Discount discount = discountRepository.findById(game.getDiscounts().stream().findFirst().get().id).orElse(null);
//                newPriceDiscount = discountFactory.getDiscountStrategy(discount.getActionType()).calculatePriceWithDiscount(newPriceDiscount, newPriceDiscount.totalPrice);
//            }
//            else {
//                newPriceDiscount.totalPrice += game.price.price;
//            }
//        }


        newPriceDiscount.setTotalPrice(totalPriceTest);

        return newPriceDiscount;
    }

    private Map<Integer, List<Integer>> chooseDiscountForGame(Map<Integer, List<Integer>> discountGroup){
        Map<Integer, List<Integer>> newMap = new HashMap<>();
        for (Map.Entry<Integer, List<Integer>> entry : discountGroup.entrySet()) {
            newMap.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        for (Map.Entry<Integer, List<Integer>> entry : discountGroup.entrySet()) {
            Discount discount = discountRepository.findById(entry.getKey()).orElse(null);
            if (discount != null && discount.getActionType() == ActionType.BUY_ONE_GET_ONE_FREE && entry.getValue().size() >= 3) {
                for (Map.Entry<Integer, List<Integer>> newEntry : newMap.entrySet()){
                    if (!newEntry.getKey().equals(entry.getKey())) {
                        newEntry.getValue().removeAll(entry.getValue());
                    }
                }
            }
            else if (discount != null && discount.getActionType() == ActionType.BUY_ONE_GET_ONE_FREE && entry.getValue().size() < 3) {
//                newMap.remove(entry.getKey());
                for (Integer id : entry.getValue()) {
                    newMap.putIfAbsent(-1, new ArrayList<>());
                    newMap.get(-1).add(id);
                }
                newMap.remove(entry.getKey());
            }
        }

        Map<Integer, Integer> bestDiscount = new HashMap<>();
        for (Map.Entry<Integer, List<Integer>> entry : newMap.entrySet()) {
            Discount discount = discountRepository.findById(entry.getKey()).orElse(null);
            if (discount != null && discount.getActionType() == ActionType.PERCENTAGE_DISCOUNT){
                for (Integer id : entry.getValue()) {
                    Integer currentBestId = bestDiscount.get(id);
                    if (currentBestId == null){
                        bestDiscount.put(id, discount.getId());
                    }
                    else {
                        Integer currentId = bestDiscount.get(id);
                        Double currentProcentage = discountRepository.findById(currentId).orElse(null).getDiscountValue();
                        if (currentProcentage <= discount.getDiscountValue()){
                            bestDiscount.put(id, discount.getId());
                        }
                    }
                }
            }
        }

        for (Map.Entry<Integer, List<Integer>> entry : newMap.entrySet()) {
            if (discountRepository.findById(entry.getKey())
                    .map(d -> d.getActionType() == ActionType.PERCENTAGE_DISCOUNT)
                    .orElse(false)) {
                entry.getValue().removeIf(gameId -> !bestDiscount.get(gameId).equals(entry.getKey()));
            }
        }

        if (newMap.containsKey(-1)) {
            Set<Integer> allDiscountedGames = newMap.entrySet().stream()
                    .filter(e -> e.getKey() != -1)
                    .flatMap(e -> e.getValue().stream())
                    .collect(Collectors.toSet());

            newMap.get(-1).removeIf(allDiscountedGames::contains);

            // Ako -1 ostane prazan, izbriši ga skroz
            if (newMap.get(-1).isEmpty()) {
                newMap.remove(-1);
            }
        }


        return newMap;
    }

    public PriceDto calculatePriceForGame(VideoGame game){
        Price price = getActivePrice(game.getID());
        Discount discount = videoGameRepository.findActiveDiscountsForGame(game.getID(), LocalDate.now()).stream().findFirst().orElse(null);
        //if (price.getDiscount() != null && price.getDiscount().isDiscountActive() && price.getDiscount().getActionType() == ActionType.PERCENTAGE_DISCOUNT){
        if (discount != null && discount.isDiscountActive() && discount.getActionType() == ActionType.PERCENTAGE_DISCOUNT){
            double percentage = discount.getDiscountValue();
            PriceDto priceDto = priceDtoMapper.fromModeltoDto(price);
            priceDto.setPrice(Math.round((price.getPrice() -price.getPrice() * (percentage/100)) * 100.0) / 100.0);
            return priceDto;
        }
        else if (discount != null && !discount.isDiscountActive()){
            price.setDiscount(null);
            return priceDtoMapper.fromModeltoDto(price);
        }
        else {
            return priceDtoMapper.fromModeltoDto(price);
        }
    }

    public void addPrice(VideoGame game, Price newPrice) {
        // Proveriti da li nova cena preklapa sa postojećim
        for (Price existingPrice : game.getPrice()) {
            if (isOverlapping(existingPrice, newPrice)) {
                throw new IllegalArgumentException("Nova cena se preklapa sa postojećim cenama.");
            }
        }
        game.getPrice().add(newPrice);
    }

    private boolean isOverlapping(Price p1, Price p2) {
        return !(p1.getEndDate().isBefore(p2.getStartDate()) || p1.getStartDate().isAfter(p2.getEndDate()));
    }


}
