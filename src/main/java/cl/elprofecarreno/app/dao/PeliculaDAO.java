package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.dao.entity.Pelicula;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import java.util.List;
import java.util.Optional;

public interface PeliculaDAO {
    List<Pelicula> findAll() throws DAOException;
    Optional<Pelicula> findById(int id) throws DAOException;
    Optional<Pelicula> findByCodigo(String codigo) throws DAOException;
    void save(Pelicula p) throws DAOException;
    void update(Pelicula p) throws DAOException;
    void delete(int id) throws DAOException;
    int countByCliente(int idCliente) throws DAOException;
    int countNoDevueltasByTipo(String tipo) throws DAOException;
}