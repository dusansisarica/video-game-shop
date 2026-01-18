package github.com.dusansisarica.videogameshop.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import github.com.dusansisarica.videogameshop.dto.LoyaltyPointsDto;
import github.com.dusansisarica.videogameshop.dto.PriceDiscountDto;
import github.com.dusansisarica.videogameshop.dto.VideoGameDto;
import github.com.dusansisarica.videogameshop.enums.Tier;
import github.com.dusansisarica.videogameshop.mapper.VideoGameDtoMapper;
import github.com.dusansisarica.videogameshop.model.Order;
import github.com.dusansisarica.videogameshop.model.PurchasedItem;
import github.com.dusansisarica.videogameshop.model.User;
import github.com.dusansisarica.videogameshop.model.VideoGame;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PdfService {
    @Autowired
    private EmailService emailService;
    @Autowired
    private PriceService priceService;
    @Autowired
    private VideoGameDtoMapper videoGameDtoMapper;
    @Autowired
    private LoyaltyPointsService loyaltyPointsService;
    @Autowired
    private VideoGameService videoGameService;

    public byte[] generatePdf(Order order) throws DocumentException, IOException, MessagingException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, byteArrayOutputStream);

        document.open();

        document.add(new Paragraph("Detalji o porudžbini"));
        document.add(new Paragraph("Broj porudžbine: " + order.getId()));
        document.add(new Paragraph("Datum porudžbine: " + order.getOrderDate()));
        document.add(new Paragraph("Adresa porudžbine: " + order.getUser().getAddress().getAddress() + "," + order.getUser().getAddress().getCity().getCityName() + "," + order.getUser().getAddress().getCity().getCountry().getName()));


        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);

        PdfPCell cell1 = new PdfPCell(new Phrase("Proizvod"));
        PdfPCell cell2 = new PdfPCell(new Phrase("Kolicina"));
        PdfPCell cell3 = new PdfPCell(new Phrase("Cena po proizvodu"));
        PdfPCell cell4 = new PdfPCell(new Phrase("Ukupna cena"));

        table.addCell(cell1);
        table.addCell(cell2);
        table.addCell(cell3);
        table.addCell(cell4);

        double totalPrice = 0;
        List<VideoGame> games = new ArrayList<>();

        for (PurchasedItem item : order.getPurchasedItems()){
            for (int i=0; i < item.getCartItem().getQuantity(); i++){
                games.add(item.getCartItem().getGame());
            }
        }

        PriceDiscountDto priceDiscountDto = new PriceDiscountDto();
        priceDiscountDto.setGames(videoGameDtoMapper.fromModeltoDTOList(games));
        priceDiscountDto = priceService.calculateTotalPrice(priceDiscountDto);

        User user = order.getUser();
        LoyaltyPointsDto loyaltyPointsDto = loyaltyPointsService.findByUserId(user.getID());

        if (loyaltyPointsDto.tier.equals(Tier.SILVER)){
            priceDiscountDto.setTotalPrice((float)(priceDiscountDto.totalPrice * 0.95));
        }
        else if (loyaltyPointsDto.tier.equals(Tier.GOLD)){
            priceDiscountDto.setTotalPrice((float)(priceDiscountDto.totalPrice * 0.9));
        }

        HashMap<String, Integer> gameQuantity = new HashMap<>();
        for (VideoGameDto game : priceDiscountDto.games) {
            String key = game.ID + ":" + game.price.price;
            gameQuantity.put(key, gameQuantity.getOrDefault(key, 0) + 1);
        }


        for (Map.Entry<String, Integer> entry : gameQuantity.entrySet()) {
            String[] parts = entry.getKey().split(":");
            Integer gameId = Integer.valueOf(parts[0]);
            double price = Double.valueOf(parts[1]);
            Integer quantity = entry.getValue();
            VideoGameDto game = videoGameDtoMapper.fromModeltoDTO(videoGameService.findByIdModel(gameId));

            table.addCell(game.getTitle());
            table.addCell(String.valueOf(quantity));
            table.addCell(String.valueOf(price) + " rsd");
            table.addCell(String.valueOf(quantity * price) + " rsd");
        }

        document.add(new Paragraph("Ukupno: " + Math.round(priceDiscountDto.totalPrice * 100.0) / 100.0 + " rsd"));


        document.add(table);

        document.close();
        String email = order.getUser().getEmail();
        String subject = "Informacije o porudžbini";
        String text = "Vaša pošiljka je poslata";
        String fileName = "Porudžbina";

        emailService.sendEmailWithAttachment(email, subject, text, byteArrayOutputStream.toByteArray(), fileName);

        return byteArrayOutputStream.toByteArray();
    }

}
