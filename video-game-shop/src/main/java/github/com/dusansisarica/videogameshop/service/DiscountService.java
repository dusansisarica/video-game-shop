package github.com.dusansisarica.videogameshop.service;

import github.com.dusansisarica.videogameshop.dto.DiscountDto;
import github.com.dusansisarica.videogameshop.dto.GroupActionDto;
import github.com.dusansisarica.videogameshop.dto.PriceDto;
import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.enums.Genre;
import github.com.dusansisarica.videogameshop.enums.Platform;
import github.com.dusansisarica.videogameshop.mapper.ActionDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.VideoGameDtoMapper;
import github.com.dusansisarica.videogameshop.model.Discount;
import github.com.dusansisarica.videogameshop.model.Price;
import github.com.dusansisarica.videogameshop.model.User;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import github.com.dusansisarica.videogameshop.repository.DiscountRepository;
import github.com.dusansisarica.videogameshop.repository.UserRepository;
import github.com.dusansisarica.videogameshop.repository.VideoGameRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DiscountService {
    @Autowired
    private VideoGameService videoGameService;
    @Autowired
    private PriceService priceService;
    @Autowired
    private ActionDtoMapper actionDtoMapper;
    @Autowired
    private DiscountRepository discountRepository;
    @Autowired
    private VideoGameRepository videoGameRepository;
    @Autowired
    private VideoGameDtoMapper videoGameDtoMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EmailService emailService;

    public DiscountDto addDiscount(Integer id, DiscountDto discountDto){
        if (discountDto.discountValue < 0) {
            throw new IllegalArgumentException("Vrednost popusta mora biti veći od 0");
        }

        VideoGame game = videoGameService.findByIdModel(id);
        List<Discount> gameDiscounts = game.getDiscounts();
        if (gameDiscounts == null) {
            game.setDiscounts(new ArrayList<>());
        }
        Discount discount = discountRepository.findById(discountDto.id).orElse(null);
        if (discount != null) {
            gameDiscounts.add(discount);
            game.setDiscounts(gameDiscounts);
            videoGameService.saveModel(game);
        }
        return discountDto;
    }

    public Discount saveDiscount(DiscountDto discountDto){
        Discount discount = new Discount();
        discount.setName(discountDto.getName());
        discount.setDiscountValue(discountDto.getDiscountValue());
        discount.setActionType(discountDto.getActionType());
        discount.setStartDate(discountDto.getStartDate());
        discount.setEndDate(discountDto.getEndDate());
        return discountRepository.save(discount);
    }

    public void setDiscountForGames(Integer id, Discount discount){
        VideoGame game = videoGameService.findByIdModel(id);
        List<Discount> discounts = game.getDiscounts();
        discounts.add(discount);
        game.setDiscounts(discounts);
        videoGameService.saveModel(game);

    }

    public void setGroupActionDiscount(GroupActionDto groupActionDto) throws MessagingException {
        Discount discount = new Discount();
        if (groupActionDto.getDiscountDto() != null) {
            discount = saveDiscount(groupActionDto.getDiscountDto());
        }
        if (!groupActionDto.getGenres().isEmpty()) {
            setActionForGenres(groupActionDto, discount);
        }
        else if (!groupActionDto.getPlatforms().isEmpty()) {
            setActionForPlatforms(groupActionDto, discount);
        }
        else if (!groupActionDto.getGameIds().isEmpty()) {
            for (Integer vg : groupActionDto.getGameIds()) {
                setDiscountForGames(vg, discount);
            }
            setDiscountForGamesAll(groupActionDto, discount);
        }
    }

    private void setDiscountForGamesAll(GroupActionDto groupActionDto, Discount discount) throws MessagingException {
        List<VideoGame> videoGames = new ArrayList<>();
        for (Integer vg : groupActionDto.getGameIds()) {
            videoGames.add(videoGameService.findByIdModel(vg));
        }

        sendEmail(videoGames, discount);
    }

    public void setActionForGenres(GroupActionDto groupActionDto, Discount discount) throws MessagingException {
        List<String> genres = groupActionDto.getGenres();
        Set<Genre> genreEnums = genres != null ? genres.stream()
                .map(Genre::valueOf)
                .collect(Collectors.toSet()) : null;

        List<VideoGame> videoGames = videoGameRepository.findByGenresIn(genreEnums);
        for (VideoGame videoGame : videoGames) {
            setDiscountForGames(videoGame.getID(), discount);
        }

        sendEmail(videoGames, discount);

    }

    public void sendEmail(List<VideoGame> videoGames, Discount discount) throws MessagingException {

        Map<Integer, VideoGame> gameMap = videoGames.stream()
                .collect(Collectors.toMap(g -> g.getID(), g -> g));

        List<User> users = userRepository.findAllByDeletedFalse();
        for (User user : users) {
            List<VideoGame> discountedGames = new ArrayList<>();

            for (VideoGame game : user.getWishList()) {
                if (gameMap.containsKey(game.getID())) {
                    discountedGames.add(game);
                }
            }

            if (!discountedGames.isEmpty()) {
                emailService.sendEmail(user, discountedGames, discount);
            }

        }

    }

    public void setActionForPlatforms(GroupActionDto groupActionDto, Discount discount) throws MessagingException {
        List<String> platforms = groupActionDto.getPlatforms();
        Set<Platform> platformsEnums = platforms != null ? platforms.stream()
                .map(Platform::valueOf)
                .collect(Collectors.toSet()) : null;

        List<VideoGame> videoGames = videoGameRepository.findByPlatformsIn(platformsEnums);
        for (VideoGame videoGame : videoGames) {
            setDiscountForGames(videoGame.getID(), discount);
        }

        sendEmail(videoGames, discount);
    }

    public List<DiscountDto> getActiveDiscounts(){
        List<Discount> discounts = discountRepository.findByDateRange(LocalDate.now());
        List<DiscountDto> discountDtos = new ArrayList<>();
        for (Discount d : discounts) {
            discountDtos.add(actionDtoMapper.fromModeltoDtoDiscount(d));
        }
        return discountDtos;
    }

    public List<VideoGameDto> findGamesByDiscountId(Integer id) {
        return videoGameDtoMapper.fromModeltoDTOList(discountRepository.findGamesByDiscountId(id));
    }
}
