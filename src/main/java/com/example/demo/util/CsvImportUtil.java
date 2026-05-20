package com.example.demo.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvImportUtil {

    /**
     * Legge un file CSV dove ogni riga è una singola colonna contenente un JSON.
     * Se hasHeader==true salta la prima riga.
     */
    public static List<String> readJsonLines(Path path, String encoding, boolean hasHeader) throws IOException {
        List<String> result = new ArrayList<>();
        Charset cs = Charset.forName(encoding == null || encoding.isBlank() ? "UTF-8" : encoding);
        try (BufferedReader br = Files.newBufferedReader(path, cs)) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first && hasHeader) {
                    first = false;
                    continue;
                }
                first = false;
                if (line == null) continue;
                line = line.trim();
                if (line.isEmpty()) continue;
                // Se il CSV ha delimitatore ';' e la riga contiene più colonne, prendiamo la prima colonna
                if (line.contains(";")) {
                    String[] parts = line.split(";", -1);
                    // preferiamo l'ultima colonna se la JSON contiene ';' internamente, ma per sicurezza
                    // se la prima char è '{' usiamo la prima, altrimenti cerchiamo la prima che inizia con '{'
                    String candidate = null;
                    for (String p : parts) {
                        String t = p.trim();
                        if (t.startsWith("{")) {
                            candidate = t;
                            break;
                        }
                    }
                    if (candidate == null) {
                        candidate = parts[0].trim();
                    }
                    if (!candidate.isEmpty()) result.add(candidate);
                } else {
                    result.add(line);
                }
            }
        }
        return result;
    }
}
