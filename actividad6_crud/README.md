# Actividad 6 - POO 2026-2S: Interfaz gráfica y archivos de texto (CRUD)

Aplicación de escritorio en Java (Swing) para gestionar una agenda de contactos guardada en un archivo de texto.
El formulario tiene cuatro pestañas: **Create**, **Read**, **Update** y **Delete**.

Material guía: https://www.geeksforgeeks.org/java/file-handling-in-java-with-crud-operations/

## Autor
- Estudiante: Rafael Ortega Castillo
- Curso: Programación Orientada a Objetos 2026-2S, Universidad Nacional de Colombia
- Docente: Walter Hugo Arboleda Mazo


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

