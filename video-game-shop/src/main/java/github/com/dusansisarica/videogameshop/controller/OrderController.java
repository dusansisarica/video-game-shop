package github.com.dusansisarica.videogameshop.controller;

import com.itextpdf.text.DocumentException;
import github.com.dusansisarica.videogameshop.dto.CartDto;
import github.com.dusansisarica.videogameshop.dto.CartItemDto;
import github.com.dusansisarica.videogameshop.dto.OrderDto;
import github.com.dusansisarica.videogameshop.dto.PaginationDto;
import github.com.dusansisarica.videogameshop.model.Order;
import github.com.dusansisarica.videogameshop.security.util.JwtTokenUtil;
import github.com.dusansisarica.videogameshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "api/order")
@CrossOrigin
public class OrderController {
    @Autowired
    private OrderService orderService;

    private final JwtTokenUtil tokenUtils;

    public OrderController(JwtTokenUtil tokenHelper) {
        this.tokenUtils = tokenHelper;
    }

    //TO-DO OVDE SAMO USER
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")
    @PostMapping(consumes = "application/json")
    public ResponseEntity<OrderDto> makeOrder(HttpServletRequest request) {
        String email = tokenUtils.getEmailFromToken(tokenUtils.getToken(request));
        return new ResponseEntity<>(orderService.makeOrder(email), HttpStatus.CREATED);
    }

    //TO-DO OVDE ISTO SAMO USER
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<List<OrderDto>> getUserOrders(HttpServletRequest request, @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        PaginationDto paginationDto = new PaginationDto(page, size);
        String email = tokenUtils.getEmailFromToken(tokenUtils.getToken(request));
        return new ResponseEntity<>(orderService.getUserOrders(email, paginationDto), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('KURIR')")
    @GetMapping("/shipped")
    public ResponseEntity<List<OrderDto>> getShippedOrders(HttpServletRequest request, @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "10") int size, @RequestParam(required = false, defaultValue = "") String searchQuery) {
        PaginationDto paginationDto = new PaginationDto(page, size);
        return new ResponseEntity<>(orderService.getShippedOrders(searchQuery), HttpStatus.OK);
    }


    //TO-DO OVDE SAMO MENADZER
    @PreAuthorize("hasRole('MANAGER') || hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<Page<OrderDto>> getAll(HttpServletRequest request, @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size, @RequestParam(required = false, defaultValue = "") String sortBy, Sort sort) {
        PaginationDto paginationDto = new PaginationDto(page, size);
        paginationDto.sortBy = sortBy;
        return new ResponseEntity<>(orderService.getFilteredOrders(paginationDto), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/ship")
    public ResponseEntity<List<OrderDto>> shipOrder(HttpServletRequest request, @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size, @RequestBody OrderDto orderDto) throws MessagingException, DocumentException, IOException {
        PaginationDto paginationDto = new PaginationDto(page, size);
        return new ResponseEntity<>(orderService.shipOrder(orderDto, paginationDto), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('KURIR')")
    @PutMapping("/deliver/{id}")
    public ResponseEntity<List<OrderDto>> deliverOrder(HttpServletRequest request, @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size, @PathVariable("id") Integer id) throws MessagingException, DocumentException, IOException {
        PaginationDto paginationDto = new PaginationDto(page, size);
        return new ResponseEntity<>(orderService.changeStatus("DELIVERED", id), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('KURIR')")
    @PutMapping("/failed/{id}")
    public ResponseEntity<List<OrderDto>> failedDelivery(HttpServletRequest request, @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int size, @PathVariable("id") Integer id, @RequestBody String failureReason) {
        PaginationDto paginationDto = new PaginationDto(page, size);
        return new ResponseEntity<>(orderService.setFailedDelivery(id, failureReason), HttpStatus.OK);
    }


}
