package github.com.dusansisarica.videogameshop.service;

import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.dto.WishListDto;
import github.com.dusansisarica.videogameshop.dto.WishListProductsDto;
import github.com.dusansisarica.videogameshop.mapper.WishListDtoMapper;
import github.com.dusansisarica.videogameshop.model.User;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import github.com.dusansisarica.videogameshop.model.WishList;
import github.com.dusansisarica.videogameshop.repository.WishListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class WishListService {
    @Autowired
    private WishListRepository wishListRepository;
    @Autowired
    private WishListDtoMapper wishListDtoMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private VideoGameService videoGameService;

    private Integer getUserId(String email) {
        return userService.findByEmail(email).getID();
    }

    public WishListDto save(WishListDto dto, String email) {
        dto.userId = getUserId(email);
        User user = userService.findByEmail(email);
        if (user.getWishList() == null) {
            user.setWishList(new ArrayList<>());
        }
        List<VideoGame> wishList = user.getWishList();
        wishList.add(videoGameService.findByIdModel(dto.getProductId()));
        user.setWishList(wishList);
        userService.saveUser(user);
        return dto;
    }

    public List<WishListProductsDto> getAllForUser(String email) {
        List<VideoGame> wishListProducts = userService.findByEmail(email).getWishList();
        List<WishListProductsDto> products = new ArrayList<>();
        for (VideoGame vg : wishListProducts) {
            WishListProductsDto wishListProduct = new WishListProductsDto();
            wishListProduct.setId(vg.getID());
            wishListProduct.setProduct(videoGameService.findById(vg.getID()));
            products.add(wishListProduct);
        }
        return products;
    }

    public List<WishListDto> deleteById(Integer id, String email) {
        User user = userService.findByEmail(email);
        List<VideoGame> wishList = user.getWishList();
        wishList.removeIf(vg -> Objects.equals(vg.getID(), id));
        user.setWishList(wishList);
        userService.saveUser(user);
        return WishListDtoMapper.fromModeltoDTOList(wishList, user.getID());

    }

}
