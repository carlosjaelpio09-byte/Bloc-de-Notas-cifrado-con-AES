# Bloc de Notas Cifrado con AES

## Descripción del proyecto

El Bloc de Notas Cifrado con AES es un programa de escritorio desarrollado en Java que permite escribir, editar, guardar y abrir documentos de texto. Además, incorpora un mecanismo de cifrado mediante contraseña para proteger la información almacenada.

El objetivo principal es ofrecer una herramienta sencilla para tomar notas y mantener la información protegida mediante técnicas de criptografía.

## Objetivo

Desarrollar un programa de escritorio similar al Bloc de notas de Windows que permita realizar operaciones básicas de edición de texto y guardar documentos cifrados mediante el algoritmo AES-GCM, utilizando una contraseña para proteger su contenido.

## Integrantes del equipo

- Sarahí Esmeralda Fermán Ataxca
- María Grisel Caixba Herrera
- Carlos Jael Pio Comi

## Tecnologías utilizadas

- **Lenguaje de programación:** Java.
- **Interfaz gráfica:** Java Swing.
- **Algoritmo de cifrado:** AES-GCM.
- **Derivación de claves:** PBKDF2WithHmacSHA256.
- **Generación de valores aleatorios:** SecureRandom.
- **Codificación:** Base64.
- **Entorno de desarrollo:** Compatible con JDK 8 o superior.

## Funcionalidades principales

- Crear documentos nuevos.
- Escribir y editar texto.
- Abrir archivos de texto.
- Guardar documentos con extensión `.txt`.
- Guardar documentos cifrados con extensión `.aes`.
- Abrir documentos cifrados mediante una contraseña.
- Copiar, cortar y pegar texto.
- Deshacer y rehacer cambios.
- Seleccionar todo el contenido.
- Aumentar y disminuir el tamaño de letra.
- Validar la complejidad de las contraseñas.

## Requisitos de las contraseñas

Para cifrar un documento, la contraseña debe cumplir las siguientes condiciones:

- Tener mínimo 8 caracteres.
- Contener al menos una letra mayúscula.
- Contener al menos una letra minúscula.
- Contener al menos un número.
- Contener al menos un símbolo.

Si la contraseña no cumple estos requisitos, el programa no permite continuar con el cifrado.

## Funcionamiento del cifrado

El programa utiliza AES-GCM para proteger el contenido de los documentos.

El procedimiento es el siguiente:

1. El usuario escribe el contenido del documento.
2. Selecciona la opción para guardar cifrado.
3. Ingresa una contraseña que cumpla los requisitos.
4. El programa genera una sal aleatoria y un IV.
5. Mediante PBKDF2WithHmacSHA256 se deriva una clave AES a partir de la contraseña y la sal.
6. AES-GCM cifra el contenido.
7. El resultado se codifica mediante Base64 y se guarda con extensión `.aes`.

Para recuperar el documento, el usuario debe ingresar la contraseña correcta.

**Importante:** Base64 únicamente representa los datos en texto; la protección de la información la realiza AES-GCM.

## Estructura del proyecto

```text
BlocNotasAES/
│
├── BlocNotasAES.java
├── README.md
├── CONTRIBUTIONS.md
├── IA_BITACORA.md
└── .gitignore
```

## Requisitos para ejecutar el programa

- Tener instalado Java JDK 8 o superior.
- Contar con un editor de código o entorno de desarrollo compatible con Java.
- Tener el archivo `BlocNotasAES.java`.

## Compilación y ejecución

Abrir una terminal en la carpeta donde se encuentra el archivo y ejecutar:

**Compilar:**

```bash
javac BlocNotasAES.java
```

**Ejecutar:**

```bash
java BlocNotasAES
```

## Pruebas del programa

Se deben realizar las siguientes pruebas para comprobar el funcionamiento:

| Prueba | Resultado esperado |
|---|---|
| Crear y guardar un documento `.txt` | El archivo se guarda correctamente. |
| Cifrar un documento | Se genera un archivo `.aes`. |
| Abrir con contraseña correcta | Se recupera el contenido original. |
| Abrir con contraseña incorrecta | El programa rechaza el descifrado. |
| Modificar una copia del archivo cifrado | La autenticación detecta la alteración. |
| Ingresar una contraseña que no cumple los requisitos | El programa no permite continuar. |

Los resultados obtenidos deben registrarse después de ejecutar cada prueba.

## Seguridad

El programa utiliza diferentes mecanismos criptográficos:

- **AES-GCM:** proporciona cifrado y autenticación de los datos.
- **PBKDF2WithHmacSHA256:** permite derivar una clave a partir de la contraseña.
- **Salt:** valor aleatorio utilizado durante la derivación de la clave.
- **IV:** valor utilizado por AES-GCM para el proceso de cifrado.
- **SecureRandom:** genera valores aleatorios.

## Limitaciones

- Es un programa de escritorio que funciona localmente.
- No utiliza una base de datos ni requiere conexión a Internet.
- La recuperación de un documento cifrado depende de ingresar la contraseña correcta.
- Si se pierde la contraseña, no se puede recuperar el contenido mediante el funcionamiento normal del programa.

## Conclusión

El desarrollo de este proyecto permitió aplicar conocimientos de programación en Java y conceptos de seguridad informática. Mediante la implementación de AES-GCM y PBKDF2 se logró integrar un mecanismo para proteger documentos de texto utilizando contraseñas.

También permitió comprender la importancia de la confidencialidad e integridad de la información almacenada.

## Licencia

Proyecto académico desarrollado con fines educativos.
