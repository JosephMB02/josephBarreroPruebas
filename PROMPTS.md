Portafolio de Prompts - Pruebas de Software
Repositorio: https://github.com/JosephMB02/josephBarreroPruebas.git
1. Pruebas Unitarias (Mockito) - UsuarioServicioTest.java
1. Crear usuario - Camino feliz
Crea la clase de pruebas unitarias UsuarioServicioTest.java para @UsuarioServicio.java usando Mockito. Empieza con el caso de prueba del camino feliz para createUser, utilizando una estructura when-thenAnswer con un HashMap en memoria para simular la base de datos y verificar que el usuario se guarde y retorne con su ID generado.

2. Crear usuario - Camino no feliz (correo existente)
Agrega un caso de prueba unitario en UsuarioServicioTest.java para el metodo createUser cuando el correo electronico ya existe en el HashMap simulado. Comprueba que no se cree un registro duplicado y que se maneje correctamente el escenario no feliz sin alterar el tamano del HashMap.

3. Borrar usuario - Camino feliz
Agrega un caso de prueba unitario para el metodo deleteUser en el camino feliz. Registra previamente un usuario en el HashMap simulado, ejecuta deleteUser con su ID y verifica que retorne true, que el usuario sea eliminado y que disminuya el tamano del HashMap.

4. Borrar usuario - Camino no feliz (no existe)
Agrega un caso de prueba unitario para el metodo deleteUser cuando se intenta eliminar un usuario cuyo ID no existe en el HashMap simulado. Verifica que el metodo retorne false, que el tamano del HashMap permanezca igual y que no se ejecute deleteById en el DAO mockeado.

5. Actualizar password - Camino feliz
Agrega un caso de prueba unitario para el metodo updateUser en el camino feliz. Registra previamente un usuario en el HashMap simulado y actualiza su nombre y password con valores validos usando el mismo ID. Verifica que los nuevos datos se reflejen en el HashMap y que el tamano permanezca igual.



6. Actualizar password - Camino no feliz (no existe)
Agrega un caso de prueba unitario para el metodo updateUser cuando se intenta actualizar un usuario cuyo ID no existe en el HashMap simulado. Comprueba que se lance la excepcion IllegalArgumentException y que el HashMap permanezca sin modificaciones.

7. Buscar por email
Agrega un caso de prueba unitario para el metodo findUserByEmail en el camino feliz. Busca por correo electronico a un usuario registrado previamente en el HashMap simulado y verifica que retorne el usuario correcto con todos sus datos.

8. Buscar por ID
Agrega un caso de prueba unitario para el metodo findUserById en el camino feliz. Busca por ID a un usuario registrado previamente en el HashMap simulado y verifica que retorne el usuario correcto y coincidan sus atributos.

9. Buscar todos
Agrega un caso de prueba unitario para el metodo findAllUsers en el camino feliz. Agrega varios usuarios al HashMap simulado y verifica que el metodo retorne una lista con todos los usuarios registrados y que el tamano coincida con los registros almacenados.

2. Pruebas de Integracion (DBUnit + MySQL) - UsuarioServicioIntegrationTest.java
Configuracion inicial y esquema de base de datos (schema.sql)
Crea la clase UsuarioServicioIntegrationTest.java extendiendo DBTestCase para probar @UsuarioServicio.java contra la base de datos real MySQL (calidadSoftware2026) usando DAOUsuarioMySQL y DBUnit. Configura el dataset inicial usuario_dataset.xml con Juan Perez (ID 1, juan@correo.com) y Ana Lopez (ID 2, ana@correo.com), y genera en src/test/resources/schema.sql el DDL CREATE TABLE de la tabla Usuario.

1. Crear un usuario (comparando XML)
Implementa en UsuarioServicioIntegrationTest.java la prueba de integracion createUserDebeInsertarEnBaseDeDatosYRetornarUsuarioConIdGenerado(). Parte del estado inicial usuario_dataset.xml, inserta a Carlos Perez (carlos@correo.com, password789) mediante UsuarioServicio y compara la tabla real Usuario en MySQL contra el archivo esperado usuario_despues_crear.xml.

