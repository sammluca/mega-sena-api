package com.example.mega_sena.controller;

import com.example.mega_sena.service.MegaSenaService;
import com.example.mega_sena.util.AnaliseMegaSena;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/megasena")
public class MegaSenaController {

    private final MegaSenaService service;

    private Map<String, Object> ultimaPrevisao; // cache da previsão
    private Integer ultimoConcurso = null; // número do último sorteio salvo

    public MegaSenaController(MegaSenaService service) {
        this.service = service;
    }

    @GetMapping("/hello")
    public String hello() {
        return "API Mega-Sena funcionando!";
    }

    @GetMapping("/previsao")
    public Map<String, Object> gerarPrevisao() {
        // Busca o último resultado atual da API
        var ultimoResultado = service.buscarUltimoResultado();
        Integer concursoAtual = (Integer) ultimoResultado.get("concurso");

        // Se já geramos a previsão para este concurso, retorna a mesma
        if (ultimoConcurso != null && ultimoConcurso.equals(concursoAtual) && ultimaPrevisao != null) {
            return ultimaPrevisao;
        }

        // Caso contrário, recalcula a previsão
        var resultados = service.buscarTodosResultados();

        List<List<Integer>> dezenas = resultados.stream()
                .map(r -> {
                    Object obj = r.get("dezenas");
                    if (obj instanceof List<?>) {
                        List<?> rawList = (List<?>) obj;
                        List<Integer> intList = rawList.stream()
                                .map(o -> {
                                    if (o instanceof Integer) return (Integer) o;
                                    if (o instanceof Number) return ((Number) o).intValue();
                                    if (o instanceof String) return Integer.parseInt((String) o);
                                    return null;
                                })
                                .filter(Objects::nonNull)
                                .collect(Collectors.toList());
                        return intList;
                    }
                    return Collections.<Integer>emptyList();
                })
                .filter(l -> !l.isEmpty())
                .collect(Collectors.toList());

        // Fallback se lista de dezenas estiver vazia
        if (dezenas.isEmpty()) {
            dezenas.add(Arrays.asList(1,2,3,4,5,6));
        }

        var freq = AnaliseMegaSena.contarFrequencia(dezenas);
        var previsao = AnaliseMegaSena.gerarPrevisao(freq);

        // Salva a previsão em memória
        ultimaPrevisao = Map.of(
                "previsao", previsao,
                "baseResultados", dezenas.size(),
                "concursoBase", concursoAtual
        );
        ultimoConcurso = concursoAtual;

        return ultimaPrevisao;
    }


}
