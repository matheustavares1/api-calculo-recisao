package com.example.api_resicao.controllers;

import com.example.api_resicao.dtos.RecisaoRequestDTO;
import com.example.api_resicao.dtos.RecisaoRespostaDTO;
import com.example.api_resicao.services.RecisaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class RecisaoController {

    private final RecisaoService recisaoService;

    public RecisaoController(RecisaoService recisaoService) {
        this.recisaoService = recisaoService;
    }

    @PostMapping("/calcular")
    public ResponseEntity<RecisaoRespostaDTO> calcular(@RequestBody RecisaoRequestDTO request){
        RecisaoRespostaDTO response = recisaoService.calcular(request);
        return ResponseEntity.ok(response);
    }
}
