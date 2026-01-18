package github.com.dusansisarica.videogameshop.controller;

import github.com.dusansisarica.videogameshop.dto.CartDto;
import github.com.dusansisarica.videogameshop.dto.GameSalesDto;
import github.com.dusansisarica.videogameshop.dto.GenrePlatformSalesDto;
import github.com.dusansisarica.videogameshop.security.util.JwtTokenUtil;
import github.com.dusansisarica.videogameshop.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping(value = "api/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private AdminService adminService;
    private final JwtTokenUtil tokenUtils;

    public AdminController(JwtTokenUtil tokenHelper) {
        this.tokenUtils = tokenHelper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/sales")
    public ResponseEntity<List<GameSalesDto>> getGameSales(HttpServletRequest request) {
        return new ResponseEntity<>(adminService.getGameSales(), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/genres")
    public ResponseEntity<List<GenrePlatformSalesDto>> getTopGenres(HttpServletRequest request) {
        return new ResponseEntity<>(adminService.getTopGenres(), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/platforms")
    public ResponseEntity<List<GenrePlatformSalesDto>> getTopPlatforms(HttpServletRequest request) {
        return new ResponseEntity<>(adminService.getTopPlatforms(), HttpStatus.OK);
    }




}
