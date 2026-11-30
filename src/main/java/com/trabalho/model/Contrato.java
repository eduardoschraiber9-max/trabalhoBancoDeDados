package com.trabalho.model;

import com.trabalho.service.DadosService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Registra e acompanha o suporte financeiro dos projetos, armazenando dados sobre a agência
 * fomentadora, o valor concedido e a validade do contrato.
 * Conforme Modelo de Classes do SIGPesq (Seção 8 e 9.6 do documento do projeto).
 */
public class Contrato {
    private int idContrato;         // PK: id_contrato (INTEGER AUTO_INCREMENT)
    private String cnpjAgencia;     // FK: CNPJ_Agencia (CHAR(14) referenciando Agencia)
    private String tipo;            // tipo / tipoFomento: modalidade ou categoria do fomento
    private BigDecimal valor;       // valor / valorFomento: montante total disponibilizado
    private LocalDate vigencia;     // vigencia: período/data limite de validade do contrato
    private int idProjeto;          // FK: id_projeto (INTEGER referenciando Projeto)

    // Atributos de apoio para controle negocial e exibição em interface
    private LocalDate dataInicio;
    private String situacao;        // "Ativo" ou "Inativo"

    public Contrato() {
        this.situacao = "Ativo";
    }

    public Contrato(int idContrato, String cnpjAgencia, String tipo, BigDecimal valor, LocalDate vigencia, int idProjeto) {
        this.idContrato = idContrato;
        this.cnpjAgencia = cnpjAgencia;
        this.tipo = tipo;
        this.valor = valor;
        this.vigencia = vigencia;
        this.idProjeto = idProjeto;
        this.situacao = "Ativo";
    }

    public Contrato(int idContrato, String cnpjAgencia, String tipo, BigDecimal valor, LocalDate vigencia, int idProjeto, LocalDate dataInicio, String situacao) {
        this.idContrato = idContrato;
        this.cnpjAgencia = cnpjAgencia;
        this.tipo = tipo;
        this.valor = valor;
        this.vigencia = vigencia;
        this.idProjeto = idProjeto;
        this.dataInicio = dataInicio;
        this.situacao = situacao != null ? situacao : "Ativo";
    }

    /**
     * Registra um novo contrato de fomento para o projeto no banco de dados.
     * Operação definida na Seção 8 e 9.6: +cadastrarContrato()
     */
    public boolean cadastrarContrato() {
        return DadosService.getInstance().salvarContrato(this);
    }

    /**
     * Modifica valores, agência fomentadora ou renova/altera a data de vigência.
     * Operação definida na Seção 8 e 9.6: +atualizarContrato()
     */
    public void atualizarContrato(String cnpjAgencia, String tipo, BigDecimal valor, LocalDate vigencia) {
        this.cnpjAgencia = cnpjAgencia;
        this.tipo = tipo;
        this.valor = valor;
        this.vigencia = vigencia;
        DadosService.getInstance().salvarContrato(this);
    }

    /**
     * Exibe todos os contratos vinculados às agências/projetos.
     * Operação definida na Seção 8 e 9.6: +listarContratos()
     */
    public static List<Contrato> listarContratos() {
        return DadosService.getInstance().getContratos();
    }

    // Getters e Setters
    public int getIdContrato() {
        return idContrato;
    }

    public void setIdContrato(int idContrato) {
        this.idContrato = idContrato;
    }

    public String getCnpjAgencia() {
        return cnpjAgencia;
    }

    public void setCnpjAgencia(String cnpjAgencia) {
        this.cnpjAgencia = cnpjAgencia;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getTipoFomento() {
        return tipo;
    }

    public void setTipoFomento(String tipoFomento) {
        this.tipo = tipoFomento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getValorFomento() {
        return valor != null ? valor.toPlainString() : "0.00";
    }

    public void setValorFomento(String valorStr) {
        if (valorStr != null && !valorStr.trim().isEmpty()) {
            String limpo = valorStr.trim().replace("R$", "").replace(" ", "");
            if (limpo.contains(",")) {
                limpo = limpo.replace(".", "").replace(',', '.');
            }
            this.valor = new BigDecimal(limpo);
        } else {
            this.valor = BigDecimal.ZERO;
        }
    }

    public LocalDate getVigencia() {
        return vigencia;
    }

    public void setVigencia(LocalDate vigencia) {
        this.vigencia = vigencia;
    }

    public int getIdProjeto() {
        return idProjeto;
    }

    public void setIdProjeto(int idProjeto) {
        this.idProjeto = idProjeto;
    }

    public LocalDate getDataInicio() {
        return dataInicio != null ? dataInicio : vigencia;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return vigencia;
    }

    public void setDataFim(LocalDate dataFim) {
        this.vigencia = dataFim;
    }

    public String getSituacao() {
        return situacao != null ? situacao : "Ativo";
    }

    public void setSituacao(String situacao) {
        this.situacao = situacao;
    }

    // Helpers para JavaFX TableView e UI
    public String getTituloProjeto() {
        Projeto proj = DadosService.getInstance().buscarProjetoPorId(idProjeto);
        return proj != null ? proj.getTitulo() : "Projeto #" + idProjeto;
    }

    public String getNomeAgencia() {
        Agencia ag = DadosService.getInstance().buscarAgenciaPorCnpj(cnpjAgencia);
        return ag != null ? ag.getNome() : (cnpjAgencia != null ? cnpjAgencia : "N/D");
    }

    public String getValorTotal() {
        return valor != null ? String.format("R$ %.2f", valor) : "R$ 0,00";
    }

    public String getVigenciaFormatada() {
        if (vigencia == null) return "";
        return dataInicio != null ? dataInicio + " até " + vigencia : vigencia.toString();
    }

    @Override
    public String toString() {
        return "Contrato #" + idContrato + " [" + getNomeAgencia() + " - " + tipo + "] - R$ " + valor;
    }
}
