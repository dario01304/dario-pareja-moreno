# Proyecto Java Maven - [Nombre del Proyecto]

Este proyecto es una plantilla base para comenzar a trabajar con aplicaciones Java utilizando Maven. Asegúrate de seguir las instrucciones para configurar tu entorno correctamente y entender cómo contribuir al proyecto.

## Tabla de Contenidos

- [Introducción](#introducción)
- [Requisitos](#requisitos)
- [Configuración del Entorno](#configuración-del-entorno)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Compilación y Ejecución](#compilación-y-ejecución)
- [Contribución](#contribución)
- [Licencia](#licencia)

---

## Introducción

Este es un proyecto base para aprender sobre el uso de **Java** y **Maven**. El objetivo familiarizarse con las buenas prácticas de desarrollo y gestionar dependencias utilizando Maven.

## Requisitos

Antes de comenzar, asegúrate de tener instalado lo siguiente en tu sistema:

- **Java 8+** (JDK) - Puedes descargarlo desde [Oracle](https://www.oracle.com/java/technologies/javase-jdk11-downloads.html) o [OpenJDK](https://openjdk.java.net/)
- **Maven** - Puedes instalar Maven siguiendo las instrucciones en su sitio oficial: [https://maven.apache.org/install.html](https://maven.apache.org/install.html)
- **IDE recomendada:** Visual Studio Code o cualquier editor de tu preferencia con soporte para Java.

## Configuración del Entorno

### 1. Instalar Java
Asegúrate de que tienes **Java 8** o una versión superior instalada. Puedes verificarlo con el siguiente comando:

```bash
java -version
```

### 2. Instalar Maven
Una vez que tengas Java instalado, puedes proceder con la instalación de Maven. Para verificar que Maven esté instalado correctamente, ejecuta el siguiente comando:

mvn -version

### 3. Configurar el IDE
Para trabajar con este proyecto, puedes usar cualquier IDE que soporte Java, como Visual Studio Code, IntelliJ IDEA, Eclipse, etc. Si estás usando Visual Studio Code, asegúrate de instalar las siguientes extensiones:

Java Extension Pack (de Microsoft)
Maven for Java

## Estructura del proyecto

```plaintext
[NombreDelProyecto]/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── ejemplo/
│                   └── App.java
├── pom.xml
├── target/
└── README.md
```

## Compilación y ejecución

Para compilar y ejecutar el proyecto, sigue estos pasos:

Abre una terminal en la raíz del proyecto.

Ejecuta el siguiente comando para compilar el proyecto:
```bash
mvn clean install
```
Para ejecutar la aplicación, usa el siguiente comando:
```bash
mvn exec:java
```

## Contribución

Si deseas contribuir a este proyecto, por favor sigue estos pasos:
- Haz un fork del repositorio.
- Crea una nueva rama (git checkout -b feature-nueva-funcionalidad).
- Realiza tus cambios y haz commit (git commit -am 'Agregué nueva funcionalidad').
- Empuja los cambios a tu fork (git push origin feature-nueva-funcionalidad).
- Crea un pull request.

## Licencia

Este proyecto está bajo la Licencia MIT - consulta el archivo LICENSE para más detalles.

## Servicio Externo de Tipo de Cambio (EUR/USD)

Para obtener el tipo de cambio en tiempo real al visualizar la información del pedido, la aplicación consume la API REST pública de **Exchange Rate API**:
- **Endpoint**: `https://open.er-api.com/v6/latest/EUR`
- **Mecanismo**: Mediante `java.net.http.HttpClient` se realiza una petición GET asíncrona/síncrona con *timeout* de 5 segundos. El objeto JSON recibido se procesa con `Jackson` (`ObjectMapper`) para extraer la propiedad `rates.USD`.
- **Respaldo (Fallback)**: En caso de falta de conectividad o fallo en la API, se aplica un valor por defecto (1.08) garantizando la estabilidad de la App.

## Manual de Uso de la Aplicación (v3.0.0)

1. **Listado y Consulta de Pedidos**:
   - Al iniciar la aplicación, el panel izquierdo (**Available Orders**) muestra todos los IDs de pedidos disponibles.
   - Puedes hacer clic directamente sobre cualquier ID de la lista o escribirlo en el campo **Order ID** y pulsar **Search** para visualizar su desglose de artículos y totales en EUR (€) y USD ($).

2. **Creación de un Nuevo Pedido**:
   - Pulsa el botón **Create Order** para abrir el formulario de alta.
   - Introduce un **Order ID** único (si el ID ya existe, la aplicación mostrará un aviso y impedirá duplicados).
   - Añade uno o varios artículos rellenando nombre, cantidad, precio unitario y descuento, pulsando **Add Article** por cada uno.
   - Pulsa **Save Order** para guardar el pedido en memoria y sobrescribir el fichero `orders.json`.

3. **Borrado de un Pedido**:
   - Selecciona un pedido de la lista lateral o búscalo por su ID y pulsa **Delete Order**.
   - Confirma la operación en el cuadro de diálogo. El pedido se eliminará de memoria y se actualizará `orders.json` de forma persistente.