package cl.elprofecarreno.app.dao;

import cl.elprofecarreno.app.dao.entity.Cliente;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import java.util.Optional;

public interface ClienteDAO {
    Optional<Cliente> findByRut(String rut) throws DAOException;
    Cliente saveOrGet(Cliente cliente) throws DAOException;
}