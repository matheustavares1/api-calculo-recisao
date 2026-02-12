package com.example.api_resicao.services;

import com.example.api_resicao.dtos.RecisaoRequestDTO;
import com.example.api_resicao.dtos.RecisaoRespostaDTO;
import com.example.api_resicao.services.factory.RecisaoStrategyFactory;
import org.springframework.stereotype.Service;

@Service
public class RecisaoService {

    private final RecisaoStrategyFactory factory;
    public RecisaoService(RecisaoStrategyFactory factory) {
        this.factory = factory;
    }

    public RecisaoRespostaDTO calcular(RecisaoRequestDTO request) {
        return factory
                .getRecisaoStrategy(request.tipoRescisao())
                .calcular(request);
    }
}
