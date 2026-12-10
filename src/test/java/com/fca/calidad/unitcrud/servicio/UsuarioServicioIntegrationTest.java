package com.fca.calidad.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.PropertiesBasedJdbcDatabaseTester;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;

/**
 * Pruebas de integración para {@link UsuarioServicio} usando
 * {@link DAOUsuarioMySQL}, DBUnit y {@link DBTestCase}.
 */
public class UsuarioServicioIntegrationTest extends DBTestCase {

    private static final String DATASET_PATH = "usuario_dataset.xml";
    private static final String DATASET_CREATE_EXPECTED_PATH = "usuario_despues_crear.xml";
    private static final String DATASET_DELETE_EXPECTED_PATH = "usuario_despues_borrar.xml";
    private static final String DATASET_UPDATE_EXPECTED_PATH = "usuario_despues_actualizar.xml";
    private static final String DATASET_FIND_EMAIL_EXPECTED_PATH = "usuario_buscar_email.xml";
    private static final String DATASET_FIND_ALL_EXPECTED_PATH = "usuario_buscar_todos.xml";
    private static final String TABLA_USUARIO = "Usuario";

    private IDAOUsuario dao;
    private UsuarioServicio usuarioServicio;

    public UsuarioServicioIntegrationTest() {
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS,
                "com.mysql.cj.jdbc.Driver");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL,
                "jdbc:mysql://localhost:3306/calidadSoftware2026");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME, "root");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD, "12345");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_SCHEMA,
                "calidadSoftware2026");
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        return cargarDataSet(DATASET_PATH);
    }

    private IDataSet cargarDataSet(String path) throws Exception {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new IllegalStateException("No se encontró el dataset en classpath: " + path);
            }
            return new FlatXmlDataSetBuilder()
                    .setColumnSensing(true)
                    .build(inputStream);
        }
    }

    @Override
    protected DatabaseOperation getSetUpOperation() throws Exception {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() throws Exception {
        return DatabaseOperation.NONE;
    }

    @BeforeEach
    void inicializarServicio() throws Exception {
        super.setUp();
        dao = new DAOUsuarioMySQL();
        usuarioServicio = new UsuarioServicio(dao);
    }

    @AfterEach
    void finalizarDbUnit() throws Exception {
        super.tearDown();
    }

    @Test
    void createUserDebeInsertarEnBaseDeDatosYRetornarUsuarioConIdGenerado() throws Exception {
        Usuario creado = usuarioServicio.createUser("Carlos Perez", "carlos@correo.com", "password789");

        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isGreaterThan(0);
        assertThat(creado.getNombre()).isEqualTo("Carlos Perez");
        assertThat(creado.getEmail()).isEqualTo("carlos@correo.com");
        assertThat(creado.getPassword()).isEqualTo("password789");

        IDataSet expectedDataSet = cargarDataSet(DATASET_CREATE_EXPECTED_PATH);
        IDatabaseConnection connection = getConnection();
        try {
            Assertion.assertEqualsByQuery(
                    expectedDataSet,
                    connection,
                    "SELECT id, nombre, email, password FROM Usuario ORDER BY id",
                    TABLA_USUARIO,
                    new String[] { "id" });
        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void deleteUserDebeEliminarRegistroDeBaseDeDatosCuandoIdExiste() throws Exception {
        boolean eliminado = usuarioServicio.deleteUser(1);

        assertThat(eliminado).isTrue();

        IDataSet expectedDataSet = cargarDataSet(DATASET_DELETE_EXPECTED_PATH);
        IDatabaseConnection connection = getConnection();
        try {
            Assertion.assertEqualsByQuery(
                    expectedDataSet,
                    connection,
                    "SELECT id, nombre, email, password FROM Usuario ORDER BY id",
                    TABLA_USUARIO,
                    new String[0]);
        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void updateUserDebeActualizarPasswordEnBaseDeDatosCuandoUsuarioExiste() throws Exception {
        Usuario cambios = new Usuario(null, "juan@correo.com", "nuevaClave99", 1);

        Usuario actualizado = usuarioServicio.updateUser(cambios);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Juan Perez");
        assertThat(actualizado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaClave99");

        IDataSet expectedDataSet = cargarDataSet(DATASET_UPDATE_EXPECTED_PATH);
        IDatabaseConnection connection = getConnection();
        try {
            Assertion.assertEqualsByQuery(
                    expectedDataSet,
                    connection,
                    "SELECT id, nombre, email, password FROM Usuario ORDER BY id",
                    TABLA_USUARIO,
                    new String[0]);
        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void findUserByEmailDebeRetornarJuanPerezCuandoCorreoExisteEnBaseDeDatos() throws Exception {
        Usuario encontrado = usuarioServicio.findUserByEmail("juan@correo.com");

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1);
        assertThat(encontrado.getNombre()).isEqualTo("Juan Perez");
        assertThat(encontrado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(encontrado.getPassword()).isEqualTo("password123");

        IDataSet expectedDataSet = cargarDataSet(DATASET_FIND_EMAIL_EXPECTED_PATH);
        IDatabaseConnection connection = getConnection();
        try {
            Assertion.assertEqualsByQuery(
                    expectedDataSet,
                    connection,
                    "SELECT id, nombre, email, password FROM Usuario WHERE email = 'juan@correo.com'",
                    TABLA_USUARIO,
                    new String[0]);
        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void findAllUsersDebeRetornarTodosLosUsuariosDeLaBaseDeDatos() throws Exception {
        List<Usuario> usuarios = usuarioServicio.findAllUsers();

        IDataSet expectedDataSet = cargarDataSet(DATASET_FIND_ALL_EXPECTED_PATH);
        ITable tablaEsperada = expectedDataSet.getTable(TABLA_USUARIO);
        List<Usuario> usuariosEsperados = new ArrayList<>();
        for (int i = 0; i < tablaEsperada.getRowCount(); i++) {
            usuariosEsperados.add(new Usuario(
                    (String) tablaEsperada.getValue(i, "nombre"),
                    (String) tablaEsperada.getValue(i, "email"),
                    (String) tablaEsperada.getValue(i, "password"),
                    Integer.parseInt(tablaEsperada.getValue(i, "id").toString())));
        }

        assertThat(usuarios)
                .hasSize(tablaEsperada.getRowCount())
                .usingRecursiveFieldByFieldElementComparator()
                .containsExactlyInAnyOrderElementsOf(usuariosEsperados);

        IDatabaseConnection connection = getConnection();
        try {
            Assertion.assertEqualsByQuery(
                    expectedDataSet,
                    connection,
                    "SELECT id, nombre, email, password FROM Usuario ORDER BY id",
                    TABLA_USUARIO,
                    new String[0]);
        } finally {
            closeConnection(connection);
        }
    }
}
