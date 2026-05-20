package com.example.demo.service;

import com.example.demo.dto.TransazioneDto;
import com.example.demo.mapper.TransazioneMapper;
import com.example.demo.model.Transazione;
import com.example.demo.repository.TransazioneRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatterBuilder;

import com.example.demo.dto.ImportReport;
import com.example.demo.dto.TransazioneDto;
import com.example.demo.util.CsvImportUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransazioneService {

    private final TransazioneRepository transazioneRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.import.path:C:/TestImp}")
    private String importPath;

    @Value("${app.import.filenamePattern:imp{date}.csv}")
    private String filenamePattern;

    @Value("${app.import.encoding:UTF-8}")
    private String importEncoding;

    public TransazioneService(TransazioneRepository transazioneRepository) {
        this.transazioneRepository = transazioneRepository;
    }

    public List<TransazioneDto> getAllTransazioni() {
        List<Transazione> list = transazioneRepository.findAll();
        return list.stream().map(TransazioneMapper::toDto).collect(Collectors.toList());
    }

    @Transactional
    public ImportReport importCsvFromFile(LocalDate date) throws IOException {
        String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String filename = filenamePattern.replace("{date}", dateStr);
        Path path = Paths.get(importPath, filename);

        ImportReport report = new ImportReport();
        if (!path.toFile().exists()) {
            report.setFileNotFound(true);
            report.setTotalRows(0);
            return report;
        }

        List<String> jsonLines = CsvImportUtil.readJsonLines(path, importEncoding, true);
        report.setTotalRows(jsonLines.size());

        List<Transazione> toUpsert = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < jsonLines.size(); i++) {
            String line = jsonLines.get(i);
            try {
                TransazioneDto dto = objectMapper.readValue(line, TransazioneDto.class);
                Transazione model = TransazioneMapper.toModel(dto);
                toUpsert.add(model);
            } catch (Exception ex) {
                errors.add("Line " + (i + 1) + ": " + ex.getMessage());
            }
        }

        int updated = 0;
        if (!toUpsert.isEmpty()) {
            updated = transazioneRepository.upsertBatch(toUpsert);
        }

        report.setInsertedOrUpdated(updated);
        report.setSkippedRows(errors.size());
        report.setErrors(errors);
        return report;
    }

    public byte[] exportTransazioniToExcel() throws IOException {
        List<TransazioneDto> transazioni = getAllTransazioni();

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Transazioni");

            int rowNum = 0;
            Row header = sheet.createRow(rowNum++);
            String[] headers = new String[]{"Id", "Data", "Importo", "Tipo", "Descrizione", "Conto"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
            }

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            for (TransazioneDto t : transazioni) {
                Row row = sheet.createRow(rowNum++);
                int c = 0;
                row.createCell(c++).setCellValue(t.getId() != null ? t.getId() : 0);
                row.createCell(c++).setCellValue(t.getData() != null ? t.getData().format(dtf) : "");
                if (t.getImporto() != null) {
                    row.createCell(c++).setCellValue(t.getImporto().doubleValue());
                } else {
                    row.createCell(c++).setCellValue(0);
                }
                row.createCell(c++).setCellValue(t.getTipo() != null ? t.getTipo() : "");
                row.createCell(c++).setCellValue(t.getDescrizione() != null ? t.getDescrizione() : "");
                row.createCell(c++).setCellValue(t.getConto() != null ? t.getConto() : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                workbook.write(bos);
                return bos.toByteArray();
            }
        }
    }
}
