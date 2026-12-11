package parqueadero.repositorio;

import java.util.List;

import parqueadero.modelo.Registro;

/** Abstraccion del almacenamiento de registros del parqueadero. */
public interface RepositorioRegistro {

    void guardar(Registro registro);

    Registro buscarActivo(String identificador);

    int contarActivosPorTipo(String tipo);

    List<Registro> listar();
}
