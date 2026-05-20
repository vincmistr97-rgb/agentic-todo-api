package com.example.demo.mapper;

import com.example.demo.dto.TransazioneDto;
import com.example.demo.model.Transazione;

public class TransazioneMapper {

    public static TransazioneDto toDto(Transazione model) {
        if (model == null) return null;
        return new TransazioneDto(
                model.getId(),
                model.getData(),
                model.getImporto(),
                model.getTipo(),
                model.getDescrizione(),
                model.getConto()
        );
    }

    public static Transazione toModel(TransazioneDto dto) {
        if (dto == null) return null;
        return new Transazione(
                dto.getId(),
                dto.getData(),
                dto.getImporto(),
                dto.getTipo(),
                dto.getDescrizione(),
                dto.getConto()
        );
    }
}
