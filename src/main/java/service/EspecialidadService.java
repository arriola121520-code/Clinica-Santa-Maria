package service;

import dao.EspecialidadDAO;
import java.util.List;
import modelo.Especialidad;

public class EspecialidadService {

    private final EspecialidadDAO dao;

    public EspecialidadService(EspecialidadDAO dao) {
        this.dao = dao;
    }

    public void registrar(Especialidad e) throws Exception {
        validarNombre(e);
        if (dao.buscarPorNombre(e.getNombre()) != null) {
            throw new Exception("Ya existe la especialidad " + e.getNombre());
        }
        dao.crear(e);
    }

    public void actualizar(Especialidad e) throws Exception {
        if (e == null || e.getId() <= 0) {
            throw new Exception("Seleccione una especialidad");
        }
        validarNombre(e);
        Especialidad existente = dao.buscarPorNombre(e.getNombre());
        if (existente != null && existente.getId() != e.getId()) {
            throw new Exception("Ya existe la especialidad " + e.getNombre());
        }
        dao.actualizar(e);
    }

    public void eliminar(int id) throws Exception {
        if (id <= 0) {
            throw new Exception("Seleccione una especialidad");
        }
        if (dao.contarMedicos(id) > 0) {
            throw new Exception("No se puede eliminar: hay médicos con esta especialidad");
        }
        dao.eliminar(id);
    }

    public List<Especialidad> listar() throws Exception {
        return dao.listar();
    }

    private void validarNombre(Especialidad e) throws Exception {
        if (e == null || e.getNombre() == null || e.getNombre().trim().isEmpty()) {
            throw new Exception("El nombre de la especialidad es obligatorio");
        }
        e.setNombre(e.getNombre().trim());
    }
}