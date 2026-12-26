package com.ignis.API.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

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
    cell.setMinimumHeight(20);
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

            List<List<CrewRow>> vehicleRows = card.getVehicles().stream()
                    .map(this::buildRows)
                    .toList();
            int totalRows = vehicleRows.stream().mapToInt(List::size).sum();

            int lp = 1;
            boolean timeCellAdded = false;

            for (int v = 0; v < card.getVehicles().size(); v++) {
                VehicleCrewResponse vehicle = card.getVehicles().get(v);
                List<CrewRow> rows = vehicleRows.get(v);

                for (int i = 0; i < rows.size(); i++) {
                    CrewRow row = rows.get(i);

                    table.addCell(centerCell(String.valueOf(lp++), cellFont));

                    if (i == 0) {
                        PdfPCell vehicleCell = centerCell(vehicle.getOperationalName(), cellFont);
                        vehicleCell.setRowspan(rows.size());
                        table.addCell(vehicleCell);
                    }

                    table.addCell(centerCell(row.letter(), cellFont));
                    table.addCell(centerCell(row.nick(), cellFont));

                    if (!timeCellAdded) {
                        PdfPCell timeCell = centerCell(hours + " h", cellFont);
                        timeCell.setRowspan(totalRows);
                        table.addCell(timeCell);
                        timeCellAdded = true;
                    }
                }
            }

            long peopleCount = card.getVehicles().stream()
                    .flatMap(vehicle -> vehicle.getCrew().stream())
                    .map(CrewMemberResponse::getFirefighterId)
                    .distinct()
                    .count();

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

    private record CrewRow(String letter, String nick) {}

    private List<CrewRow> buildRows(VehicleCrewResponse vehicle) {
        CrewMemberResponse driver = findByFunction(vehicle, "Kierowca");
        CrewMemberResponse commander = findByFunction(vehicle, "Dowódca");

        List<CrewRow> rows = new ArrayList<>();

        if (driver != null && commander != null && driver.getFirefighterId().equals(commander.getFirefighterId())) {
            rows.add(new CrewRow("K/D", driver.getNick()));
        } else {
            if (driver != null) {
                rows.add(new CrewRow("K", driver.getNick()));
            }
            if (commander != null) {
                rows.add(new CrewRow("D", commander.getNick()));
            }
        }

        vehicle.getCrew().stream()
                .filter(member -> "Strażak".equals(member.getFunctionName()))
                .map(CrewMemberResponse::getNick)
                .sorted()
                .forEach(nick -> rows.add(new CrewRow("R", nick)));

        while (rows.size() < vehicle.getPlaces()) {
            rows.add(new CrewRow("R", ""));
        }

        return rows;
    }

    private CrewMemberResponse findByFunction(VehicleCrewResponse vehicle, String functionName) {
        return vehicle.getCrew().stream()
                .filter(member -> functionName.equals(member.getFunctionName()))
                .findFirst()
                .orElse(null);
    }
}

