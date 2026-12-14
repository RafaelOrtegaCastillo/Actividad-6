# Actividad 6 - POO 2026-2S: Interfaz gráfica y archivos de texto (CRUD)

Aplicación de escritorio en Java (Swing) para gestionar una agenda de contactos guardada en un archivo de texto.
El formulario tiene cuatro pestañas: **Create**, **Read**, **Update** y **Delete**.

Material guía: https://www.geeksforgeeks.org/java/file-handling-in-java-with-crud-operations/

## Autor
- Estudiante: Rafael Ortega Castillo
- Curso: Programación Orientada a Objetos 2026-2S, Universidad Nacional de Colombia
- Docente: Walter Hugo Arboleda Mazo

## Requisitos
- JDK 17 o superior (probado con JDK 21).

## Compilar y ejecutar
Desde la carpeta `actividad6_crud`:

```bash
javac -encoding UTF-8 -d out src/actividad6/*.java
java -cp out actividad6.VentanaContactos
```

Por defecto el archivo es `friendsContact.txt` en la carpeta desde donde se ejecuta el programa.
Se puede indicar otra ruta como argumento:

```bash
java -cp out actividad6.VentanaContactos C:/datos/agenda.txt
```

## Formato del archivo
Cada contacto ocupa una línea con el formato `Nombre!Número`:

```
abc!1111111111
José Muñoz!3001234567
```

## Operaciones (pestañas)
| Pestaña | Operación | Descripción |
|---------|-----------|-------------|
| Create | Crear | Agrega un contacto. No se permite repetir el nombre (sin distinguir mayúsculas) ni el número. |
| Read | Leer | Muestra todos los contactos en una tabla. Permite buscar por nombre o por número. |
| Update | Actualizar | Cambia el número de un contacto existente. Permite cargar el número actual antes de cambiarlo. |
| Delete | Eliminar | Elimina un contacto por nombre, previa confirmación. |

## Reglas de validación
- **Nombre:** obligatorio, máximo 50 caracteres y sin el carácter `!` (es el separador del archivo).
- **Número:** obligatorio, solo dígitos y entre 7 y 15 dígitos.

## Estructura del proyecto
```
actividad6_crud/
├── README.md
└── src/actividad6/
    ├── Contacto.java               # Modelo: nombre y número, con validaciones
    ├── RepositorioContactos.java   # Operaciones CRUD sobre el archivo de texto
    └── VentanaContactos.java       # Interfaz gráfica con las cuatro pestañas
```

## Decisiones de implementación
- **Archivo reconstruido completo en cada escritura:** las operaciones de crear, actualizar y eliminar leen todo el
  archivo, hacen el cambio en memoria y lo escriben en un archivo temporal (`friendsContact.txt.tmp`), que luego
  reemplaza al original. Así, un error a mitad de la escritura no deja el archivo corrupto.
- **UTF-8 en lugar de RandomAccessFile:** el material guía usa `RandomAccessFile.readLine()`, que interpreta los bytes
  como ISO-8859-1 y dañaría los nombres con tildes o ñ. Por eso se usa `BufferedReader`/`Files` con UTF-8.
- **Correcciones frente al código del material guía:**
  - El material compara cadenas con `==`; aquí se usa `equals` y `equalsIgnoreCase`.
  - El material usa una variable `inputName` que no está declarada en su código de actualización y eliminación; aquí
    cada operación recibe el nombre como parámetro.
  - La búsqueda de duplicados en el material usa `||` con el número, lo que puede bloquear la actualización de un
    contacto con su propio número; aquí se excluye el contacto que se está modificando.

## Pruebas realizadas
Se verificaron con un programa de pruebas independiente las operaciones de creación, lectura, actualización y
eliminación, junto con las validaciones de nombre y número y el manejo de duplicados (20 casos, todos correctos).
