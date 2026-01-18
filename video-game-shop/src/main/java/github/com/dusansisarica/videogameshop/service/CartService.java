package github.com.dusansisarica.videogameshop.service;

import github.com.dusansisarica.videogameshop.dto.*;
import github.com.dusansisarica.videogameshop.enums.CartItemStatus;
import github.com.dusansisarica.videogameshop.mapper.CartDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.CartItemDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.PriceDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.VideoGameDtoMapper;
import github.com.dusansisarica.videogameshop.model.*;
import github.com.dusansisarica.videogameshop.repository.CartItemRepository;
import github.com.dusansisarica.videogameshop.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.swing.plaf.ViewportUI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class CartService {
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private PriceService priceService;

    @Autowired
    private CartDtoMapper cartDtoMapper;
    @Autowired
    private CartItemDtoMapper cartItemDtoMapper;
    @Autowired
    private VideoGameDtoMapper videoGameDtoMapper;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private VideoGameService videoGameService;
    @Autowired
    private LoyaltyPointsService loyaltyPointsService;
    @Autowired
    private PriceDtoMapper priceDtoMapper;

    public CartDto addItem(CartItemDto cartItemDto, String email) {
        if (cartItemDto.quantity <= 0){
            throw new IllegalArgumentException("Količina mora biti veća od 0");
        }
        Cart userCart = userService.findByEmail(email).getCart();
        if (userCart == null) {
            userCart = new Cart();
            userCart.setUser(userService.findByEmail(email));
        }
        List<CartItem> items = userCart.getCartItems();
        if (items == null) {
            items = new ArrayList<>();
        }
        List<CartItem> userItems = replaceObject(items, cartItemDto, userCart);
        userCart.setCartItems(userItems);
        cartRepository.save(userCart);
        return CartDtoMapper.fromModeltoDTO(cartRepository.findByUserEmail(email));
    }

    public List<CartItem> setCart(List<CartItem> items, Cart cart) {
        List<CartItem> retVal = items;
        for (CartItem cartItem : retVal) {
            cartItem.setCart(cart);
        }
        return retVal;
    }

    public CartDto getCartDto(String email) {
        Cart userCart = cartRepository.findByUserEmail(email);
        if (userCart != null) {
            List<VideoGameDto> games = new ArrayList<>();
            PriceDiscountDto priceDiscountDto = new PriceDiscountDto();
            for (CartItem item : userCart.getCartItems()) {
                for (int i = 0; i < item.getQuantity(); i++) {
                    VideoGameDto dto = videoGameDtoMapper.fromModeltoDTO(item.getGame());
                    Price price = priceService.getActivePrice(item.getGame().getID());
                    PriceDto priceDto = priceDtoMapper.fromModeltoDto(price);
                    dto.setPrice(priceDto);
                    System.out.println("Mapped DTO: {}" + dto);
                    games.add(dto);
                }
            }
            System.out.println("Games size before set: {}"+ games.size());
            priceDiscountDto.setGames(new ArrayList<>(games));
            // test(); //
            System.out.println("Games size after set: {}" + priceDiscountDto.getGames().size());
            System.out.println("Games content: {}" + priceDiscountDto.getGames());
            //OVDE MOZDA VRACATI IZMENJENU LISTU GAMES SA POPUSTIMA KOJI SU PRIMENJENI I CENOM IZMENJENOM, ILI PRICEDISCOUNTDTO OBJ
            PriceDiscountDto priceDiscountDto1 = priceService.calculateTotalPrice(priceDiscountDto);
            userCart.setTotalPrice(priceDiscountDto1.getTotalPrice());
            CartDto cartDto = CartDtoMapper.fromModeltoDTO(cartRepository.findByUserEmail(email));
            cartDto.setCartItems(createCartItemsFromGames(priceDiscountDto1.games));
            int userId = userService.findByEmail(email).getID();
            cartDto.setUserTier(loyaltyPointsService.findByUserId(userId).tier);

            return cartDto;
        }
        return new CartDto();
    }


    public List<CartItemDto> createCartItemsFromGames(List<VideoGameDto> videoGames) {
        Map<String, Integer> gameCountMap = new HashMap<>();

        for (VideoGameDto game : videoGames) {
            String key = game.ID + ":" + game.price.price;
            gameCountMap.put(key, gameCountMap.getOrDefault(key, 0) + 1);
        }

        List<CartItemDto> cartItems = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : gameCountMap.entrySet()) {
            String[] parts = entry.getKey().split(":");
            Integer gameId = Integer.valueOf(parts[0]);
            double price = Double.valueOf(parts[1]);

//            VideoGameDto game = videoGameDtoMapper.fromModeltoDTO(videoGameService.findByIdModel(gameId));
            VideoGameDto game = videoGames.stream()
                    .filter(g -> g.ID.equals(gameId) && g.price.price == price)
                    .findFirst()
                    .orElse(null);
            if (game != null) {
                int quantity = entry.getValue();
                CartItemDto cartItem = new CartItemDto(game, quantity);
                cartItems.add(cartItem);
            }
        }

        return cartItems;
    }

 
    public Cart getCart(String email) {
        return cartRepository.findByUserEmail(email);
    }


    private List<CartItem> replaceObject(List<CartItem> items, CartItemDto item, Cart cart) {
        List<CartItem> retVal = items;
        int index = 0;
        boolean flag = false;
        for (CartItem ci : items) {
            if (ci.getGame().getID() == item.game.ID) {
                CartItem newItem = CartItemDtoMapper.fromDTOtoModel(item);
                newItem.setCart(cart);
                newItem.setStatus(CartItemStatus.IN_CART);
                newItem.setGame(ci.getGame());
                retVal.set(index, newItem);
                cartItemRepository.delete(ci);
                flag = true;
            }
            index++;
        }
        if (!flag) {
            CartItem newItem = CartItemDtoMapper.fromDTOtoModel(item);
            newItem.setCart(cart);
            newItem.setStatus(CartItemStatus.IN_CART);
            newItem.setGame(videoGameService.findByIdModel(newItem.getGame().getID()));
            retVal.add(newItem);
        }

        return retVal;
    }

    public CartDto removeItem(Integer id, String email) {
//        CartDto cart = getCartDto(email);
        Cart cart = getCart(email);
        List<CartItem> items = cartItemRepository.findAllByCartID(cart.getID());
        for (CartItem item : items) {
            if (item.getGame().getID() == id) {
                cart.getCartItems().remove(item);
                cartItemRepository.delete(item);
            }
        }
//        cart.setCartItems(items);
        cartRepository.save(cart);
        return getCartDto(email);
    }

    public void emptyUserCart(String email) {
        Cart userCart = getCart(email);
        userCart.getCartItems().clear();
        cartRepository.save(userCart);
    }
}
