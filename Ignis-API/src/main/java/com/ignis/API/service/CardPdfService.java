package com.ignis.API.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.awt.Color;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ignis.API.dto.response.CrewMemberResponse;
import com.ignis.API.dto.response.DepartureCardDetailsResponse;
import com.ignis.API.dto.response.VehicleCrewResponse;
import com.ignis.API.entity.Card;
import com.ignis.API.repository.CardRepository;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class CardPdfService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Map<String, Integer> FUNCTION_ORDER = Map.of("Kierowca", 0, "Dowódca", 1, "Strażak", 2);
    private static final Map<String, String> FUNCTION_LETTER = Map.of("Kierowca", "K", "Dowódca", "D", "Strażak", "R");

    private final DepartureCardService departureCardService;
    private final CardRepository cardRepository;

    public CardPdfService(DepartureCardService departureCardService, CardRepository cardRepository) {
        this.departureCardService = departureCardService;
        this.cardRepository = cardRepository;
    }

    private PdfPCell centerCell(String text, Font font) {
    PdfPCell cell = new PdfPCell(new Phrase(text, font));
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
    cell.setPadding(4);
    return cell;
    }

    private long countHours(DepartureCardDetailsResponse card) {
        LocalDateTime start = LocalDateTime.of(card.getDepartureDate(), card.getHourDeparture());
        LocalDateTime end = LocalDateTime.of(card.getReturnDate(), card.getHourReturn());
        long minutes = Duration.between(start, end).toMinutes();
        return (minutes + 59) / 60;
    }

    @Transactional(readOnly = true)
    public byte[] generateCardPdf(Long cardId, Long fireStationId) {
        DepartureCardDetailsResponse card = departureCardService.getCardDetails(cardId, fireStationId);
        Card cardEntity = cardRepository.findById(cardId).orElseThrow();
        String signature = cardEntity.getSignedAt() != null
        ? cardEntity.getCommander().getUser().getSignature()
        : null;

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, stream);

        try {
            document.open();

            BaseFont baseFont = BaseFont.createFont("fonts/DejaVuSans.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseFont boldFont = BaseFont.createFont("fonts/DejaVuSans-Bold.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);

            Image logo = Image.getInstance(getClass().getResource("/images/Ignis.png"));
            logo.scaleToFit(70, 70);
            PdfPCell logoCell = new PdfPCell(logo);
            logoCell.setBorder(Rectangle.NO_BORDER);
            header.addCell(logoCell);

            Paragraph numberText = new Paragraph();
            numberText.add(new Chunk(card.getDepartureNumber() + "/" + card.getDepartureDate().getYear() + "\n", new Font(boldFont, 14)));
            numberText.add(new Chunk("(Nr ewidencyjny zdarzenia)", new Font(baseFont, 9)));
            PdfPCell numberCell = new PdfPCell();
            numberCell.addElement(numberText);
            numberText.setAlignment(Element.ALIGN_RIGHT);
            numberCell.setBorder(Rectangle.NO_BORDER);
            numberCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            header.addCell(numberCell);

            document.add(header);

            Paragraph title = new Paragraph("Potwierdzenie", new Font(boldFont, 20));
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(30);
            title.setSpacingAfter(5);
            document.add(title);

            Paragraph typeLine = new Paragraph(card.getTypeCardName(), new Font(baseFont, 12));
            typeLine.setAlignment(Element.ALIGN_CENTER);
            typeLine.setSpacingAfter(10);
            document.add(typeLine);


            Paragraph dateLine = new Paragraph(
                    "Udział w działaniach ratowniczych w dniu " + card.getDepartureDate().format(DATE_FORMAT)
                    + " w godzinach " + card.getHourDeparture().toString().substring(0, 5)
                    + " - " + card.getHourReturn().toString().substring(0, 5),
                    new Font(baseFont, 11));
            dateLine.setAlignment(Element.ALIGN_CENTER);
            document.add(dateLine);

            String place = card.getStreetName() != null ? card.getCityName() + ", " + card.getStreetName() : card.getCityName();
            Paragraph placeLine = new Paragraph(place + " - " + card.getIncidentName(), new Font(boldFont, 11));
            placeLine.setAlignment(Element.ALIGN_CENTER);
            placeLine.setSpacingAfter(20);
            document.add(placeLine);

            Font cellFont = new Font(baseFont, 11);

            PdfPTable table = new PdfPTable(new float[] {1f, 2.5f, 0.8f, 5f, 2.7f});
            table.setWidthPercentage(100);

            table.addCell(centerCell("LP", cellFont));
            table.addCell(centerCell("Podmiot", cellFont));
            PdfPCell peopleHeader = centerCell("Osoby uczestniczące", cellFont);
            peopleHeader.setColspan(2);
            table.addCell(peopleHeader);
            table.addCell(centerCell("Czas udziału w działaniach", cellFont));

            long hours = countHours(card);
            int lp = 1;
            int peopleCount = 0;

            for (VehicleCrewResponse vehicle : card.getVehicles()) {
                List<CrewMemberResponse> crew = vehicle.getCrew().stream()
                        .sorted(Comparator
                                .comparing((CrewMemberResponse member) -> FUNCTION_ORDER.getOrDefault(member.getFunctionName(), 9))
                                .thenComparing(CrewMemberResponse::getNick))
                        .toList();

                for (int i = 0; i < crew.size(); i++) {
                    CrewMemberResponse member = crew.get(i);

                    table.addCell(centerCell(String.valueOf(lp++), cellFont));

                    if (i == 0) {
                        PdfPCell vehicleCell = centerCell(vehicle.getOperationalName(), cellFont);
                        vehicleCell.setRowspan(crew.size());
                        table.addCell(vehicleCell);
                    }

                    table.addCell(centerCell(FUNCTION_LETTER.getOrDefault(member.getFunctionName(), "?"), cellFont));
                    table.addCell(centerCell(member.getNick(), cellFont));

                    if (i == 0) {
                        PdfPCell timeCell = centerCell(hours + " h", cellFont);
                        timeCell.setRowspan(crew.size());
                        table.addCell(timeCell);
                    }
                }

                peopleCount += crew.size();
            }

            document.add(table);

            Paragraph summary = new Paragraph(
                    "Liczba pojazdów ratowniczych : " + card.getVehicles().size()
                    + "          Liczba ratowników : " + peopleCount,
                    cellFont);
            summary.setAlignment(Element.ALIGN_CENTER);
            summary.setSpacingBefore(15);
            document.add(summary);

            PdfPTable signatureTable = new PdfPTable(2);
            signatureTable.setWidthPercentage(100);
            signatureTable.setSpacingBefore(40);

            PdfPCell emptyCell = new PdfPCell();
            emptyCell.setBorder(Rectangle.NO_BORDER);
            signatureTable.addCell(emptyCell);

            PdfPCell signatureCell = new PdfPCell();
            signatureCell.setBorder(Rectangle.NO_BORDER);

            if (signature != null) {
                byte[] signatureBytes = Base64.getDecoder().decode(signature.substring(signature.indexOf(',') + 1));
                Image signatureImage = Image.getInstance(signatureBytes);
                signatureImage.scaleToFit(180, 60);
                signatureImage.setAlignment(Element.ALIGN_CENTER);
                signatureCell.addElement(signatureImage);
            } else {
                Paragraph unsigned = new Paragraph("Karta niepodpisana", new Font(baseFont, 11, Font.NORMAL, Color.GRAY));
                unsigned.setAlignment(Element.ALIGN_CENTER);
                unsigned.setSpacingAfter(20);
                signatureCell.addElement(unsigned);
            }

            Paragraph signatureLabel = new Paragraph("(Podpis kierującego działaniami ratowniczymi)", new Font(baseFont, 9));
            signatureLabel.setAlignment(Element.ALIGN_CENTER);
            signatureCell.addElement(signatureLabel);

            signatureTable.addCell(signatureCell);
            document.add(signatureTable);

            document.close();
        } catch (IOException e) {
            throw new IllegalStateException("Nie udało się wygenerować pliku PDF", e);
        }

        return stream.toByteArray();
    }
}