# Llanquihue Tour – Evaluación Final Transversal

## Autor

**Claudio Alejandro Azócar Salgado**  
Carrera: Analista Programador Computacional  
Asignatura: Desarrollo Orientado a Objetos I  
Semana: 9 – Evaluación Final Transversal

## Descripción

Prototipo modular desarrollado en Java para apoyar la digitalización de Llanquihue Tour. El sistema administra clientes, guías, colaboradores externos, vehículos, paquetes turísticos, itinerarios y reservas. También controla cupos para evitar sobreventas y permite consultar, buscar y cancelar reservas.

## Principios de Programación Orientada a Objetos aplicados

- **Encapsulamiento:** atributos privados, validaciones, getters y setters.
- **Herencia:** `Cliente`, `GuiaTuristico` y `ColaboradorExterno` heredan de `Persona`.
- **Abstracción:** `Persona` es una clase abstracta.
- **Composición:** una persona contiene una `Direccion`; un `PaqueteTuristico` contiene actividades, guía, vehículo y proveedor; una `Reserva` contiene un cliente y un paquete.
- **Polimorfismo:** las entidades se almacenan en una colección `List<Registrable>`.
- **Interfaces:** las entidades implementan `Registrable` directa o indirectamente.
- **Sobrescritura:** se utilizan `@Override`, `toString()` y `mostrarResumen()`.
- **Sobrecarga:** constructores y métodos como `agregarEntidad` poseen distintas versiones.
- **Excepciones personalizadas:** `RutInvalidoException`, `CupoInsuficienteException` y `EntidadNoEncontradaException`.

## Colecciones utilizadas

- `ArrayList`: mantiene entidades, paquetes y reservas en orden.
- `HashMap`: permite búsquedas rápidas por RUT, patente o código.
- `ArrayDeque`: funciona como pila para mostrar las operaciones más recientes.

## Estructura del proyecto

```text
LlanquihueTourApp/
├── src/
│   ├── app/
│   │   └── Main.java
│   ├── data/
│   │   ├── GestorEntidades.java
│   │   └── GestorTurismo.java
│   ├── exception/
│   │   ├── CupoInsuficienteException.java
│   │   ├── EntidadNoEncontradaException.java
│   │   └── RutInvalidoException.java
│   ├── model/
│   │   ├── ActividadTuristica.java
│   │   ├── Cliente.java
│   │   ├── ColaboradorExterno.java
│   │   ├── Direccion.java
│   │   ├── EstadoReserva.java
│   │   ├── GuiaTuristico.java
│   │   ├── PaqueteTuristico.java
│   │   ├── Persona.java
│   │   ├── Registrable.java
│   │   ├── Reserva.java
│   │   └── Vehiculo.java
│   ├── service/
│   │   ├── CargadorEntidadesCSV.java
│   │   ├── CargadorPaquetesTXT.java
│   │   └── CargadorReservasTXT.java
│   ├── ui/
│   │   └── LlanquihueTourGUI.java
│   └── util/
│       └── Validador.java
├── resources/
│   ├── entidades.csv
│   ├── paquetes.txt
│   └── reservas.txt
├── dist/
│   └── LlanquihueTourApp.jar
├── ejecutar.bat
├── ejecutar_consola.bat
└── README.md
```

## Funcionalidades

1. Carga de datos desde archivos `.csv` y `.txt`.
2. Registro de clientes, guías, colaboradores y vehículos.
3. Registro de paquetes turísticos e itinerarios.
4. Creación de reservas con código automático.
5. Validación de disponibilidad y cupos.
6. Prevención de duplicados y sobreventas.
7. Cancelación de reservas.
8. Búsqueda global por RUT, nombre, patente, destino o código.
9. Listado diferenciado mediante polimorfismo e `instanceof`.
10. Estadísticas de entidades, reservas y ventas confirmadas.
11. Historial de las últimas operaciones.

## Cómo ejecutar en IntelliJ IDEA

1. Descomprimir el proyecto.
2. Abrir IntelliJ IDEA.
3. Seleccionar **File > Open**.
4. Elegir la carpeta `LlanquihueTourApp`.
5. Esperar a que IntelliJ reconozca el proyecto y el JDK.
6. Verificar que `src` aparezca como **Sources Root** y `resources` como **Resources Root**.
7. Abrir `src/app/Main.java`.
8. Presionar el triángulo verde junto al método `main`.
9. Seleccionar **Run 'Main.main()'**.

La clase principal correcta es:

```text
app.Main
```

## Ejecución rápida en Windows

Con Java instalado, ejecutar:

```text
ejecutar.bat
```

Para probar únicamente por consola:

```text
ejecutar_consola.bat
```

## Ejecución manual desde terminal

### Windows

```bat
mkdir out
for /r src %f in (*.java) do @echo %f >> fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
del fuentes.txt
java -Dfile.encoding=UTF-8 -cp out app.Main
```

### Modo consola

```bat
java -Dfile.encoding=UTF-8 -cp out app.Main --solo-consola
```

### Búsqueda desde consola

```bat
java -Dfile.encoding=UTF-8 -cp out app.Main --solo-consola --buscar=Puerto
```

## Ejecución del archivo JAR

```bat
java -Dfile.encoding=UTF-8 -jar dist\LlanquihueTourApp.jar
```

Modo consola:

```bat
java -Dfile.encoding=UTF-8 -jar dist\LlanquihueTourApp.jar --solo-consola
```

## Archivos de datos

### `entidades.csv`

Contiene clientes, guías, colaboradores externos y vehículos.

### `paquetes.txt`

Contiene paquetes turísticos y actividades del itinerario.

### `reservas.txt`

Contiene reservas asociadas a clientes y paquetes existentes.

Las líneas iniciadas con `#` son comentarios y no se cargan.

## Evidencia para la rúbrica

| Criterio | Evidencia principal |
|---|---|
| Organización en paquetes | Carpetas `app`, `data`, `exception`, `model`, `service`, `ui` y `util` |
| Principios de POO | Clases del paquete `model` y composición entre objetos |
| Colecciones y archivos | `GestorEntidades`, `GestorTurismo` y clases `Cargador...` |
| Herencia, interfaces y polimorfismo | `Persona`, `Registrable`, `List<Registrable>` y `instanceof` |
| Documentación | JavaDoc, nombres descriptivos y este README |
| Funcionalidades | Menú de la interfaz gráfica y control de reservas/cupos |
| Video | Guion incluido en `GUION_VIDEO.md` |
