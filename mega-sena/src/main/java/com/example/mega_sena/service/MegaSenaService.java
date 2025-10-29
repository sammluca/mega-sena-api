package com.example.mega_sena.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.List;
import java.util.Arrays;

@Service
public class MegaSenaService {

    private final String URL = "https://loteriascaixa-api.herokuapp.com/api/megasena/latest";

    public Map<String, Object> buscarUltimoResultado() {
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(URL, Map.class);
    }

    public List<Map<String, Object>> buscarTodosResultados() {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://loteriascaixa-api.herokuapp.com/api/megasena";
        Map<String, Object>[] resultados = restTemplate.getForObject(url, Map[].class);
        return Arrays.asList(resultados);
    }

}
