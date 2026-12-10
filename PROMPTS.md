# Registro de Prompts — Portafolio de Pruebas

Este documento recopila los prompts reales utilizados durante esta sesión de trabajo para desarrollar, corregir y verificar el proyecto Maven de pruebas unitarias, de integración y funcionales.

> **Nota de transparencia:** En las secciones correspondientes a archivos que ya existían en el repositorio antes de iniciar esta sesión (como el modelo `Usuario`, los DAO, los servicios base, algunos XML esperados y la primera versión de `MernCrudUsuarioFunctionalTest.java`), no se inventan prompts previos; únicamente se documentan los prompts reales utilizados y registrados en esta actividad, identificando explícitamente cuáles corresponden a **desarrollo** y cuáles a **corrección**.

---

## 1. Desarrollo de la estructura del proyecto

### Prompt de corrección — Reorganización de la raíz del repositorio

```text
Analiza la estructura actual de mi proyecto Java Maven y corrige su organización.

La maestra exige que en la raíz del repositorio estén directamente:

- pom.xml
- src/
- .gitignore (opcional)
- README.md (opcional)

Actualmente mi proyecto tiene una carpeta llamada pruebas que contiene pom.xml y src.

Necesito que corrijas esto para que pom.xml y src queden directamente en la raíz del repositorio, sin una carpeta adicional que los contenga.

Instrucciones:
1. Conserva todo el código fuente.
2. Conserva todas las clases Java.
3. Conserva los archivos XML de pruebas.
4. Conserva las dependencias del pom.xml.
5. No dupliques carpetas.
6. No pierdas archivos.
7. No incluyas la carpeta target en el repositorio.
8. Verifica que Maven pueda reconocer el proyecto desde la nueva raíz.

Al terminar, muéstrame el árbol de directorios resultante.
```

**Resultado aplicado:** Se movieron `pom.xml`, `src/` y `.gitignore` desde `pruebas/` hacia la raíz `C:\Antigravity\`, se eliminó la carpeta intermedia `pruebas/` y se verificó que `target/` quedara excluida mediante `.gitignore`.

---

## 2. Desarrollo de clases Java

Las clases base del dominio y persistencia (`Usuario.java`, `IDAOUsuario.java`, `DAOUsuarioMySQL.java`, `LoginService.java` y `UsuarioServicio.java`) ya formaban parte del proyecto previo. Durante esta sesión se trabajó sobre el punto de entrada `App.java` con el siguiente prompt:

### Prompt de desarrollo — Inserción en base de datos desde `App.java`

```text
Quiero hacer un insert a la base de datos, desde el main de App.java
```

**Resultado aplicado:** Se implementó el método `main` de `src/main/java/com/fca/calidad/App.java` instanciando `DAOUsuarioMySQL` y `UsuarioServicio` para ejecutar `createUser(...)`, mostrando en consola el `id` generado en MySQL y manejando posibles errores de conexión/SQL.

---

## 3. Desarrollo de pruebas unitarias con Mockito

### Prompt de desarrollo — Creación inicial con `when-thenAnswer` y `HashMap`

```text
Crea las pruebas unitarias del C:\Antigravity\pruebas\src\main\java\com\fca\calidad\unitcrud\servicio\UsuarioServicio.java Empezando por el camino feliz de createUser, usa la estructura when-thenanswer, debes usar un hash map para representar la base de datos.
```

### Prompts de desarrollo — Casos específicos adicionales en su momento

```text
Quiero crear un caso de prueba cuando el correo ya sea existente para el metodo createUser y si ya esta creado solo dimelo
```

```text
Crea un caso de prueba para el metodo deletUser en donde muestres el camino feliz para verificar que se haya eliminado de manera correcta quiero que se refleje en el tamaño de la base de datos
```

### Prompt de corrección — Ajuste a exactamente 9 pruebas unitarias en `UsuarioServicioTest.java`

```text
Revisa y corrige las pruebas unitarias de mi proyecto.

Archivo principal:
src/test/java/com/fca/calidad/unitarias/unitcrud/servicio/UsuarioServicioTest.java

La maestra solicita EXACTAMENTE 9 pruebas unitarias utilizando Mockito para UsuarioServicio.

Las 9 pruebas obligatorias son:

1. Crear un usuario - camino feliz.
2. Crear usuario con correo que ya existe - no feliz.
3. Borrar usuario - camino feliz.
4. Borrar usuario que no existe - no feliz.
5. Actualizar password - camino feliz.
6. Actualizar password de usuario que no existe - no feliz.
7. Buscar usuario por email.
8. Buscar usuario por ID.
9. Buscar todos los usuarios.
```

**Resultado aplicado:** `UsuarioServicioTest.java` quedó con exactamente **9 `@Test`**, usando `mock(IDAOUsuario.class)`, un `HashMap<Integer, Usuario>` simulando la base de datos con `when(...).thenAnswer(...)`, aserciones Hamcrest/`assertThrows` y verificaciones `verify(...)`.

---

## 4. Desarrollo de pruebas de integración con DbUnit

### Prompt de desarrollo — Creación de la clase con `DBTestCase`

```text
Crea la clase de prueba de integracion en UsuarioServicioIT.java con DBUnit y DBTestCase
```

### Prompt de corrección — Ajuste a exactamente 5 pruebas de integración en `UsuarioServicioIT.java`

```text
Corrige las pruebas de integración de mi proyecto utilizando DbUnit.

