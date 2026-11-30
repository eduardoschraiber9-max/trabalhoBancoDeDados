package com.trabalho.dao;

import com.trabalho.ConexaoBanco;
import com.trabalho.model.Contrato;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso JDBC à tabela 'contrato'.
 * Conforme Modelo ER e Diagrama de Classes (Seções 8, 9.6 e 10.1 do projeto).
 */
public class ContratoDAO {

    public boolean inserir(Contrato contrato) throws SQLException {
        String sql = "INSERT INTO contrato (cnpj_agencia, tipo, valor, vigencia, id_projeto) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, formatarCnpj(contrato.getCnpjAgencia()));
            stmt.setString(2, contrato.getTipo());
            stmt.setBigDecimal(3, contrato.getValor());
            stmt.setDate(4, contrato.getVigencia() != null ? Date.valueOf(contrato.getVigencia()) : Date.valueOf(java.time.LocalDate.now()));
            stmt.setInt(5, contrato.getIdProjeto());

            int affected = stmt.executeUpdate();
            if (affected != 1) return false;

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    contrato.setIdContrato(keys.getInt(1));
                }
            }
            return true;
        }
    }

    public Optional<Contrato> buscarPorId(int idContrato) throws SQLException {
        String sql = "SELECT id_contrato, cnpj_agencia, tipo, valor, vigencia, id_projeto FROM contrato WHERE id_contrato = ?";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idContrato);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public List<Contrato> listarPorProjeto(int idProjeto) throws SQLException {
        String sql = "SELECT id_contrato, cnpj_agencia, tipo, valor, vigencia, id_projeto FROM contrato WHERE id_projeto = ? ORDER BY id_contrato";
        List<Contrato> lista = new ArrayList<>();
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProjeto);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Contrato> listarTodos() throws SQLException {
        String sql = "SELECT id_contrato, cnpj_agencia, tipo, valor, vigencia, id_projeto FROM contrato ORDER BY id_contrato";
        List<Contrato> lista = new ArrayList<>();
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public boolean atualizar(Contrato contrato) throws SQLException {
        String sql = "UPDATE contrato SET cnpj_agencia = ?, tipo = ?, valor = ?, vigencia = ?, id_projeto = ? WHERE id_contrato = ?";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, formatarCnpj(contrato.getCnpjAgencia()));
            stmt.setString(2, contrato.getTipo());
            stmt.setBigDecimal(3, contrato.getValor());
            stmt.setDate(4, contrato.getVigencia() != null ? Date.valueOf(contrato.getVigencia()) : Date.valueOf(java.time.LocalDate.now()));
            stmt.setInt(5, contrato.getIdProjeto());
            stmt.setInt(6, contrato.getIdContrato());
            return stmt.executeUpdate() == 1;
        }
    }

    public boolean deletar(int idContrato) throws SQLException {
        String sql = "DELETE FROM contrato WHERE id_contrato = ?";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idContrato);
            return stmt.executeUpdate() == 1;
        }
    }

    public boolean deletarPorProjeto(int idProjeto) throws SQLException {
        String sql = "DELETE FROM contrato WHERE id_projeto = ?";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProjeto);
            return stmt.executeUpdate() >= 0;
        }
    }

    private static Contrato mapear(ResultSet rs) throws SQLException {
        return new Contrato(
                rs.getInt("id_contrato"),
                rs.getString("cnpj_agencia"),
                rs.getString("tipo"),
                rs.getBigDecimal("valor"),
                rs.getDate("vigencia") != null ? rs.getDate("vigencia").toLocalDate() : null,
                rs.getInt("id_projeto")
        );
    }

    private static String formatarCnpj(String cnpj) {
        if (cnpj == null) return "00000000000100";
        String limpo = cnpj.replaceAll("\\D", "");
        if (limpo.length() == 14) return limpo;
        while (limpo.length() < 14) limpo += "0";
        return limpo.substring(0, 14);
    }
}
