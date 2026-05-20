package com.example.demo.repository;

import com.example.demo.model.Transazione;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class TransazioneRepository {

    private final JdbcTemplate jdbcTemplate;

    public TransazioneRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Transazione> findAll() {
        String sql = "SELECT id, data, importo, tipo, descrizione, conto FROM transazioni";
        return jdbcTemplate.query(sql, new TransazioneRowMapper());
    }

    public int upsertBatch(List<Transazione> transazioni) {
        if (transazioni == null || transazioni.isEmpty()) return 0;
        String sql = "INSERT INTO transazioni (id, data, importo, tipo, descrizione, conto) VALUES (?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (id) DO UPDATE SET data = EXCLUDED.data, importo = EXCLUDED.importo, tipo = EXCLUDED.tipo, descrizione = EXCLUDED.descrizione, conto = EXCLUDED.conto";

        Object[][] batchArgs = new Object[transazioni.size()][];
        for (int i = 0; i < transazioni.size(); i++) {
            Transazione t = transazioni.get(i);
            Object[] values = new Object[6];
            values[0] = t.getId();
            values[1] = t.getData() != null ? Timestamp.valueOf(t.getData()) : null;
            values[2] = t.getImporto();
            values[3] = t.getTipo();
            values[4] = t.getDescrizione();
            values[5] = t.getConto();
            batchArgs[i] = values;
        }

        int[] results = jdbcTemplate.batchUpdate(sql, batchArgs);
        int total = 0;
        for (int r : results) {
            // According to JDBC spec, SUCCESS_NO_INFO is -2 and EXECUTE_FAILED is -3; treat >=0 as affected rows
            if (r >= 0) total += r;
            else total += 1; // assume success for drivers returning SUCCESS_NO_INFO
        }
        return total;
    }

    private static class TransazioneRowMapper implements RowMapper<Transazione> {
        @Override
        public Transazione mapRow(ResultSet rs, int rowNum) throws SQLException {
            Long id = rs.getLong("id");
            Timestamp ts = rs.getTimestamp("data");
            LocalDateTime data = ts != null ? ts.toLocalDateTime() : null;
            BigDecimal importo = rs.getBigDecimal("importo");
            String tipo = rs.getString("tipo");
            String descrizione = rs.getString("descrizione");
            String conto = rs.getString("conto");
            return new Transazione(id, data, importo, tipo, descrizione, conto);
        }
    }
}
