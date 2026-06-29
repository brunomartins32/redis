package com.redis.curso.api.service;


import com.redis.curso.api.domain.Tarefas;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class TarefaService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    // Salva a tarefa transformando-a em JSON com um TTL de 10 minutos
    public void salvarTarefa(Tarefas tarefa) {
        try {
            String json = objectMapper.writeValueAsString(tarefa);
            // A chave no Redis será "tarefa:ID_DA_TAREFA"
            redisTemplate.opsForValue().set("tarefa:" + tarefa.getId(), json, tarefa.getTime(), TimeUnit.MINUTES);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao serializar a tarefa para o Redis", e);
        }
    }

    // Busca a tarefa do Redis e transforma o JSON de volta em Objeto Java
    public Tarefas buscarTarefa(String id) {
        try {
            String json = redisTemplate.opsForValue().get("tarefa:" + id);
            if (json == null) {
                return null; // Tarefa não encontrada ou expirou
            }
            return objectMapper.readValue(json, Tarefas.class);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao desserializar a tarefa do Redis", e);
        }
    }


    public String deletarTarefa(String id) {
        var tarefa = buscarTarefa(id);
        if (tarefa.getId() == null) {
            return "Tarefa nao encontrada";
        }
        Boolean deletado = redisTemplate.delete("tarefa:"+tarefa.getId());
        if (deletado != null && deletado) {

            return "Tarefa " + tarefa.getId() + " deletada com sucesso.";
        } else {
            return "Não foi possível deletar a tarefa " + tarefa.getId() + " do Redis.";
        }
    }

    public List<Tarefas> buscarTodasTarefas() {
        List<Tarefas> listaDeTarefas = new ArrayList<>();

        // 1. Busca todas as chaves no Redis que começam com o prefixo "tarefa:"
        Set<String> chaves = redisTemplate.keys("tarefa:*");

        if (chaves != null && !chaves.isEmpty()) {
            // 2. Busca o valor (JSON) de cada uma das chaves encontradas
            List<String> jsonTarefas = redisTemplate.opsForValue().multiGet(chaves);

            if (jsonTarefas != null) {
                for (String json : jsonTarefas) {
                    if (json != null) {
                        try {
                            // 3. Converte o JSON de volta para o objeto Java e adiciona na lista
                            Tarefas tarefa = objectMapper.readValue(json, Tarefas.class);
                            listaDeTarefas.add(tarefa);
                        } catch (Exception e) {
                            // Ignora ou loga chaves corrompidas para não quebrar a listagem
                            System.err.println("Erro ao converter tarefa: " + e.getMessage());
                        }
                    }
                }
            }
        }

        return listaDeTarefas;
    }
}