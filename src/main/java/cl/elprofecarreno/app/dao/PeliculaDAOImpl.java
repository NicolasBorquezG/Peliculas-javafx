package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.conexion.ConexionBD;
import cl.elprofecarreno.app.dao.entity.*;
import cl.elprofecarreno.app.dao.excepcion.DAOException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PeliculaDAOImpl implements PeliculaDAO {

    private static final String SQL_SELECT =
        "SELECT p.*, c.rut, c.nombre_completo, c.telefono " +
        "FROM pelicula p JOIN cliente c ON c.id_cliente = p.id_cliente ";

    @Override public List<Pelicula> findAll() throws DAOException {
        List<Pelicula> out = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + "ORDER BY p.id_pelicula");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
        } catch (Exception ex) { throw new DAOException("Error al listar peliculas", ex); }
        return out;
    }

    @Override public Optional<Pelicula> findById(int id) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + "WHERE p.id_pelicula = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (Exception ex) { throw new DAOException("Error al buscar pelicula", ex); }
    }

    @Override public Optional<Pelicula> findByCodigo(String codigo) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT + "WHERE p.codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (Exception ex) { throw new DAOException("Error al buscar pelicula por codigo", ex); }
    }

    @Override public void save(Pelicula p) throws DAOException {
        String sql = "INSERT INTO pelicula (codigo, titulo, anio, duracion_minutos, genero, " +
                     "estado, tipo, id_cliente, formato_disco, estado_conservacion, " +
                     "resolucion, horas_alquiler) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_pelicula"})) {
            bind(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1)
                throw new DAOException("El codigo " + p.getCodigo() + " ya existe.", ex);
            throw new DAOException("Error al guardar la pelicula", ex);
        }
    }

    @Override public void update(Pelicula p) throws DAOException {
        // C5: codigo NO se actualiza
        String sql = "UPDATE pelicula SET titulo=?, anio=?, duracion_minutos=?, genero=?, " +
                     "estado=?, id_cliente=?, formato_disco=?, estado_conservacion=?, " +
                     "resolucion=?, horas_alquiler=? WHERE id_pelicula=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, p.getTitulo());
            ps.setInt   (i++, p.getAnio());
            ps.setInt   (i++, p.getDuracionMinutos());
            ps.setString(i++, p.getGenero().getValor());
            ps.setString(i++, p.getEstado().getEtiqueta());
            ps.setInt   (i++, p.getCliente().getId());
            if (p instanceof PeliculaFisica pf) {
                ps.setString(i++, pf.getFormatoDisco().getValor());
                ps.setString(i++, pf.getEstadoConservacion().getValor());
                ps.setNull  (i++, Types.VARCHAR);
                ps.setNull  (i++, Types.INTEGER);
            } else {
                PeliculaDigital pd = (PeliculaDigital) p;
                ps.setNull  (i++, Types.VARCHAR);
                ps.setNull  (i++, Types.VARCHAR);
                ps.setString(i++, pd.getResolucion().getValor());
                ps.setInt   (i++, pd.getHorasAlquiler());
            }
            ps.setInt(i++, p.getId());
            if (ps.executeUpdate() == 0)
                throw new DAOException("La pelicula no existe o fue eliminada.");
        } catch (SQLException ex) { throw new DAOException("Error al actualizar la pelicula", ex); }
    }

    @Override public void delete(int id) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pelicula WHERE id_pelicula = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception ex) { throw new DAOException("Error al eliminar la pelicula", ex); }
    }

    @Override public int countByCliente(int idCliente) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM pelicula WHERE id_cliente = ?")) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (Exception ex) { throw new DAOException("Error al contar peliculas por cliente", ex); }
    }

    @Override public int countNoDevueltasByTipo(String tipo) throws DAOException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM pelicula WHERE tipo = ? AND estado <> 'Devuelta'")) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (Exception ex) { throw new DAOException("Error al contar peliculas por tipo", ex); }
    }

    private void bind(PreparedStatement ps, Pelicula p) throws SQLException {
        int i = 1;
        ps.setString(i++, p.getCodigo());
        ps.setString(i++, p.getTitulo());
        ps.setInt   (i++, p.getAnio());
        ps.setInt   (i++, p.getDuracionMinutos());
        ps.setString(i++, p.getGenero().getValor());
        ps.setString(i++, p.getEstado().getEtiqueta());
        ps.setString(i++, p.getTipo());
        ps.setInt   (i++, p.getCliente().getId());
        if (p instanceof PeliculaFisica pf) {
            ps.setString(i++, pf.getFormatoDisco().getValor());
            ps.setString(i++, pf.getEstadoConservacion().getValor());
            ps.setNull  (i++, Types.VARCHAR);
            ps.setNull  (i++, Types.INTEGER);
        } else {
            PeliculaDigital pd = (PeliculaDigital) p;
            ps.setNull  (i++, Types.VARCHAR);
            ps.setNull  (i++, Types.VARCHAR);
            ps.setString(i++, pd.getResolucion().getValor());
            ps.setInt   (i++, pd.getHorasAlquiler());
        }
    }

    private Pelicula map(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                                rs.getString("telefono"));
        c.setId(rs.getInt("id_cliente"));

        Pelicula p;
        if (PeliculaFisica.TIPO.equals(rs.getString("tipo"))) {
            p = new PeliculaFisica(rs.getString("codigo"), rs.getString("titulo"),
                    rs.getInt("anio"), rs.getInt("duracion_minutos"),
                    Genero.fromValor(rs.getString("genero")), c,
                    FormatoDisco.fromValor(rs.getString("formato_disco")),
                    EstadoConservacion.fromValor(rs.getString("estado_conservacion")));
        } else {
            p = new PeliculaDigital(rs.getString("codigo"), rs.getString("titulo"),
                    rs.getInt("anio"), rs.getInt("duracion_minutos"),
                    Genero.fromValor(rs.getString("genero")), c,
                    Resolucion.fromValor(rs.getString("resolucion")),
                    rs.getInt("horas_alquiler"));
        }
        p.setId(rs.getInt("id_pelicula"));
        p.setEstado(EstadoPelicula.fromEtiqueta(rs.getString("estado")));
        return p;
    }
}