package com.fca.calidad;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.UsuarioServicio;

public class App {
    public static void main(String[] args) {
        IDAOUsuario dao = new DAOUsuarioMySQL();
        UsuarioServicio usuarioServicio = new UsuarioServicio(dao);

        Usuario usuario = usuarioServicio.createUser(
                "Joseph Quiñones",
                "joss@example.com",
                "jbq2004");

        if (usuario != null) {
            System.out.println("Usuario guardado con ID: " + usuario.getId());
            System.out.println("Nombre: " + usuario.getNombre());
            System.out.println("Email: " + usuario.getEmail());
        } else {
            System.out.println(
                    "No se pudo insertar el usuario: verifica nombre, email (@) y contraseña (8-16 caracteres).");
        }
    }
}
