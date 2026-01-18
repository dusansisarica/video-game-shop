package github.com.dusansisarica.videogameshop.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.Style;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import github.com.dusansisarica.videogameshop.dto.GameSalesDto;
import github.com.dusansisarica.videogameshop.dto.GenrePlatformSalesDto;
import github.com.dusansisarica.videogameshop.dto.SalesReportDto;
import github.com.dusansisarica.videogameshop.model.Order;
import github.com.dusansisarica.videogameshop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private OrderRepository orderRepository;

    public SalesReportDto generateSalesReport(LocalDate from, LocalDate to) {
        LocalDate fromLocal = LocalDate.parse("2025-01-01");
        LocalDate toLocal = LocalDate.parse("2026-01-01");

        Date fromDate = convertToDate(fromLocal);
        Date toDate = convertToDate(toLocal);

        List<Order> orders = orderRepository.findAllBetweenDates(fromDate, toDate);

        long totalOrders = orders.size();
        long totalSoldGames = orders.stream()
                .flatMap(o -> o.getPurchasedItems().stream())
                .count();

        BigDecimal totalRevenue = orders.stream()
                .map(o -> BigDecimal.valueOf(o.getTotalPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgOrderValue = totalOrders > 0 ?
                totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, BigDecimal.ROUND_HALF_UP)
                : BigDecimal.ZERO;

        List<GenrePlatformSalesDto> salesByGenres = orderRepository.getTopGenres();
        List<GenrePlatformSalesDto> salesByPlatforms = orderRepository.getTopPlatforms();
        List<GameSalesDto> salesByGame = orderRepository.getTotalSalesPerGame().subList(0, 5);


        SalesReportDto report = new SalesReportDto();
        report.setFromDate(from.toString());
        report.setToDate(to.toString());
        report.setTotalOrders(totalOrders);
        report.setTotalSoldGames(totalSoldGames);
        report.setTotalRevenue(totalRevenue);
        report.setAverageOrderValue(avgOrderValue);
        report.setSalesByGenres(salesByGenres);
        report.setSalesByPlatform(salesByPlatforms);
        report.setTopGames(salesByGame);

        return report;
    }

    public Date convertToDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }


    public static byte[] generatePdf(SalesReportDto report) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.setMargins(40, 40, 40, 40);

            Paragraph title = new Paragraph("IZVEŠTAJ O PRODAJI")
                    .simulateBold()
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            Paragraph period = new Paragraph(String.format("Period: %s  —  %s",
                    report.getFromDate(), report.getToDate()))
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(30);
            document.add(period);

            document.add(new LineSeparator(new SolidLine()).setMarginBottom(20));

            document.add(new Paragraph("Statistika porudžbina")
                    .simulateBold()
                    .setFontSize(14)
                    .setMarginBottom(10));

            document.add(new Paragraph("Ukupan broj porudžbina: " + report.getTotalOrders()));
            document.add(new Paragraph("Ukupan broj prodatih igara: " + report.getTotalSoldGames()));
            document.add(new Paragraph("Ukupan prihod: " + report.getTotalRevenue() + " RSD"));
            document.add(new Paragraph("Prosečna vrednost porudžbine: " + report.getAverageOrderValue() + " RSD"));
            document.add(new Paragraph("").setMarginBottom(20)); // razmak

            document.add(new LineSeparator(new SolidLine()).setMarginBottom(20));

            document.add(new Paragraph("Top 5 najprodavanijih igara")
                    .simulateBold()
                    .setFontSize(14)
                    .setMarginBottom(10));

            Table gameTable = new Table(UnitValue.createPercentArray(new float[]{1, 4, 2}))
                    .useAllAvailableWidth();

            gameTable.addHeaderCell(new Cell().add(new Paragraph("#").simulateBold()));
            gameTable.addHeaderCell(new Cell().add(new Paragraph("Naziv igre").simulateBold()));
            gameTable.addHeaderCell(new Cell().add(new Paragraph("Prodato").simulateBold()));

            int rank = 1;
            for (GameSalesDto game : report.getTopGames()) {
                gameTable.addCell(String.valueOf(rank++));
                gameTable.addCell(game.title);
                gameTable.addCell(String.valueOf(game.totalSold));
            }
            document.add(gameTable.setMarginBottom(20));

            document.add(new Paragraph("Top 5 najprodavanijih žanrova")
                    .simulateBold()
                    .setFontSize(14)
                    .setMarginBottom(10));

            Table genreTable = new Table(UnitValue.createPercentArray(new float[]{1, 4, 2}))
                    .useAllAvailableWidth();

            genreTable.addHeaderCell(new Cell().add(new Paragraph("#").simulateBold()));
            genreTable.addHeaderCell(new Cell().add(new Paragraph("Žanr").simulateBold()));
            genreTable.addHeaderCell(new Cell().add(new Paragraph("Prodato").simulateBold()));

            rank = 1;
            for (GenrePlatformSalesDto genre : report.getSalesByGenres()) {
                genreTable.addCell(String.valueOf(rank++));
                genreTable.addCell(genre.name);
                genreTable.addCell(String.valueOf(genre.totalSold));
            }
            document.add(genreTable.setMarginBottom(20));

            document.add(new Paragraph("Top 5 najprodavanijih platformi")
                    .simulateBold()
                    .setFontSize(14)
                    .setMarginBottom(10));

            Table platformTable = new Table(UnitValue.createPercentArray(new float[]{1, 4, 2}))
                    .useAllAvailableWidth();

            platformTable.addHeaderCell(new Cell().add(new Paragraph("#").simulateBold()));
            platformTable.addHeaderCell(new Cell().add(new Paragraph("Platforma").simulateBold()));
            platformTable.addHeaderCell(new Cell().add(new Paragraph("Prodato").simulateBold()));

            rank = 1;
            for (GenrePlatformSalesDto platform : report.getSalesByPlatform()) {
                platformTable.addCell(String.valueOf(rank++));
                platformTable.addCell(platform.name);
                platformTable.addCell(String.valueOf(platform.totalSold));
            }
            document.add(platformTable);

            // ✅ Potpis i datum generisanja
            document.add(new LineSeparator(new SolidLine()).setMarginTop(30).setMarginBottom(10));
            document.add(new Paragraph("Datum generisanja izveštaja: " + LocalDate.now())
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .simulateItalic());

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Greška pri generisanju PDF izveštaja", e);
        }
    }


}
