package com.trabalho.controller;

import com.trabalho.model.Agencia;
import com.trabalho.model.Contrato;
import com.trabalho.model.Projeto;
import com.trabalho.model.Usuario;
import com.trabalho.service.DadosService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Controlador de Gestão de Contratos de Fomento e Agências Financiadoras.
 * Atende às Seções 8, 9.6 (Contrato) e 9.7 (Agência) do modelo de classes do SIGPesq.
 * Exige o cadastro prévio de uma agência na tabela 'agencia' antes de registrar um contrato.
 */
public class FinanciamentosController {

    @FXML private TabPane tabPaneFinanciamento;
    @FXML private Tab tabContratos;
    @FXML private Tab tabAgencias;

    // --- Componentes da Aba 1: Contratos ---
    @FXML private ComboBox<Projeto> cbProjeto;
    @FXML private ComboBox<Agencia> cbAgencia;
    @FXML private ComboBox<String> cbSituacao;
    @FXML private ComboBox<String> cbTipoFomento;
    @FXML private TextField txtValorTotal;
    @FXML private DatePicker dpDataInicio;
    @FXML private DatePicker dpVigencia;

    @FXML private Button btnSalvar;
    @FXML private Button btnAtualizar;
    @FXML private Button btnInativar;
    @FXML private Button btnLimpar;
    @FXML private Label lblAvisoPerfil;

    @FXML private TableView<Contrato> tabelaContratos;
    @FXML private TableColumn<Contrato, String> colProjeto;
    @FXML private TableColumn<Contrato, String> colAgencia;
    @FXML private TableColumn<Contrato, String> colTipoFomento;
    @FXML private TableColumn<Contrato, String> colValorTotal;
    @FXML private TableColumn<Contrato, String> colSituacao;
    @FXML private TableColumn<Contrato, LocalDate> colDataInicio;
    @FXML private TableColumn<Contrato, LocalDate> colVigencia;

    // --- Componentes da Aba 2: Agências ---
    @FXML private TextField txtCnpjAgencia;
    @FXML private TextField txtNomeAgencia;
    @FXML private TextField txtDescricaoAgencia;

    @FXML private Button btnSalvarAgencia;
    @FXML private Button btnAtualizarAgencia;
    @FXML private Button btnLimparAgencia;

    @FXML private TableView<Agencia> tabelaAgencias;
    @FXML private TableColumn<Agencia, String> colAgenciaCnpj;
    @FXML private TableColumn<Agencia, String> colAgenciaNome;
    @FXML private TableColumn<Agencia, String> colAgenciaDescricao;

    private Contrato contratoSelecionado;
    private Agencia agenciaSelecionada;