2. Borrar usuario (comparando XML)
Implementa en UsuarioServicioIntegrationTest.java la prueba de integracion deleteUserDebeEliminarRegistroDeBaseDeDatosCuandoIdExiste(). Parte de usuario_dataset.xml, elimina el usuario con ID 1 mediante deleteUser(1), verifica que retorne true y compara el estado final de la tabla real Usuario contra usuario_despues_borrar.xml.

3. Actualizar password (comparando XML)
Implementa en UsuarioServicioIntegrationTest.java la prueba de integracion updateUserDebeActualizarPasswordEnBaseDeDatos(). Parte de usuario_dataset.xml, actualiza unicamente el password de Juan Perez (ID 1) a nuevoPassword999 mediante updateUser() y compara la tabla real Usuario contra usuario_despues_actualizar.xml comprobando que ID, nombre y email permanezcan intactos.

4. Buscar por email (comparando XML)
Implementa en UsuarioServicioIntegrationTest.java la prueba de integracion findUserByEmailDebeRetornarJuanPerezCuandoCorreoExiste(). Parte de usuario_dataset.xml, consulta el correo juan@correo.com mediante findUserByEmail() usando el DAO real en MySQL y valida sus datos contra usuario_buscar_email.xml.

5. Buscar todos (comparando XML)
Implementa en UsuarioServicioIntegrationTest.java la prueba de integracion findAllUsersDebeRetornarTodosLosUsuariosDeLaBaseDeDatos(). Parte de usuario_dataset.xml, ejecuta findAllUsers() contra MySQL y compara el estado de la tabla real Usuario contra usuario_buscar_todos.xml verificando los 2 registros existentes.

3. Pruebas Funcionales (Selenium WebDriver) - MernCrudUsuarioFunctionalTest.java
1. Crear un usuario - Camino feliz
Crea la clase MernCrudUsuarioFunctionalTest.java utilizando Selenium WebDriver sobre https://mern-crud-mpfr.onrender.com/. Implementa el metodo crearUsuarioCaminoFeliz() que abra el formulario Add New, registre un usuario con datos validos y correo unico, y compruebe que el nuevo registro aparezca correctamente en la tabla.



2. Crear usuario - Camino no feliz con correo repetido
Agrega en MernCrudUsuarioFunctionalTest.java el metodo crearUsuarioConCorreoRepetido() utilizando Selenium WebDriver. Registra primero un usuario valido, intenta crear un segundo usuario utilizando exactamente el mismo correo electronico y comprueba que la aplicacion muestre el mensaje de error y no duplique el registro en la tabla.

3. Actualizar usuario - Camino feliz
Agrega en MernCrudUsuarioFunctionalTest.java el metodo actualizarUsuarioCaminoFeliz() utilizando Selenium WebDriver. Localiza un usuario existente en la tabla, abre la opcion Edit, modifica sus datos con informacion valida y comprueba que los cambios se guarden y se reflejen en la tabla.

4. Actualizar usuario - Camino no feliz (correo invalido, formato incorrecto)
Agrega en MernCrudUsuarioFunctionalTest.java el metodo actualizarUsuarioConCorreoInvalido() utilizando Selenium WebDriver. Edita un usuario existente ingresando un correo electronico con formato invalido, intenta guardar y comprueba que el sistema rechace la actualizacion y mantenga sin cambios los datos originales en la tabla.

5. Borrar usuario
Agrega en MernCrudUsuarioFunctionalTest.java el metodo borrarUsuarioExistente() utilizando Selenium WebDriver. Localiza un usuario de prueba en la tabla, ejecuta la accion Delete, confirma la eliminacion en el modal y verifica que el registro desaparezca de la tabla.

6. Buscar usuario en la tabla
Agrega en MernCrudUsuarioFunctionalTest.java el metodo buscarUsuarioEnTabla() utilizando Selenium WebDriver. Localiza un usuario registrado en la tabla de https://mern-crud-mpfr.onrender.com/ y comprueba que su nombre, correo electronico, edad y genero coincidan exactamente con los datos esperados.

6. **Limitación detectada en la verificación dentro del entorno sandbox:** la descarga inicial de los nuevos plugins Maven (`3.14.1` y `3.6.1`) requiere conexión a Internet y escritura en el repositorio local `.m2`, por lo que `mvn test` / `mvn verify` deben ejecutarse desde una terminal local con acceso a red y MySQL activo (`localhost:3306`).
