package github.com.dusansisarica.videogameshop.service;

import com.itextpdf.text.DocumentException;
import github.com.dusansisarica.videogameshop.dto.*;
import github.com.dusansisarica.videogameshop.enums.CartItemStatus;
import github.com.dusansisarica.videogameshop.enums.Genre;
import github.com.dusansisarica.videogameshop.enums.OrderStatus;
import github.com.dusansisarica.videogameshop.enums.Tier;
import github.com.dusansisarica.videogameshop.mapper.CartItemDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.OrderDtoMapper;
import github.com.dusansisarica.videogameshop.mapper.VideoGameDtoMapper;
import github.com.dusansisarica.videogameshop.model.*;
import github.com.dusansisarica.videogameshop.repository.CartItemRepository;
import github.com.dusansisarica.videogameshop.repository.CentralInventoryRepository;
import github.com.dusansisarica.videogameshop.repository.OrderRepository;
import github.com.dusansisarica.videogameshop.strategy.DiscountFactory;
import github.com.dusansisarica.videogameshop.strategy.DiscountStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PurchasedItemService purchasedItemService;
    @Autowired
    private UserService userService;
    @Autowired
    private CartItemDtoMapper cartItemDtoMapper;
    @Autowired
    private CartService cartService;
    @Autowired
    private OrderDtoMapper orderDtoMapper;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private ItemsForInventoryService itemsForInventoryService;
    @Autowired
    private CentralInventoryService centralInventoryService;
    @Autowired
    private CentralInventoryRepository centralInventoryRepository;
    @Autowired
    private PdfService pdfService;
    @Autowired
    private LoyaltyPointsService loyaltyPointsService;
    @Autowired
    private PriceService priceService;
    @Autowired
    private VideoGameService videoGameService;
    @Autowired
    private VideoGameDtoMapper videoGameDtoMapper;


    public OrderDto makeOrder(String email) {
        Order order = new Order();
        User user = userService.findByEmail(email);
        order.setUser(user);
        order.setOrderDate(new Date());
        order.setOrderStatus(OrderStatus.PENDING);
        List<PurchasedItem> purchasedItems = new ArrayList<>();
        Cart userCart = cartService.getCart(email);
        float orderPrice = 0;

        PriceDiscountDto priceDiscountDto = new PriceDiscountDto();
        List<VideoGameDto> videoGameDtos = new ArrayList<>();
        for (CartItem ci : userCart.getCartItems()){
//            orderPrice += priceService.calculatePriceForGame(ci.getGame()).getPrice() * ci.getQuantity();
            for (int i=0; i<ci.getQuantity(); i++){
                videoGameDtos.add(videoGameDtoMapper.fromModeltoDTO(ci.getGame()));
            }
        }
        priceDiscountDto.setGames(videoGameDtos);
        priceDiscountDto = priceService.calculateTotalPrice(priceDiscountDto);
//        orderPrice = priceService.calculateTotalPrice(priceDiscountDto);
        orderPrice = priceDiscountDto.totalPrice;
        Tier tier = loyaltyPointsService.findByUserId(user.getID()).getTier();
        if (tier.equals(Tier.SILVER)) {
            orderPrice *= 0.95;
        }
        else if (tier.equals(Tier.GOLD)) {
            orderPrice *= 0.90;
        }
        order.setTotalPrice((double) orderPrice);

        for (CartItem cartItem : userCart.getCartItems()) {
            PurchasedItem purchasedItem = new PurchasedItem();
            purchasedItem.setOrder(order);
            purchasedItem.setCartItem(cartItem);
            cartItem.setStatus(CartItemStatus.PURCHASED);
            purchasedItems.add(purchasedItem);
            purchasedItemService.save(purchasedItem);
            cartItem.setCart(null);
            cartItemRepository.save(cartItem);
        }
        order.setPurchasedItems(purchasedItems);
        orderRepository.save(order);
        itemsForInventoryService.addItem(purchasedItems);
        return OrderDtoMapper.fromModeltoDTO(order);
    }

    public List<OrderDto> getUserOrders(String email, PaginationDto paginationDto) {
        return getAllWithPagination(orderDtoMapper.fromModeltoDTOList(orderRepository.findAllByUserID(userService.findByEmail(email).getID())), paginationDto);
    }

    public List<OrderDto> getAll(PaginationDto paginationDto) {
        List<CentralInventory> centralInventoryItems = centralInventoryRepository.findAll();
        List<Order> orders = orderRepository.findAll();
        List<OrderDto> retOrder = new ArrayList<>();

        for (Order order : orders){
            PriceDiscountDto priceDiscountDto = new PriceDiscountDto();
            List<VideoGameDto> videoGameDtos = new ArrayList<>();
            for (PurchasedItem item : order.getPurchasedItems()){
                for (int i=0; i<item.getCartItem().getQuantity(); i++){
                    videoGameDtos.add(videoGameDtoMapper.fromModeltoDTO(item.getCartItem().getGame()));
                }
            }

            priceDiscountDto.setGamesList(videoGameDtos);
            priceDiscountDto = priceService.calculateTotalPrice(priceDiscountDto);
            HashMap<String, Integer> gameQuantity = new HashMap<>();
            for (VideoGameDto game : priceDiscountDto.games) {
                String key = game.ID + ":" + game.price.price;
                gameQuantity.put(key, gameQuantity.getOrDefault(key, 0) + 1);
            }

            boolean flag = true;
            List<PurchasedItemDto> purchasedItems = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : gameQuantity.entrySet()) {
                String[] parts = entry.getKey().split(":");
                Integer gameId = Integer.valueOf(parts[0]);
                double price = Double.valueOf(parts[1]);
                Integer quantity = entry.getValue();
                PurchasedItemDto purchasedItem = new PurchasedItemDto();
                CartItemDto cartItemDto = new CartItemDto();
                cartItemDto.game = videoGameDtoMapper.fromModeltoDTO(videoGameService.findByIdModel(gameId));
                cartItemDto.game.price.price = price;
                cartItemDto.quantity = quantity;
                purchasedItem.setCartItem(cartItemDto);
                purchasedItems.add(purchasedItem);

                CentralInventory matchingItem = centralInventoryItems.stream()
                        .filter(item -> item.getGame().getID() == cartItemDto.game.getID())
                        .findFirst()
                        .orElse(null);

                if (matchingItem != null && matchingItem.getQuantity() >= quantity) {

                } else {
                    flag = false;
                }

            }

            LoyaltyPointsDto loyaltyPoints = loyaltyPointsService.findByUserId(order.getUser().getID());

            OrderDto dto = orderDtoMapper.fromModeltoDTO(order);
            dto.purchasedItems = purchasedItems;
            dto.getUser().loyaltyPoints = loyaltyPoints;
            dto.setCanBeShipped(flag);
            dto.totalPrice = order.getTotalPrice();
            retOrder.add(dto);
        }
        return getAllWithPagination(retOrder, paginationDto);
    }

    public Page<OrderDto> getFilteredOrders(PaginationDto paginationDto) {
        Pageable pageable = PageRequest.of(paginationDto.pageNumber-1, paginationDto.pageSize);

        Page<Order> orders;


        if (paginationDto.sortBy != null && !paginationDto.sortBy.isEmpty()) {
            try {
                OrderStatus status = OrderStatus.valueOf(paginationDto.sortBy.toUpperCase());

            orders = orderRepository.findByOrderStatus(status, pageable);

            } catch (IllegalArgumentException e) {
                orders = orderRepository.findAll(pageable);

            }
        }
        else {
            orders = orderRepository.findAll(pageable);
        }


        Set<Integer> allGameIds = orders.stream()
                .flatMap(o -> o.getPurchasedItems().stream())
                .map(i -> i.getCartItem().getGame().getID())
                .collect(Collectors.toSet());

        if (allGameIds.isEmpty()) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }

        Map<Integer, VideoGame> gamesMap = videoGameService.findByIdIn(allGameIds)
                .stream()
                .collect(Collectors.toMap(VideoGame::getID, g -> g));

        Map<Integer, CentralInventory> inventoryMap = centralInventoryRepository.findByGameIDIn(allGameIds)
                .stream()
                .collect(Collectors.toMap(i -> i.getGame().getID(), i -> i));

        List<OrderDto> orderDtos = new ArrayList<>();

        for (Order order : orders) {
            Map<Integer, Integer> gameQuantities = new HashMap<>();
            for (PurchasedItem item : order.getPurchasedItems()) {
                int gameId = item.getCartItem().getGame().getID();
                gameQuantities.merge(gameId, item.getCartItem().getQuantity(), Integer::sum);
            }

            List<PurchasedItemDto> purchasedItems = new ArrayList<>();
            boolean canBeShipped = true;

            for (Map.Entry<Integer, Integer> entry : gameQuantities.entrySet()) {
                Integer gameId = entry.getKey();
                Integer quantity = entry.getValue();
                VideoGame gameModel = gamesMap.get(gameId);
                if (gameModel == null) continue;

                VideoGameDto gameDto = videoGameDtoMapper.fromModeltoDTO(gameModel);
                PriceDiscountDto discountDto = new PriceDiscountDto();
                discountDto.setGamesList(List.of(gameDto));

                PriceDiscountDto priced = priceService.calculateTotalPrice(discountDto);
                double price = priced.getGames().get(0).price.price;

                CartItemDto cartItemDto = new CartItemDto();
                cartItemDto.game = gameDto;
                cartItemDto.game.price.price = price;
                cartItemDto.quantity = quantity;

                PurchasedItemDto purchasedItemDto = new PurchasedItemDto();
                purchasedItemDto.setCartItem(cartItemDto);
                purchasedItems.add(purchasedItemDto);

                CentralInventory inventoryItem = inventoryMap.get(gameId);
                if (inventoryItem == null || inventoryItem.getQuantity() < quantity) {
                    canBeShipped = false;
                }
            }

            LoyaltyPointsDto loyaltyPoints = loyaltyPointsService.findByUserId(order.getUser().getID());

            OrderDto dto = orderDtoMapper.fromModeltoDTO(order);
            dto.purchasedItems = purchasedItems;
            dto.getUser().loyaltyPoints = loyaltyPoints;
            dto.setCanBeShipped(canBeShipped);
            dto.totalPrice = order.getTotalPrice();
            orderDtos.add(dto);
        }

        return new PageImpl<>(orderDtos, pageable, orders.getTotalElements());
    }


    public List<OrderDto> getAllWithPagination(List<OrderDto> orders, PaginationDto paginationDto) {
        if (paginationDto.sortBy != null && !paginationDto.sortBy.isEmpty()) {
            try {
                OrderStatus status = OrderStatus.valueOf(paginationDto.sortBy.toUpperCase());

                orders = orders.stream()
                        .filter(order -> order.getOrderStatus() == status)
                        .toList();

            } catch (IllegalArgumentException e) {
            }
        }

        int startIndex = (paginationDto.pageNumber - 1) * paginationDto.pageSize;
        int endIndex = startIndex + paginationDto.pageSize;
        if (endIndex > orders.size()) endIndex = orders.size();
        if (startIndex > orders.size()) orders = new ArrayList<>();
        orders = orders.subList(startIndex, endIndex);

        return orders;
    }


    public List<OrderDto> changeStatus(String status, Integer orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return null;
        }
        if (status.equals("PROCESSING")) {
            order.setOrderStatus(OrderStatus.PROCESSING);
        }
        if (status.equals("SHIPPED")) {
            order.setOrderStatus(OrderStatus.SHIPPED);
        }
        if (status.equals("DELIVERED")) {
            order.setOrderStatus(OrderStatus.DELIVERED);
        }
        if (status.equals("FAILED_DELIVERY")) {
            order.setOrderStatus(OrderStatus.FAILED_DELIVERY);
        }
        orderRepository.save(order);
        return getShippedOrders("");
    }

    public List<OrderDto> shipOrder(OrderDto orderDto, PaginationDto paginationDto) throws MessagingException, DocumentException, IOException {
        Order order = orderRepository.findById(orderDto.id).orElse(null);
        order.setOrderStatus(OrderStatus.SHIPPED);
        centralInventoryService.reduceCentralQuantity(order.getPurchasedItems());
        orderRepository.save(order);
        int points = (int)(calculateOrderPrice(order.getId())/10);
        loyaltyPointsService.updatePoints(orderDto.user.ID, points);
        pdfService.generatePdf(order);
        return getAll(paginationDto);
    }

    public double calculateOrderPrice(Integer orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        double totalPrice = 0;
        for (PurchasedItem pi : order.getPurchasedItems()){
            totalPrice += pi.getCartItem().getQuantity() * priceService.getActivePrice(pi.getCartItem().getGame().getID()).getPrice();
        }
        return totalPrice;
    }


    public List<GameSalesDto> getGameSales() {
        return orderRepository.getTotalSalesPerGame();
    }

    public List<GenrePlatformSalesDto> getTopGenres() {
        return orderRepository.getTopGenres();
    }

    public List<GenrePlatformSalesDto> getTopPlatforms() {
        return orderRepository.getTopPlatforms();
    }

    public List<OrderDto> getShippedOrders(String searchQuery) {
        List<Order> shippedOrders =orderRepository.findAllByOrderStatus(OrderStatus.SHIPPED);
        shippedOrders = shippedOrders.stream().filter(order -> searchQuery == null ||
                searchQuery.isEmpty() || order.getUser().getAddress().getCity().getCityName().toLowerCase().contains(searchQuery.toLowerCase())).toList();

        return orderDtoMapper.fromModeltoDTOList(shippedOrders);
    }

    public List<OrderDto> setFailedDelivery(Integer id, String failureReason) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return null;
        }
        order.setOrderStatus(OrderStatus.FAILED_DELIVERY);
        order.setDeliveryNote(failureReason);
        orderRepository.save(order);
        return getShippedOrders("");
    }
}
