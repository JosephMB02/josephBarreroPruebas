package com.fca.calidad.unitcrud.servicio;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;

public class UsuarioServicioTest {

    private HashMap<Integer, Usuario> db;
    private int nextId;
    private IDAOUsuario dao;
    private UsuarioServicio usuarioServicio;

    @BeforeEach
    void setUp() {
        db = new HashMap<>();
        nextId = 1;
        dao = mock(IDAOUsuario.class);
        usuarioServicio = new UsuarioServicio(dao);

        when(dao.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario user = invocation.getArgument(0);
            int id = nextId++;
            db.put(id, user);
            return id;
        });

        when(dao.findUserByEmail(nullable(String.class))).thenAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if (email == null) {
                return null;
            }
            for (Usuario u : db.values()) {
                if (email.equals(u.getEmail())) {
                    return u;
                }
            }
            return null;
        });

        when(dao.findById(anyInt())).thenAnswer(invocation -> {
            int id = invocation.getArgument(0);
            return db.get(id);
        });

        when(dao.findAll()).thenAnswer(invocation -> new ArrayList<>(db.values()));

        when(dao.update(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario user = invocation.getArgument(0);
            db.put(user.getId(), user);
            return user;
        });

        when(dao.deleteById(anyInt())).thenAnswer(invocation -> {
            int id = invocation.getArgument(0);
            return db.remove(id) != null;
        });
    }

    // ==================== createUser ====================

    @Test
    @DisplayName("createUser - Camino feliz: crea un usuario válido y lo guarda en la BD")
    void createUserCaminoFelizTest() {
        Usuario resultado = usuarioServicio.createUser("Juan Perez", "juan@correo.com", "password123");

        assertThat(resultado, is(notNullValue()));
        assertThat(resultado.getId(), is(1));
        assertThat(resultado.getNombre(), is("Juan Perez"));
        assertThat(resultado.getEmail(), is("juan@correo.com"));
        assertThat(resultado.getPassword(), is("password123"));
        assertThat(db.size(), is(1));
        assertThat(db.get(1), is(resultado));

        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao).save(any(Usuario.class));
    }

    @Test
    @DisplayName("createUser - Retorna null cuando el nombre es null")
    void createUserNombreNuloTest() {
        Usuario resultado = usuarioServicio.createUser(null, "juan@correo.com", "password123");

        assertThat(resultado, is(nullValue()));
        assertThat(db.size(), is(0));
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("createUser - Retorna null cuando el nombre está vacío o solo tiene espacios")
    void createUserNombreVacioTest() {
        Usuario resultadoVacio = usuarioServicio.createUser("", "juan@correo.com", "password123");
        Usuario resultadoEspacios = usuarioServicio.createUser("   ", "juan@correo.com", "password123");

        assertThat(resultadoVacio, is(nullValue()));
        assertThat(resultadoEspacios, is(nullValue()));
        assertThat(db.size(), is(0));
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("createUser - Retorna null cuando el email es null o no contiene @")
    void createUserEmailInvalidoTest() {
        Usuario resultadoNulo = usuarioServicio.createUser("Juan", null, "password123");
        Usuario resultadoSinArroba = usuarioServicio.createUser("Juan", "juancorreo.com", "password123");

        assertThat(resultadoNulo, is(nullValue()));
        assertThat(resultadoSinArroba, is(nullValue()));
        assertThat(db.size(), is(0));
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("createUser - Retorna null cuando el password es null o fuera de longitud (8-16)")
    void createUserPasswordInvalidoTest() {
        Usuario resultadoNulo = usuarioServicio.createUser("Juan", "juan@correo.com", null);
        Usuario resultadoCorto = usuarioServicio.createUser("Juan", "juan@correo.com", "1234567");
        Usuario resultadoLargo = usuarioServicio.createUser("Juan", "juan@correo.com", "12345678901234567");

        assertThat(resultadoNulo, is(nullValue()));
        assertThat(resultadoCorto, is(nullValue()));
        assertThat(resultadoLargo, is(nullValue()));
        assertThat(db.size(), is(0));
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("createUser - Acepta passwords en los límites exactos de 8 y 16 caracteres")
    void createUserPasswordLimitesValidosTest() {
        Usuario user8 = usuarioServicio.createUser("Usuario 8", "u8@correo.com", "12345678");
        Usuario user16 = usuarioServicio.createUser("Usuario 16", "u16@correo.com", "1234567890123456");

        assertThat(user8, is(notNullValue()));
        assertThat(user8.getId(), is(1));
        assertThat(user16, is(notNullValue()));
        assertThat(user16.getId(), is(2));
        assertThat(db.size(), is(2));
    }

    @Test
    @DisplayName("createUser - Si el email ya existe retorna el usuario existente sin duplicar")
    void createUserEmailExistenteTest() {
        Usuario existente = new Usuario("Juan Original", "juan@correo.com", "password123", 1);
        db.put(1, existente);

        Usuario resultado = usuarioServicio.createUser("Juan Duplicado", "juan@correo.com", "otraclave99");

        assertThat(resultado, is(notNullValue()));
        assertThat(resultado.getId(), is(1));
        assertThat(resultado.getNombre(), is("Juan Original"));
        assertThat(resultado.getEmail(), is("juan@correo.com"));
        assertThat(resultado.getPassword(), is("password123"));
        assertThat(db.size(), is(1));
        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    // ==================== findAllUsers ====================

    @Test
    @DisplayName("findAllUsers - Retorna todos los usuarios registrados")
    void findAllUsersConDatosTest() {
        usuarioServicio.createUser("Ana", "ana@correo.com", "password123");
        usuarioServicio.createUser("Luis", "luis@correo.com", "password456");

        List<Usuario> resultado = usuarioServicio.findAllUsers();

        assertThat(resultado, hasSize(2));
        verify(dao).findAll();
    }

    @Test
    @DisplayName("findAllUsers - Retorna lista vacía cuando no hay usuarios")
    void findAllUsersVacioTest() {
        List<Usuario> resultado = usuarioServicio.findAllUsers();

        assertThat(resultado, is(notNullValue()));
        assertThat(resultado, is(empty()));
    }

    @Test
    @DisplayName("findAllUsers - Retorna lista vacía cuando el DAO retorna null")
    void findAllUsersDaoNullTest() {
        when(dao.findAll()).thenAnswer(invocation -> null);

        List<Usuario> resultado = usuarioServicio.findAllUsers();

        assertThat(resultado, is(notNullValue()));
        assertThat(resultado, is(empty()));
    }

    // ==================== findUserByEmail ====================

    @Test
    @DisplayName("findUserByEmail - Retorna usuario cuando el email existe")
    void findUserByEmailExistenteTest() {
        Usuario creado = usuarioServicio.createUser("Ana", "ana@correo.com", "password123");

        Usuario encontrado = usuarioServicio.findUserByEmail("ana@correo.com");

        assertThat(encontrado, is(notNullValue()));
        assertThat(encontrado.getId(), is(creado.getId()));
        assertThat(encontrado.getEmail(), is("ana@correo.com"));
    }

    @Test
    @DisplayName("findUserByEmail - Retorna null cuando el email no existe")
    void findUserByEmailNoExistenteTest() {
        Usuario encontrado = usuarioServicio.findUserByEmail("noexiste@correo.com");

        assertThat(encontrado, is(nullValue()));
    }

    // ==================== findUserById ====================

    @Test
    @DisplayName("findUserById - Retorna usuario cuando el id existe")
    void findUserByIdExistenteTest() {
        Usuario creado = usuarioServicio.createUser("Carlos", "carlos@correo.com", "password123");

        Usuario encontrado = usuarioServicio.findUserById(creado.getId());

        assertThat(encontrado, is(notNullValue()));
        assertThat(encontrado.getNombre(), is("Carlos"));
    }

    @Test
    @DisplayName("findUserById - Retorna null cuando el id no existe")
    void findUserByIdNoExistenteTest() {
        Usuario encontrado = usuarioServicio.findUserById(999);

        assertThat(encontrado, is(nullValue()));
    }

    // ==================== updateUser ====================

    @Test
    @DisplayName("updateUser - Actualiza nombre y password válidos de un usuario existente")
    void updateUserCaminoFelizTest() {
        Usuario creado = usuarioServicio.createUser("Nombre Inicial", "user@correo.com", "password123");

        Usuario datosNuevos = new Usuario("Nombre Actualizado", "user@correo.com", "nuevaclave99", creado.getId());
        Usuario actualizado = usuarioServicio.updateUser(datosNuevos);

        assertThat(actualizado, is(notNullValue()));
        assertThat(actualizado.getNombre(), is("Nombre Actualizado"));
        assertThat(actualizado.getPassword(), is("nuevaclave99"));
        assertThat(db.get(creado.getId()).getNombre(), is("Nombre Actualizado"));
        assertThat(db.get(creado.getId()).getPassword(), is("nuevaclave99"));
        verify(dao).update(any(Usuario.class));
    }

    @Test
    @DisplayName("updateUser - Actualiza solamente el password")
    void updatePasswordCaminoFelizTest() {
        Usuario creado = usuarioServicio.createUser(
                "Juan",
                "juan@correo.com",
                "password123");

        Usuario cambios = new Usuario(
                "Juan",
                "juan@correo.com",
                "nuevaClave99",
                creado.getId());

        Usuario resultado = usuarioServicio.updateUser(cambios);

        assertThat(resultado.getPassword(), is("nuevaClave99"));
        assertThat(resultado.getNombre(), is("Juan"));

        verify(dao).update(any(Usuario.class));
    }

    @Test
    @DisplayName("updateUser - Lanza IllegalArgumentException cuando el usuario no existe")
    void updateUserNoExistenteTest() {
        Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "password123", 99);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioServicio.updateUser(inexistente));

        assertThat(ex.getMessage(), is("No existe un usuario con id: 99"));
        verify(dao, never()).update(any(Usuario.class));
    }

    @Test
    @DisplayName("updateUser - Conserva nombre y password anteriores si los nuevos son inválidos")
    void updateUserCamposInvalidosConservaAnterioresTest() {
        Usuario creado = usuarioServicio.createUser("Nombre Original", "user@correo.com", "claveOriginal");

        Usuario datosInvalidos = new Usuario("   ", "user@correo.com", "corta", creado.getId());
        Usuario actualizado = usuarioServicio.updateUser(datosInvalidos);

        assertThat(actualizado.getNombre(), is("Nombre Original"));
        assertThat(actualizado.getPassword(), is("claveOriginal"));
    }

    @Test
    @DisplayName("updateUser - No actualiza password cuando tiene menos de 8 caracteres")
    void updatePasswordInvalidoTest() {
        Usuario creado = usuarioServicio.createUser(
                "Juan",
                "juan@correo.com",
                "password123");

        Usuario cambios = new Usuario(
                "Juan",
                "juan@correo.com",
                "123",
                creado.getId());

        Usuario resultado = usuarioServicio.updateUser(cambios);

        assertThat(resultado.getPassword(), is("password123"));

        verify(dao).findById(creado.getId());
    }

    // ==================== deleteUser ====================

    @Test
    @DisplayName("deleteUser - Camino feliz: elimina usuario existente y reduce el tamaño de la BD")
    void deleteUserExistenteTest() {
        Usuario usuario1 = usuarioServicio.createUser("Para Borrar", "borrar@correo.com", "password123");
        Usuario usuario2 = usuarioServicio.createUser("Permanece", "permanece@correo.com", "password456");
        int tamanoInicial = db.size();

        boolean eliminado = usuarioServicio.deleteUser(usuario1.getId());

        assertThat(tamanoInicial, is(2));
        assertThat(eliminado, is(true));
        assertThat(db.containsKey(usuario1.getId()), is(false));
        assertThat(db.containsKey(usuario2.getId()), is(true));
        assertThat(db.size(), is(tamanoInicial - 1));
        verify(dao).findById(usuario1.getId());
        verify(dao).deleteById(usuario1.getId());
    }

    @Test
    @DisplayName("deleteUser - Retorna false sin llamar deleteById cuando el usuario no existe")
    void deleteUserNoExistenteTest() {
        boolean eliminado = usuarioServicio.deleteUser(999);

        assertThat(eliminado, is(false));
        verify(dao, never()).deleteById(999);
    }
}
