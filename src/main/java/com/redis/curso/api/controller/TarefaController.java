package com.redis.curso.api.controller;

import com.redis.curso.api.domain.Tarefas;
import com.redis.curso.api.service.TarefaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {


    @Autowired
    private TarefaService tarefaService;


    @PostMapping
    private String salvarTarefa(@RequestBody Tarefas tarefa){
        if (tarefa.getDate() == null) {
            tarefa.setDate(new Date());
        }
        tarefaService.salvarTarefa(tarefa);
        return "Tarefa com ID " + tarefa.getId() + " salva com sucesso no Redis!";
    }

    @GetMapping("/{id}")
    private Tarefas buscarTarefa(@PathVariable String id){
        return tarefaService.buscarTarefa(id);
    }

    @DeleteMapping("/{id}")
    private String deletar(@PathVariable String id){
        return tarefaService.deletarTarefa(id);
    }

    @GetMapping()
    private List <Tarefas>  buscarTodasTarefas(){
        return tarefaService.buscarTodasTarefas();
    }
}
