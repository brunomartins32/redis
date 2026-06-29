package com.redis.curso.api.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;


@AllArgsConstructor
@Data
public class Tarefas {

    private long time;
    private String id;
    private String nome;
    private String descricao;
    private Date date;

}
