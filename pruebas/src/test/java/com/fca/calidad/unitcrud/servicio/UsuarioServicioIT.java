package com.fca.calidad.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.InputStream;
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

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.modelo.Usuario;

public class UsuarioServicioIT extends DBTestCase {

    private static final String DATASET_PATH = "usuario_dataset.xml";
    private static final String TABLA_USUARIO = "Usuario";

    private IDAOUsuario dao;
    private UsuarioServicio usuarioServicio;

    public UsuarioServicioIT() {

        System.setProperty(
                PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS,
                "com.mysql.cj.jdbc.Driver");

        System.setProperty(
                PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL,
                "jdbc:mysql://localhost:3306/calidadSoftware2026");

        System.setProperty(
                PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME,
                "root");

        System.setProperty(
                PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD,
                "12345");

        System.setProperty(
                PropertiesBasedJdbcDatabaseTester.DBUNIT_SCHEMA,
                "calidadSoftware2026");
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {

        config.setProperty(
                DatabaseConfig.PROPERTY_DATATYPE_FACTORY,
                new MySqlDataTypeFactory());

        config.setProperty(
                DatabaseConfig.PROPERTY_METADATA_HANDLER,
                new MySqlMetadataHandler());
    }

    @Override
    protected IDataSet getDataSet() throws Exception {

        InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream(DATASET_PATH);

        if (inputStream == null) {
            throw new IllegalStateException(
                    "No se encontró el dataset: " + DATASET_PATH);
        }

        return new FlatXmlDataSetBuilder()
                .setColumnSensing(true)
                .build(inputStream);
    }

    @Override
    protected DatabaseOperation getSetUpOperation() {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() {
        return DatabaseOperation.NONE;
    }

    // ==================================================
    // COMPARAR XML
    // ==================================================

    private void compararXML(
            IDatabaseConnection connection,
            String archivoEsperado) throws Exception {

        InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream(archivoEsperado);

        if (input == null) {
            throw new IllegalStateException(
                    "No se encontró el XML: " + archivoEsperado);
        }

        IDataSet esperado = new FlatXmlDataSetBuilder()
                .setColumnSensing(true)
                .build(input);

        IDataSet actual = connection.createDataSet();

        Assertion.assertEquals(esperado, actual);

        input.close();
    }

    // ==================================================
    // INICIALIZACIÓN
    // ==================================================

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

    // ==================================================
    // CREATE USER
    // ==================================================

    @Test
    void createUserCaminoFelizTest() throws Exception {

        Usuario resultado = usuarioServicio.createUser(
                "Carlos Perez",
                "carlos@correo.com",
                "password789");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isGreaterThan(0);
        assertThat(resultado.getNombre()).isEqualTo("Carlos Perez");
        assertThat(resultado.getEmail()).isEqualTo("carlos@correo.com");
        assertThat(resultado.getPassword()).isEqualTo("password789");

        IDatabaseConnection connection = getConnection();

        try {

            compararXML(
                    connection,
                    "expected/usuario_despues_crear.xml");

        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void createUserEmailExistenteTest() throws Exception {

        Usuario resultado = usuarioServicio.createUser(
                "Juan Duplicado",
                "juan@correo.com",
                "otraclave99");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
        assertThat(resultado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(resultado.getPassword()).isEqualTo("password123");

        IDatabaseConnection connection = getConnection();

        try {

            compararXML(
                    connection,
                    "expected/usuario_despues_correo_existente.xml");

        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void createUserNombreInvalidoTest() {

        Usuario resultado = usuarioServicio.createUser(
                null,
                "nuevo@correo.com",
                "password123");

        assertThat(resultado).isNull();
    }

    @Test
    void createUserEmailInvalidoTest() {

        Usuario resultado = usuarioServicio.createUser(
                "Carlos",
                "correoInvalido",
                "password123");

        assertThat(resultado).isNull();
    }

    @Test
    void createUserPasswordInvalidoTest() {

        Usuario resultado = usuarioServicio.createUser(
                "Carlos",
                "carlos@correo.com",
                "123");

        assertThat(resultado).isNull();
    }

    // ==================================================
    // FIND ALL USERS
    // ==================================================

    @Test
    void findAllUsersConDatosTest() {

        List<Usuario> resultado = usuarioServicio.findAllUsers();

        assertThat(resultado).isNotNull();
        assertThat(resultado).hasSize(2);
    }

    // ==================================================
    // FIND USER BY EMAIL
    // ==================================================

    @Test
    void findUserByEmailExistenteTest() {

        Usuario resultado = usuarioServicio.findUserByEmail(
                "juan@correo.com");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
        assertThat(resultado.getEmail()).isEqualTo("juan@correo.com");
    }

    @Test
    void findUserByEmailNoExistenteTest() {

        Usuario resultado = usuarioServicio.findUserByEmail(
                "inexistente@correo.com");

        assertThat(resultado).isNull();
    }

    // ==================================================
    // FIND USER BY ID
    // ==================================================

    @Test
    void findUserByIdExistenteTest() {

        Usuario resultado = usuarioServicio.findUserById(1);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
    }

    @Test
    void findUserByIdNoExistenteTest() {

        Usuario resultado = usuarioServicio.findUserById(999);

        assertThat(resultado).isNull();
    }

    // ==================================================
    // UPDATE USER
    // ==================================================

    @Test
    void updateUserCaminoFelizTest() throws Exception {

        Usuario cambios = new Usuario(
                "Nombre Actualizado",
                "juan@correo.com",
                "nuevaclave99",
                1);

        Usuario resultado = usuarioServicio.updateUser(cambios);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Nombre Actualizado");
        assertThat(resultado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(resultado.getPassword()).isEqualTo("nuevaclave99");

        IDatabaseConnection connection = getConnection();

        try {

            compararXML(
                    connection,
                    "expected/usuario_despues_actualizar.xml");

        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void updateUserNoExistenteTest() {

        Usuario cambios = new Usuario(
                "Fantasma",
                "fantasma@correo.com",
                "password123",
                99);

        assertThatThrownBy(() -> usuarioServicio.updateUser(cambios))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("No existe un usuario con id: 99");
    }

    // ==================================================
    // DELETE USER
    // ==================================================

    @Test
    void deleteUserExistenteTest() throws Exception {

        boolean eliminado = usuarioServicio.deleteUser(1);

        assertThat(eliminado).isTrue();

        IDatabaseConnection connection = getConnection();

        try {

            compararXML(
                    connection,
                    "expected/usuario_despues_eliminar.xml");

        } finally {
            closeConnection(connection);
        }
    }

    @Test
    void deleteUserNoExistenteTest() throws Exception {

        boolean eliminado = usuarioServicio.deleteUser(999);

        assertThat(eliminado).isFalse();

        IDatabaseConnection connection = getConnection();

        try {

            compararXML(
                    connection,
                    "expected/usuario_despues_eliminar_no_existente.xml");

        } finally {
            closeConnection(connection);
        }
    }
}