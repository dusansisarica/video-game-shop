package github.com.dusansisarica.videogameshop.mapper;

import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.dto.WishListDto;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import github.com.dusansisarica.videogameshop.model.WishList;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class WishListDtoMapper {
    private static ModelMapper modelMapper;

    @Autowired
    public WishListDtoMapper(ModelMapper modelMapper) {
        WishListDtoMapper.modelMapper = modelMapper;
    }

    public static WishList fromDTOtoModel(WishListDto dto) {
        return modelMapper.map(dto, WishList.class);
    }

    public static WishListDto fromModeltoDTO(WishList model) {
        return modelMapper.map(model, WishListDto.class);
    }

    public static List<WishListDto> fromModeltoDTOList(List<VideoGame> modelList, Integer id) {
        List<WishListDto> dto = new ArrayList<>();
        for (VideoGame game : modelList) {
            WishListDto wishList = new WishListDto();
            wishList.setProductId(game.getID());
            wishList.setUserId(id);
            dto.add(wishList);
        }
        return dto;
    }

}
