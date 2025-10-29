package com.example.mega_sena.util;

import java.util.*;
import java.util.stream.Collectors;

public class AnaliseMegaSena {

    // Conta quantas vezes cada número apareceu
    public static Map<Integer, Integer> contarFrequencia(List<List<Integer>> resultados) {
        Map<Integer, Integer> frequencia = new HashMap<>();
        if (resultados == null) return frequencia;
        for (List<Integer> dezenas : resultados) {
            if (dezenas == null) continue;
            for (Integer n : dezenas) {
                if (n == null) continue;
                frequencia.put(n, frequencia.getOrDefault(n, 0) + 1);
            }
        }
        return frequencia;
    }

    // Retorna os 6 números mais frequentes
    public static List<Integer> numerosMaisSorteados(Map<Integer, Integer> freq) {
        if (freq == null || freq.isEmpty()) {
            // fallback: retorna 6 primeiros números se não houver dados
            return Arrays.asList(1,2,3,4,5,6);
        }
        return freq.entrySet()
                .stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(6)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // Gera uma previsão com base nas probabilidades (robusto)
    public static List<Integer> gerarPrevisao(Map<Integer, Integer> frequencia) {
        Random random = new Random();
        int quantidade = 6; // número fixo de dezenas

        // Se não houver frequência, cria mapa padrão vazio (evita NPE)
        if (frequencia == null) {
            frequencia = new HashMap<>();
        }

        // Soma total de ocorrências
        int somaFrequencias = frequencia.values().stream().mapToInt(Integer::intValue).sum();

        // Cria uma lista ponderada (números mais sorteados têm mais chance)
        List<Integer> ponderado = new ArrayList<>();

        if (somaFrequencias <= 0) {
            // Fallback: se não houver dados reais, popula pool uniforme 1..60
            for (int i = 1; i <= 60; i++) {
                ponderado.add(i);
            }
        } else {
            // Quando temos frequências reais, construir pool ponderado
            // Ordena por frequência decrescente (mais frequente primeiro)
            List<Map.Entry<Integer, Integer>> ordenado = frequencia.entrySet()
                    .stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .collect(Collectors.toList());

            // Aqui usamos um peso decrescente simples: quanto mais frequente, maior o peso
            for (int i = 0; i < ordenado.size(); i++) {
                int peso = Math.max(1, ordenado.size() - i); // garante pelo menos 1
                for (int j = 0; j < peso; j++) {
                    ponderado.add(ordenado.get(i).getKey());
                }
            }

            // Caso (raro) o ponderado ainda fique vazio, fallback para 1..60
            if (ponderado.isEmpty()) {
                for (int i = 1; i <= 60; i++) ponderado.add(i);
            }
        }

        // Embaralha e seleciona 'quantidade' números distintos
        Collections.shuffle(ponderado);
        Set<Integer> previsao = new LinkedHashSet<>();

        // Proteção: limite de tentativas para evitar loop infinito
        int tentativas = 0;
        int maxTentativas = Math.max(ponderado.size() * 3, 1000);

        while (previsao.size() < quantidade && !ponderado.isEmpty() && tentativas < maxTentativas) {
            int numero = ponderado.get(random.nextInt(ponderado.size()));
            previsao.add(numero);
            tentativas++;
        }

        // Se por algum motivo falhar em alcançar 'quantidade', completa com números aleatórios não repetidos
        if (previsao.size() < quantidade) {
            for (int i = 1; i <= 60 && previsao.size() < quantidade; i++) {
                previsao.add(i);
            }
        }

        // Retorna a lista final ordenada
        return previsao.stream().sorted().collect(Collectors.toList());
    }
}
