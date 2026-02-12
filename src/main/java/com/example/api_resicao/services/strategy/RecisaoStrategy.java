package com.example.api_resicao.services.strategy;

import com.example.api_resicao.dtos.RecisaoRequestDTO;
import com.example.api_resicao.dtos.RecisaoRespostaDTO;
import com.example.api_resicao.model.TipoRecisao;

public interface RecisaoStrategy {

    TipoRecisao getTipoRecisao();

    RecisaoRespostaDTO calcular(RecisaoRequestDTO request);
}
