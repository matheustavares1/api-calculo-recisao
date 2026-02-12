package com.example.api_resicao.services.factory;

import com.example.api_resicao.dtos.RecisaoRequestDTO;
import com.example.api_resicao.model.TipoRecisao;
import com.example.api_resicao.services.strategy.RecisaoStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RecisaoStrategyFactory {

    private final List<RecisaoStrategy> recisaoStrategyList;
    public RecisaoStrategyFactory(List<RecisaoStrategy> recisaoStrategyList) {
        this.recisaoStrategyList = recisaoStrategyList;
    }

    public RecisaoStrategy getRecisaoStrategy(TipoRecisao tipoRecisao) {
        return recisaoStrategyList.stream()
                .filter(strategy -> strategy.getTipoRecisao().equals(tipoRecisao))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tipo de Recisao não suportado"));
    }
}
