package controller;

import dao.EspecialidadDAO;
import java.util.List;
import modelo.Especialidad;
import service.EspecialidadService;

public class EspecialidadController {

    private final EspecialidadService service = new EspecialidadService(new EspecialidadDAO());

    public void guardar(String nombre) throws Exception {
        service.registrar(new Especialidad(0, nombre));
    }

    public void editar(int id, String nombre) throws Exception {
        service.actualizar(new Especialidad(id, nombre));
    }

    public void eliminar(int id) throws Exception {
        service.eliminar(id);
    }

    public List<Especialidad> listar() throws Exception {
        return service.listar();
    }
}