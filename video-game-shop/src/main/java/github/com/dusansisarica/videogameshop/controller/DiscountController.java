package github.com.dusansisarica.videogameshop.controller;

import github.com.dusansisarica.videogameshop.dto.DiscountDto;
import github.com.dusansisarica.videogameshop.dto.GroupActionDto;
import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.service.DiscountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import java.util.List;

@RestController
@RequestMapping(value = "api/discount")
@CrossOrigin
public class DiscountController {
    @Autowired
    private DiscountService discountService;

    //TO-DO OVDE ADMIN
    @PostMapping("/{gameId}")
    public ResponseEntity<DiscountDto> addDiscount(@PathVariable Integer gameId, @RequestBody DiscountDto newDiscount) {
        return new ResponseEntity<>(discountService.addDiscount(gameId, newDiscount), HttpStatus.CREATED);
    }

    //TO-DO OVDE ADMIN
    @PostMapping()
    public ResponseEntity<GroupActionDto> makeGroupAction(@RequestBody GroupActionDto actionDto) throws MessagingException {
        System.out.println(actionDto);
        discountService.setGroupActionDiscount(actionDto);
        return ResponseEntity.ok(actionDto);
    }

    //TO-DO OVDE SVI
    @GetMapping()
    public ResponseEntity<List<DiscountDto>> getActiveDiscounts() {
        return ResponseEntity.ok(discountService.getActiveDiscounts());
    }

    //TO-DO OVDE SVI
    @GetMapping("/{discountId}/games")
    public ResponseEntity<List<VideoGameDto>> getGamesByDiscountId(@PathVariable Integer discountId) {
        return ResponseEntity.ok(discountService.findGamesByDiscountId(discountId));
    }

}
