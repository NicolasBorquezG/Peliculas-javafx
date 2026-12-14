package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.conexion.ConexionBD;
import cl.elprofecarreno.app.dao.entity.Cliente;
import cl.elprofecarreno.app.dao.excepcion.DAOException;

import java.sql.*;
import java.util.Optional;

public class ClienteDAOImpl implements ClienteDAO {

    @Override public Optional<Cliente> findByRut(String rut) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT id_cliente, rut, nombre_completo, telefono FROM cliente WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (Exception ex) { throw new DAOException("Error al buscar cliente", ex); }
    }

    @Override public Cliente saveOrGet(Cliente cliente) throws DAOException {
        Optional<Cliente> existente = findByRut(cliente.getRut());
        if (existente.isPresent()) return existente.get();
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?,?,?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_cliente"})) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cliente.setId(keys.getInt(1));
            }
            return cliente;
        } catch (SQLException ex) { throw new DAOException("Error al guardar cliente", ex); }
    }

    private Cliente map(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                                rs.getString("telefono"));
        c.setId(rs.getInt("id_cliente"));
        return c;
    }
}