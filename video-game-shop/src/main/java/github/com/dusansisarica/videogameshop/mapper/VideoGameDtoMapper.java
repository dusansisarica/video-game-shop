package github.com.dusansisarica.videogameshop.mapper;

import github.com.dusansisarica.videogameshop.dto.DiscountDto;
import github.com.dusansisarica.videogameshop.dto.UserDto;
import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.model.Discount;
import github.com.dusansisarica.videogameshop.model.User;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import github.com.dusansisarica.videogameshop.service.PriceService;
import github.com.dusansisarica.videogameshop.service.VideoGameService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class VideoGameDtoMapper {
    private static ModelMapper modelMapper;
    private static PriceService priceService;
    private static ActionDtoMapper actionDtoMapper;



    @Autowired
    public VideoGameDtoMapper(ModelMapper modelMapper, PriceService priceService, ActionDtoMapper actionDtoMapper) {
        VideoGameDtoMapper.modelMapper = modelMapper;
        VideoGameDtoMapper.priceService = priceService;
        VideoGameDtoMapper.actionDtoMapper = actionDtoMapper;
    }

    public static VideoGame fromDTOtoModel(VideoGameDto dto) {
        return modelMapper.map(dto, VideoGame.class);
    }

    public static VideoGameDto fromModeltoDTO(VideoGame model) {
        return new VideoGameDto(model.getID(),
                model.getTitle(),
                model.getDescription(),
                priceService.calculatePriceForGame(model),
                priceService.getActivePriceDto(model.getID()),
                model.getRelease_date(),
                model.getPlatforms(),
                model.getGenres(),
                model.getImage(),
                model.calculateAverageRating(),
                model.isDeleted(),
                getActiveDiscount(model));
    }

    public static VideoGameDto copyDto(VideoGameDto model) {
        return new VideoGameDto(model.getID(),
                model.getTitle(),
                model.getDescription(),
                model.price,
                model.noDiscountPrice,
                model.getRelease_date(),
                model.getPlatforms(),
                model.getGenres(),
                model.getImage(),
                model.rating,
                model.isDeleted(),
                model.discounts);
    }


//    public static VideoGameDto fromModeltoDTO(VideoGame model) {
//        VideoGameDto dto = new VideoGameDto();
//        dto.setID(model.getID());
//        dto.setTitle(model.getTitle());
//        dto.setDescription(model.getDescription());
//        dto.setPrice(priceService.calculatePriceForGame(model));
//        dto.setRelease_date(model.getRelease_date());
//        dto.setPlatforms(model.getPlatforms() != null ? new HashSet<>(model.getPlatforms()) : new HashSet<>());
//        dto.setGenres(model.getGenres() != null ? new HashSet<>(model.getGenres()) : new HashSet<>());
//        dto.setImage(model.getImage());
//        dto.setRating(model.calculateAverageRating());
//        dto.setDeleted(model.isDeleted());
//
//        // popusti: ako ih nema, lista ostaje prazna
//        if (model.getDiscounts() != null) {
//            List<DiscountDto> discounts = model.getDiscounts().stream()
//                    .map(d -> new DiscountDto(d)) // nova instanca
//                    .collect(Collectors.toList());
//            dto.setDiscounts(discounts);
//        }
//
//        return dto;
//    }


    public static List<VideoGameDto> fromModeltoDTOList(List<VideoGame> modelList) {
        List<VideoGameDto> dto = new ArrayList<>();
        for (VideoGame game : modelList) {
            dto.add(fromModeltoDTO(game));
        }
        return dto;
    }


    public static List<DiscountDto> getActiveDiscount(VideoGame model) {
        List<DiscountDto> discounts = new ArrayList<>();
        List<Discount> discountList = model.getDiscounts();

        if (discountList != null) {
            for (Discount discount : discountList) {
                if ((discount.getStartDate().isBefore(LocalDate.now()) || discount.getStartDate().isEqual(LocalDate.now()))
                        && (discount.getEndDate().isAfter(LocalDate.now()) || discount.getEndDate().isEqual(LocalDate.now()))) {
                    discounts.add(actionDtoMapper.fromModeltoDtoDiscount(discount));
                }
            }
        }
        return discounts; // može biti prazan, ali ne null
    }

//    public static List<DiscountDto> getActiveDiscount(VideoGame model) {
//        List<DiscountDto> discounts = new ArrayList<>();
//        List<Discount> discountList = model.getDiscounts();
//        for(Discount discount : discountList) {
//            if ((discount.getStartDate().isBefore(LocalDate.now()) || discount.getStartDate().isEqual(LocalDate.now())) && (discount.getEndDate().isAfter(LocalDate.now()) ||  discount.getEndDate().isEqual(LocalDate.now()))){
//                discounts.add(actionDtoMapper.fromModeltoDtoDiscount(discount));
//            }
//        }
//        return discounts;
//    }
}