Archivo:
src/test/java/com/fca/calidad/unitarias/unitcrud/servicio/UsuarioServicioIT.java

La maestra solicita EXACTAMENTE estas 5 pruebas:

1. Crear un usuario.
2. Borrar usuario.
3. Actualizar password.
4. Buscar usuario por email.
5. Buscar todos los usuarios.

REQUISITOS IMPORTANTES:
- Utilizar DbUnit.
- Las pruebas deben trabajar con la base de datos real configurada para el proyecto.
- Utilizar los archivos XML como datasets y resultados esperados.
- Las comparaciones deben realizarse utilizando archivos XML.
- No sustituir las comparaciones XML por simples aserciones de listas.
- Utilizar correctamente CLEAN_INSERT para preparar los datos.
- Verificar los resultados esperados después de cada operación.
- Mantener la estructura y configuración necesaria para DbUnit.
- No agregar pruebas adicionales.
```

**Resultado aplicado:** `UsuarioServicioIT.java` extiende `DBTestCase` (DbUnit 3.0.0), configura la conexión real a MySQL (`localhost:3306/calidadSoftware2026`) conforme a `DAOUsuarioMySQL.java`, prepara los datos con `DatabaseOperation.CLEAN_INSERT` y contiene exactamente **5 `@Test`**.

---

## 5. Comparación de archivos XML

El dataset inicial `usuario_dataset.xml` se creó al iniciar las pruebas de integración; los archivos XML de resultados esperados (`usuario_despues_crear.xml`, `usuario_despues_borrar.xml`, `usuario_despues_actualizar.xml`, `usuario_buscar_email.xml` y `usuario_buscar_todos.xml`) ya se encontraban en `src/test/resources/`.

La lógica de comparación contra esos archivos XML se corrigió con el **prompt de corrección de la sección 4**, aplicando:

- **`crearUsuarioTest`** → prepara con `usuario_dataset.xml` y compara contra `usuario_despues_crear.xml` usando `Assertion.assertEqualsIgnoreCols(..., "Usuario", new String[] { "id" })`.
- **`borrarUsuarioTest`** → prepara con `usuario_dataset.xml` y compara contra `usuario_despues_borrar.xml` usando `Assertion.assertEquals(...)`.
- **`actualizarPasswordTest`** → prepara con `usuario_dataset.xml` y compara contra `usuario_despues_actualizar.xml` usando `Assertion.assertEquals(...)`.
- **`buscarUsuarioPorEmailTest`** → prepara con `usuario_dataset.xml` y compara el objeto obtenido y la consulta SQL contra `usuario_buscar_email.xml` mediante `DefaultTable` + `createQueryTable` + `Assertion.assertEquals(...)`.
- **`buscarTodosLosUsuariosTest`** → prepara con `usuario_dataset.xml` y compara la lista obtenida y la tabla `Usuario` contra `usuario_buscar_todos.xml` mediante `DefaultTable` + `Assertion.assertEquals(...)`.

---

## 6. Pruebas funcionales con Selenium

### Prompt de desarrollo — Flujo `'Add New User'` con Selenium 4.54

```text
usa Selenium 4.54 con ChromeDriver para probar el flujo de registro ('Add New User') en https://mern-crud-mpfr.onrender.com/. El script debe ejecutar automáticamente escenarios: Caso 1: Crea un usuario nuevo con datos válidos.
```

### Prompt de revisión y validación — Confirmación de las 6 pruebas en `MernCrudUsuarioFunctionalTest.java`

```text
Revisa las pruebas funcionales de mi proyecto.

Archivo:
src/test/java/com/fca/calidad/funcionales/MernCrudUsuarioFunctionalTest.java

La maestra solicita EXACTAMENTE 6 pruebas funcionales utilizando Selenium.

Las pruebas deben cubrir:

1. Crear un usuario - camino feliz.
2. Crear usuario - no feliz con correo repetido.
3. Actualizar usuario - camino feliz.
4. Actualizar usuario - camino no feliz por correo inválido o formato incorrecto.
5. Borrar usuario.
6. Buscar usuario en la tabla.
```

**Resultado aplicado:** Se verificó que `MernCrudUsuarioFunctionalTest.java` contenga exactamente **6 `@Test`**, utilice `ChromeDriver` con esperas explícitas (`WebDriverWait`), no dependa de `Thread.sleep`, apunte a `https://mern-crud-mpfr.onrender.com/` y limpie en `@AfterEach` los usuarios creados.

---

## 7. Creación del esquema SQL

### Prompt de desarrollo — Generación de `src/test/resources/schema.sql`

