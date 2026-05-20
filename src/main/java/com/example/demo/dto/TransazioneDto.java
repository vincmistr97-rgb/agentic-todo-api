package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransazioneDto {
    private Long id;
    private LocalDateTime data;
    private BigDecimal importo;
    private String tipo;
    private String descrizione;
    private String conto;

    public TransazioneDto() {
    }

    public TransazioneDto(Long id, LocalDateTime data, BigDecimal importo, String tipo, String descrizione, String conto) {
        this.id = id;
        this.data = data;
        this.importo = importo;
        this.tipo = tipo;
        this.descrizione = descrizione;
        this.conto = conto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public BigDecimal getImporto() {
        return importo;
    }

    public void setImporto(BigDecimal importo) {
        this.importo = importo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getConto() {
        return conto;
    }

    public void setConto(String conto) {
        this.conto = conto;
    }
}
