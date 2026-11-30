package com.trabalho.model;

import com.trabalho.service.DadosService;

/**
 * Representa a instituição fomentadora de pesquisas (Agência de Fomento).
 * Conforme Modelo de Classes do SIGPesq (Seção 8 e 9.7 do documento do projeto).
 */
public class Agencia {
    private String cnpjAgencia; // PK: CNPJ_agencia (CHAR(14))
    private String nome;        // Nome da instituicao (VARCHAR)
    private String descricao;   // Informacoes complementares sobre a agencia

    public Agencia() {
    }

    public Agencia(String cnpjAgencia, String nome, String descricao) {
        this.cnpjAgencia = cnpjAgencia;
        this.nome = nome;
        this.descricao = descricao;
    }

    /**
     * Cadastra uma nova agência financiadora no sistema.
     * Operação definida na Seção 8 e 9.7: +cadastrarAgencia()
     */
    public boolean cadastrarAgencia() {
        return DadosService.getInstance().salvarAgencia(this);
    }

    /**
     * Atualiza a razão social ou a descrição da agência financiadora.
     * Operação definida na Seção 8 e 9.7: +atualizarAgencia()
     */
    public void atualizarAgencia(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
        DadosService.getInstance().salvarAgencia(this);
    }

    public String getCnpjAgencia() {
        return cnpjAgencia;
    }

    public void setCnpjAgencia(String cnpjAgencia) {
        this.cnpjAgencia = cnpjAgencia;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        if (nome != null && !nome.isEmpty()) {
            return nome + (cnpjAgencia != null && !cnpjAgencia.isEmpty() ? " (" + cnpjAgencia + ")" : "");
        }
        return cnpjAgencia != null ? cnpjAgencia : "Agência sem identificação";
    }
}