```text
Necesito agregar el archivo schema.sql que solicita mi maestra.

Ubicación obligatoria:

src/test/resources/schema.sql

Instrucciones:

1. Analiza DAOUsuarioMySQL.java.
2. Identifica el nombre real de la tabla utilizada.
3. Identifica todas las columnas y sus tipos de datos.
4. Identifica la llave primaria y restricciones.
5. Genera el esquema SQL correspondiente a la base de datos que utiliza el proyecto.
6. No inventes columnas ni tablas.
7. No incluyas datos de prueba.
8. El archivo debe contener las instrucciones CREATE TABLE necesarias para crear el esquema.
```

**Resultado aplicado:** Se creó `src/test/resources/schema.sql` con la base `calidadSoftware2026` y la tabla `Usuario` (`id`, `nombre`, `email`, `password`), llave primaria en `id` (`AUTO_INCREMENT`) y restricción `UNIQUE` en `email`.

---

## 8. Configuración Maven

### Prompt de corrección — Actualización de `pom.xml`

```text
Revisa y corrige mi archivo pom.xml para que el proyecto Java Maven pueda compilar y ejecutar correctamente las pruebas.

Necesito conservar las dependencias necesarias para:

- JUnit 5.
- Mockito.
- Hamcrest.
- AssertJ.
- MySQL Connector/J.
- DbUnit.
- Selenium.

Requisitos:

1. Configura correctamente Maven Compiler.
2. Configura Surefire para las pruebas unitarias.
3. Configura Failsafe para las pruebas de integración cuyo nombre termina en IT.
4. Verifica que las pruebas funcionales puedan ejecutarse.
5. Conserva las versiones compatibles de las dependencias.
6. No elimines dependencias que realmente utiliza el código.
7. Evita configuraciones duplicadas.
8. Mantén el archivo pom.xml en la raíz del repositorio.
```

**Resultado aplicado:** Se actualizó `pom.xml` con `maven-compiler-plugin` (`3.14.1`, Java 23), `maven-surefire-plugin` (`3.6.1`, configurado para pruebas unitarias `*Test.java` excluyendo `*IT.java` y `*FunctionalTest.java`), `maven-failsafe-plugin` (`3.6.1`, configurado para `*IT.java` en `integration-test` y `verify`) y el perfil `funcionales` (`mvn test -Pfuncionales` o `mvn test -Dtest=MernCrudUsuarioFunctionalTest`), sin configuraciones duplicadas.

---

## 9. Corrección de errores

### Prompt de corrección — Depuración global para conservar exactamente 20 `@Test`

```text
Realiza una revisión de todas las clases de pruebas de mi proyecto.

La maestra únicamente solicita:

1. UsuarioServicioTest.java: exactamente 9 pruebas unitarias.
2. UsuarioServicioIT.java: exactamente 5 pruebas de integración.
3. MernCrudUsuarioFunctionalTest.java: exactamente 6 pruebas funcionales.

En mi proyecto también existen:
- LoginServiceTest.java
- AppTest.java

Revisa estas clases y elimina las pruebas adicionales que no forman parte de los requisitos.
```

### Errores reales identificados y corregidos durante la actividad

1. **Dependencias faltantes en `pom.xml` al inicio:** `DAOUsuarioMySQL` requería `com.mysql:mysql-connector-j` y las pruebas de integración requerían `org.dbunit:dbunit`; ambas se agregaron al `pom.xml`.
2. **Estructura anidada del repositorio:** `pom.xml` y `src/` estaban dentro de `pruebas/` en lugar de la raíz del repositorio.
3. **Exceso de clases y métodos `@Test`:** se eliminaron las clases `AppTest.java` y `LoginServiceTest.java` y los casos extra en `UsuarioServicioTest.java` y `UsuarioServicioIT.java`, dejando exactamente **20 `@Test`** (`9 + 5 + 6`).
4. **Rutas y datos inconsistentes en `UsuarioServicioIT.java`:** apuntaban a una subcarpeta `expected/` inexistente y a nombres de archivo distintos; además `actualizarPasswordTest` enviaba un nombre distinto al definido en `usuario_despues_actualizar.xml`, y la comparación incluía todas las tablas del esquema en lugar de acotarse a `Usuario` (e ignorar `id` autogenerado en la inserción).
5. **Configuración desactualizada de plugins Maven:** `maven-surefire-plugin:2.22.1` no daba soporte nativo a JUnit 6.0.3 / Java 23 y no existía configuración de `maven-failsafe-plugin` ni separación para pruebas funcionales; se actualizó `pom.xml` a `3.14.1` (Compiler) y `3.6.1` (Surefire y Failsafe).
6. **Limitación detectada en la verificación dentro del entorno sandbox:** la descarga inicial de los nuevos plugins Maven (`3.14.1` y `3.6.1`) requiere conexión a Internet y escritura en el repositorio local `.m2`, por lo que `mvn test` / `mvn verify` deben ejecutarse desde una terminal local con acceso a red y MySQL activo (`localhost:3306`).