    @FXML
    public void initialize() {
        // Inicialização dos combos de Contrato
        cbSituacao.setItems(FXCollections.observableArrayList("Ativo", "Inativo"));
        cbTipoFomento.setItems(FXCollections.observableArrayList(
                "Edital Universal",
                "Auxílio à Pesquisa",
                "Bolsa de Produtividade",
                "Bolsa de Iniciação Científica",
                "Bolsa de Pós-Graduação",
                "Taxa de Bancada",
                "Acordo de Cooperação Técnica"
        ));

        cbProjeto.setItems(DadosService.getInstance().getProjetos());
        cbAgencia.setItems(DadosService.getInstance().getAgencias());

        // Colunas da Tabela de Contratos
        colProjeto.setCellValueFactory(new PropertyValueFactory<>("tituloProjeto"));
        colAgencia.setCellValueFactory(new PropertyValueFactory<>("nomeAgencia"));
        colTipoFomento.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colValorTotal.setCellValueFactory(new PropertyValueFactory<>("valorTotal"));
        colSituacao.setCellValueFactory(new PropertyValueFactory<>("situacao"));
        colDataInicio.setCellValueFactory(new PropertyValueFactory<>("dataInicio"));
        colVigencia.setCellValueFactory(new PropertyValueFactory<>("vigencia"));

        tabelaContratos.setItems(DadosService.getInstance().getContratos());

        tabelaContratos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selecionarContrato(newSel);
            }
        });

        // Colunas da Tabela de Agências
        colAgenciaCnpj.setCellValueFactory(new PropertyValueFactory<>("cnpjAgencia"));
        colAgenciaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colAgenciaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));

        tabelaAgencias.setItems(DadosService.getInstance().getAgencias());

        tabelaAgencias.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                selecionarAgencia(newSel);
            }
        });

        // Se o usuário selecionar Inativo no contrato, desabilita campos financeiros
        cbSituacao.valueProperty().addListener((obs, oldV, newV) -> {
            boolean ativo = "Ativo".equalsIgnoreCase(newV);
            cbAgencia.setDisable(!ativo && contratoSelecionado == null);
            cbTipoFomento.setDisable(!ativo && contratoSelecionado == null);
            txtValorTotal.setDisable(!ativo && contratoSelecionado == null);
            dpDataInicio.setDisable(!ativo && contratoSelecionado == null);
            dpVigencia.setDisable(!ativo && contratoSelecionado == null);
        });

        verificarPermissaoUsuario();
        limpar();
        limparAgencia();
    }

    private void verificarPermissaoUsuario() {
        Usuario user = DadosService.getInstance().getUsuarioLogado();
        if (user != null && user.isGestorAdministrativo()) {
            btnSalvar.setDisable(true);
            btnAtualizar.setDisable(true);
            btnInativar.setDisable(true);
            btnSalvarAgencia.setDisable(true);
            btnAtualizarAgencia.setDisable(true);
            lblAvisoPerfil.setText("Perfil Gestor Administrativo: Apenas consulta permitida (AT02).");
            lblAvisoPerfil.setVisible(true);
        } else {
            lblAvisoPerfil.setVisible(false);
        }
    }

    @FXML
    public void irParaCadastroAgencia() {
        if (tabPaneFinanciamento != null && tabAgencias != null) {
            tabPaneFinanciamento.getSelectionModel().select(tabAgencias);
        }
    }

    // ==========================================
    // OPERAÇÕES DE CONTRATO (Seção 8 e 9.6)
    // ==========================================

    private void selecionarContrato(Contrato c) {
        contratoSelecionado = c;

        for (Projeto p : cbProjeto.getItems()) {
            if (p.getIdProjeto() == c.getIdProjeto()) {
                cbProjeto.setValue(p);
                break;
            }
        }

        for (Agencia a : cbAgencia.getItems()) {
            if (a.getCnpjAgencia() != null && a.getCnpjAgencia().equals(c.getCnpjAgencia())) {
                cbAgencia.setValue(a);
                break;
            }
        }

        cbSituacao.setValue(c.getSituacao());
        cbTipoFomento.setValue(c.getTipo());
        txtValorTotal.setText(c.getValor() != null ? c.getValor().toPlainString() : "");
        dpDataInicio.setValue(c.getDataInicio());
        dpVigencia.setValue(c.getVigencia());

        Usuario user = DadosService.getInstance().getUsuarioLogado();
        boolean podeEditar = (user == null || user.isCoordenador());
        btnAtualizar.setDisable(!podeEditar);
        btnInativar.setDisable(!podeEditar || "Inativo".equalsIgnoreCase(c.getSituacao()));
        btnSalvar.setDisable(true);
    }

    @FXML
    public void salvar() {
        Usuario user = DadosService.getInstance().getUsuarioLogado();
        if (user != null && user.isGestorAdministrativo()) {
            exibirMensagem(Alert.AlertType.WARNING, "Acesso Negado", "Apenas Coordenadores podem registrar contratos.");
            return;
        }

        Projeto proj = cbProjeto.getValue();
        if (proj == null) {
            exibirMensagem(Alert.AlertType.WARNING, "Validação", "Selecione o projeto que receberá o fomento.");
            return;
        }

        // REGRA DE NEGÓCIO: Agência financiadora obrigatória e previamente cadastrada
        Agencia agencia = cbAgencia.getValue();
        if (agencia == null) {
            exibirMensagem(Alert.AlertType.WARNING, "Agência Obrigatória",
                    "É obrigatório selecionar uma Agência Financiadora previamente cadastrada na tabela 'agencia'.\n" +
                    "Caso a agência ainda não esteja cadastrada, acesse a aba 'Agências Financiadoras' para cadastrá-la primeiro.");
            return;
        }

        String situacao = cbSituacao.getValue() != null ? cbSituacao.getValue() : "Ativo";

        if ("Ativo".equalsIgnoreCase(situacao)) {
            if (!validarCamposContratoAtivo()) return;
        }

        BigDecimal valor = converterValor(txtValorTotal.getText());
        LocalDate vigencia = dpVigencia.getValue() != null ? dpVigencia.getValue() : LocalDate.now().plusYears(1);
        LocalDate inicio = dpDataInicio.getValue() != null ? dpDataInicio.getValue() : LocalDate.now();

        Contrato novo = new Contrato(
                0,
                agencia.getCnpjAgencia(),
                cbTipoFomento.getValue() != null ? cbTipoFomento.getValue() : "Outros",
                valor,
                vigencia,
                proj.getIdProjeto(),
                inicio,
                situacao
        );

        try {
            if (!novo.cadastrarContrato()) {
                exibirMensagem(Alert.AlertType.ERROR, "Erro", "Não foi possível salvar o contrato no banco de dados.");
                return;
            }
        } catch (IllegalStateException e) {
            exibirMensagem(Alert.AlertType.ERROR, "Regra de Negócio Violada", e.getMessage());
            return;
        }

        tabelaContratos.refresh();
        limpar();
        exibirMensagem(Alert.AlertType.INFORMATION, "Sucesso", "Contrato de fomento cadastrado com sucesso!");
    }

    @FXML
    public void atualizar() {
        if (contratoSelecionado == null) {
            exibirMensagem(Alert.AlertType.WARNING, "Atenção", "Selecione um contrato na tabela para atualizar.");
            return;
        }

        Agencia agencia = cbAgencia.getValue();
        if (agencia == null) {
            exibirMensagem(Alert.AlertType.WARNING, "Validação", "Selecione uma agência financiadora cadastrada.");
            return;
        }

        if ("Ativo".equalsIgnoreCase(cbSituacao.getValue())) {
            if (!validarCamposContratoAtivo()) return;
        }

        contratoSelecionado.setCnpjAgencia(agencia.getCnpjAgencia());
        contratoSelecionado.setTipo(cbTipoFomento.getValue());
        contratoSelecionado.setValor(converterValor(txtValorTotal.getText()));
        contratoSelecionado.setDataInicio(dpDataInicio.getValue());
        contratoSelecionado.setVigencia(dpVigencia.getValue());
        contratoSelecionado.setSituacao(cbSituacao.getValue());

        try {
            if (!DadosService.getInstance().salvarContrato(contratoSelecionado)) {
                exibirMensagem(Alert.AlertType.ERROR, "Erro", "Não foi possível atualizar o contrato no banco de dados.");
                return;
            }
        } catch (IllegalStateException e) {
            exibirMensagem(Alert.AlertType.ERROR, "Regra de Negócio", e.getMessage());
            return;
        }

        tabelaContratos.refresh();
        limpar();
        exibirMensagem(Alert.AlertType.INFORMATION, "Sucesso", "Dados do contrato atualizados com sucesso!");
    }

    @FXML
    public void inativarContrato() {
        if (contratoSelecionado == null) {
            exibirMensagem(Alert.AlertType.WARNING, "Atenção", "Selecione um contrato para inativar.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Inativar Contrato");
        confirmacao.setHeaderText(null);
        confirmacao.setContentText("Deseja realmente inativar o contrato de fomento da agência " +
                contratoSelecionado.getNomeAgencia() + " para o projeto \"" + contratoSelecionado.getTituloProjeto() + "\"?");

        Optional<ButtonType> resposta = confirmacao.showAndWait();
        if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
            contratoSelecionado.setSituacao("Inativo");
            DadosService.getInstance().salvarContrato(contratoSelecionado);
            tabelaContratos.refresh();
            limpar();
            exibirMensagem(Alert.AlertType.INFORMATION, "Sucesso", "Contrato marcado como inativo sem exclusão física (RN-09)!");
        }
    }

    @FXML
    public void limpar() {
        contratoSelecionado = null;
        cbProjeto.setValue(null);
        cbAgencia.setValue(null);
        cbSituacao.setValue("Ativo");
        cbTipoFomento.setValue(null);
        txtValorTotal.clear();
        dpDataInicio.setValue(LocalDate.now());
        dpVigencia.setValue(LocalDate.now().plusYears(1));
        tabelaContratos.getSelectionModel().clearSelection();

        Usuario user = DadosService.getInstance().getUsuarioLogado();
        boolean podeEditar = (user == null || user.isCoordenador());
        btnSalvar.setDisable(!podeEditar);
        btnAtualizar.setDisable(true);
        btnInativar.setDisable(true);
    }

    private boolean validarCamposContratoAtivo() {
        if (cbTipoFomento.getValue() == null) {
            exibirMensagem(Alert.AlertType.WARNING, "Validação", "Selecione a Modalidade / Tipo de Fomento.");
            return false;
        }

        if (txtValorTotal.getText().trim().isEmpty()) {
            exibirMensagem(Alert.AlertType.WARNING, "Validação", "Informe o Valor Total concedido.");
            return false;
        }

        if (dpDataInicio.getValue() == null || dpVigencia.getValue() == null) {
            exibirMensagem(Alert.AlertType.ERROR, "Erro de Validação (RN-06)",
                    "As datas de início e término da vigência são estritamente obrigatórias.");
            return false;
        }

        if (dpVigencia.getValue().isBefore(dpDataInicio.getValue())) {
            exibirMensagem(Alert.AlertType.ERROR, "Erro de Validação", "A data limite de vigência não pode ser anterior ao início.");
            return false;
        }

        return true;
    }

    // ==========================================
    // OPERAÇÕES DE AGÊNCIA (Seção 8 e 9.7)
    // ==========================================

    private void selecionarAgencia(Agencia a) {
        agenciaSelecionada = a;
        txtCnpjAgencia.setText(a.getCnpjAgencia());
        txtNomeAgencia.setText(a.getNome());
        txtDescricaoAgencia.setText(a.getDescricao() != null ? a.getDescricao() : "");

        Usuario user = DadosService.getInstance().getUsuarioLogado();
        boolean podeEditar = (user == null || user.isCoordenador());
        btnAtualizarAgencia.setDisable(!podeEditar);
        btnSalvarAgencia.setDisable(true);
        txtCnpjAgencia.setDisable(true); // PK não editável
    }

    @FXML
    public void salvarAgencia() {
        Usuario user = DadosService.getInstance().getUsuarioLogado();
        if (user != null && user.isGestorAdministrativo()) {
            exibirMensagem(Alert.AlertType.WARNING, "Acesso Negado", "Apenas Coordenadores podem registrar agências.");
            return;
        }

        String cnpj = txtCnpjAgencia.getText().trim().replaceAll("\\D", "");
        String nome = txtNomeAgencia.getText().trim();
        String desc = txtDescricaoAgencia.getText().trim();

        if (cnpj.isEmpty() || cnpj.length() != 14) {
            exibirMensagem(Alert.AlertType.WARNING, "Validação", "O CNPJ da Agência é obrigatório e deve conter exatamente 14 dígitos.");
            return;
        }

        if (nome.isEmpty()) {
            exibirMensagem(Alert.AlertType.WARNING, "Validação", "O Nome / Razão Social da Agência é obrigatório.");
            return;
        }

        if (DadosService.getInstance().buscarAgenciaPorCnpj(cnpj) != null) {
            exibirMensagem(Alert.AlertType.ERROR, "CNPJ Já Cadastrado", "Já existe uma agência cadastrada com este CNPJ.");
            return;
        }

        Agencia nova = new Agencia(cnpj, nome, desc);
        if (!nova.cadastrarAgencia()) {
            exibirMensagem(Alert.AlertType.ERROR, "Erro", "Não foi possível cadastrar a agência no banco de dados.");
            return;
        }

        tabelaAgencias.refresh();
        cbAgencia.setItems(DadosService.getInstance().getAgencias());
        cbAgencia.setValue(nova);
        limparAgencia();
        exibirMensagem(Alert.AlertType.INFORMATION, "Sucesso", "Agência de fomento cadastrada com sucesso na tabela 'agencia'!");
    }

    @FXML
    public void atualizarAgencia() {
        if (agenciaSelecionada == null) {
            exibirMensagem(Alert.AlertType.WARNING, "Atenção", "Selecione uma agência na tabela para atualizar.");
            return;
        }

        String nome = txtNomeAgencia.getText().trim();
        String desc = txtDescricaoAgencia.getText().trim();

        if (nome.isEmpty()) {
            exibirMensagem(Alert.AlertType.WARNING, "Validação", "O Nome / Razão Social da Agência é obrigatório.");
            return;
        }

        agenciaSelecionada.atualizarAgencia(nome, desc);
        tabelaAgencias.refresh();
        cbAgencia.setItems(DadosService.getInstance().getAgencias());
        limparAgencia();
        exibirMensagem(Alert.AlertType.INFORMATION, "Sucesso", "Dados da agência atualizados com sucesso!");
    }

    @FXML
    public void limparAgencia() {
        agenciaSelecionada = null;
        txtCnpjAgencia.clear();
        txtCnpjAgencia.setDisable(false);
        txtNomeAgencia.clear();
        txtDescricaoAgencia.clear();
        tabelaAgencias.getSelectionModel().clearSelection();

        Usuario user = DadosService.getInstance().getUsuarioLogado();
        boolean podeEditar = (user == null || user.isCoordenador());
        btnSalvarAgencia.setDisable(!podeEditar);
        btnAtualizarAgencia.setDisable(true);
    }

    private BigDecimal converterValor(String valor) {
        if (valor == null || valor.trim().isEmpty()) return BigDecimal.ZERO;
        String normalizado = valor.trim().replace("R$", "").replace(" ", "");
        if (normalizado.contains(",")) {
            normalizado = normalizado.replace(".", "").replace(',', '.');
        }
        try {
            return new BigDecimal(normalizado);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private void exibirMensagem(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}
