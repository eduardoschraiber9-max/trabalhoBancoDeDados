package com.trabalho.dao;

import com.trabalho.ConexaoBanco;
import com.trabalho.model.Agencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acesso JDBC à tabela 'agencia'.
 * Conforme Modelo ER e Diagrama de Classes (Seções 8, 9.7 e 10.1 do projeto).
 */
public class AgenciaDAO {

    public boolean inserir(Agencia agencia) throws SQLException {
        String sql = "INSERT INTO agencia (cnpj_agencia, nome, descricao) VALUES (?, ?, ?)";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, formatarCnpj(agencia.getCnpjAgencia()));
            stmt.setString(2, agencia.getNome());
            stmt.setString(3, agencia.getDescricao());
            return stmt.executeUpdate() == 1;
        }
    }

    public Optional<Agencia> buscarPorCnpj(String cnpj) throws SQLException {
        String sql = "SELECT cnpj_agencia, nome, descricao FROM agencia WHERE cnpj_agencia = ?";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, formatarCnpj(cnpj));
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Agencia> buscarPorNome(String nome) throws SQLException {
        String sql = "SELECT cnpj_agencia, nome, descricao FROM agencia WHERE LOWER(nome) = LOWER(?) LIMIT 1";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nome != null ? nome.trim() : "");
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public List<Agencia> listarTodas() throws SQLException {
        String sql = "SELECT cnpj_agencia, nome, descricao FROM agencia ORDER BY nome";
        List<Agencia> lista = new ArrayList<>();
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public boolean atualizar(Agencia agencia) throws SQLException {
        String sql = "UPDATE agencia SET nome = ?, descricao = ? WHERE cnpj_agencia = ?";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, agencia.getNome());
            stmt.setString(2, agencia.getDescricao());
            stmt.setString(3, formatarCnpj(agencia.getCnpjAgencia()));
            return stmt.executeUpdate() == 1;
        }
    }

    public boolean deletar(String cnpj) throws SQLException {
        String sql = "DELETE FROM agencia WHERE cnpj_agencia = ?";
        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, formatarCnpj(cnpj));
            return stmt.executeUpdate() == 1;
        }
    }

    private static Agencia mapear(ResultSet rs) throws SQLException {
        return new Agencia(
                rs.getString("cnpj_agencia"),
                rs.getString("nome"),
                rs.getString("descricao")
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
