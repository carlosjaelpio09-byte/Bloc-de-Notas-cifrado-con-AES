// Importaciones para trabajar con archivos
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

// Importaciones para el cifrado
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

// Importaciones para la interfaz gráfica
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.undo.UndoManager;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class BlocNotasAES extends JFrame {

    // Variables utilizadas para configurar el cifrado
    static final String FORMATO = "BLOC_AES";
    static final int ITERACIONES = 120000;
    static final int CLAVE = 256;
    static final int SAL = 16;
    static final int IV = 12;

    // Variables utilizadas por el bloc de notas
    JTextArea texto;
    File archivoActual;
    boolean modificado = false;
    boolean cargando = false;
    UndoManager undoManager = new UndoManager();
    // Generador de números aleatorios seguros
    SecureRandom random = new SecureRandom();
    // Constructor del programa
    public BlocNotasAES() {
        // Configuración de la ventana principal
        setTitle("Bloc de Notas Cifrado con AES");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        // Crear el área donde el usuario escribirá sus notas
        texto = new JTextArea();
        // Permitir saltos automáticos de línea
        texto.setLineWrap(true);
        // Ajustar los saltos de línea por palabras
        texto.setWrapStyleWord(true);
        // Configurar la fuente del bloc de notas
        texto.setFont(new Font("Arial", Font.PLAIN, 16));
        // Agregar barra de desplazamiento al área de texto
        add(new JScrollPane(texto), BorderLayout.CENTER);
        // Crear la barra de menú
        JMenuBar barra = new JMenuBar();
        // Crear el menú Archivo
        JMenu archivo = new JMenu("Archivo");
        // Crear las opciones del menú Archivo
        JMenuItem nuevo = new JMenuItem("Nuevo");
        JMenuItem abrir = new JMenuItem("Abrir");
        JMenuItem guardar = new JMenuItem("Guardar");
        JMenuItem guardarComo = new JMenuItem("Guardar como");
        JMenuItem guardarAES = new JMenuItem("Guardar cifrado AES");
        JMenuItem abrirAES = new JMenuItem("Abrir cifrado AES");
        JMenuItem salir = new JMenuItem("Salir");
        // Configurar las acciones de cada opción
        nuevo.addActionListener(e -> nuevo());
        abrir.addActionListener(e -> abrir());
        guardar.addActionListener(e -> guardar());
        guardarComo.addActionListener(e -> guardarComo());
        guardarAES.addActionListener(e -> guardarAES());
        abrirAES.addActionListener(e -> abrirAES());
        salir.addActionListener(e -> cerrar());
        // Agregar las opciones al menú Archivo
        archivo.add(nuevo);
        archivo.add(abrir);
        archivo.add(guardar);
        archivo.add(guardarComo);
        archivo.addSeparator();
        archivo.add(guardarAES);
        archivo.add(abrirAES);
        archivo.addSeparator();
        archivo.add(salir);
        // Crear el menú Edición
        JMenu edicion = new JMenu("Edición");
        // Crear las opciones de edición
        JMenuItem deshacer = new JMenuItem("Deshacer");
        JMenuItem rehacer = new JMenuItem("Rehacer");
        JMenuItem copiar = new JMenuItem("Copiar");
        JMenuItem cortar = new JMenuItem("Cortar");
        JMenuItem pegar = new JMenuItem("Pegar");
        JMenuItem seleccionar = new JMenuItem("Seleccionar todo");
        // Configurar las acciones de edición
        deshacer.addActionListener(e -> {
            // Comprobar si existe una acción para deshacer
            if (undoManager.canUndo()) {
                undoManager.undo();
            }
        });
        rehacer.addActionListener(e -> {

            // Comprobar si existe una acción para rehacer
            if (undoManager.canRedo()) {
                undoManager.redo();
            }
        });
        // Copiar texto seleccionado
        copiar.addActionListener(e -> texto.copy());
        // Cortar texto seleccionado
        cortar.addActionListener(e -> texto.cut());
        // Pegar texto
        pegar.addActionListener(e -> texto.paste());
        // Seleccionar todo el contenido
        seleccionar.addActionListener(e -> texto.selectAll());
        // Agregar las opciones al menú Edición
        edicion.add(deshacer);
        edicion.add(rehacer);
        edicion.addSeparator();
        edicion.add(copiar);
        edicion.add(cortar);
        edicion.add(pegar);
        edicion.add(seleccionar);
        // Crear el menú Formato
        JMenu formato = new JMenu("Formato");
        // Crear opciones para cambiar el tamaño de letra
        JMenuItem aumentar = new JMenuItem("Aumentar letra");
        JMenuItem disminuir = new JMenuItem("Disminuir letra");
        // Aumentar el tamaño de letra
        aumentar.addActionListener(e -> {
            // Obtener el tamaño actual
            int tamaño = texto.getFont().getSize();
            // Aumentar dos puntos
            texto.setFont(
                texto.getFont().deriveFont((float) (tamaño + 2))
            );
        });
        // Disminuir el tamaño de letra
        disminuir.addActionListener(e -> {
            // Obtener el tamaño actual
            int tamaño = texto.getFont().getSize();
            // Evitar que la letra sea demasiado pequeña
            if (tamaño > 8) {
                texto.setFont(
                    texto.getFont().deriveFont((float) (tamaño - 2))
                );
            }
        });

        // Agregar las opciones del menú Formato
        formato.add(aumentar);
        formato.add(disminuir);
        // Agregar todos los menús a la barra
        barra.add(archivo);
        barra.add(edicion);
        barra.add(formato);
        // Mostrar la barra de menú
        setJMenuBar(barra);
        // Detectar cuando el usuario modifica el texto
        texto.getDocument().addDocumentListener(new DocumentListener() {

            // Detectar cuando se agrega texto
            public void insertUpdate(DocumentEvent e) {
                cambio();
            }
            // Detectar cuando se elimina texto
            public void removeUpdate(DocumentEvent e) {
                cambio();
            }
            // Detectar cambios en el documento
            public void changedUpdate(DocumentEvent e) {
                cambio();
            }
        });
        // Registrar las acciones para deshacer y rehacer
        texto.getDocument().addUndoableEditListener(
            e -> undoManager.addEdit(e.getEdit())
        );
        // Controlar cuando se cierra la ventana
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                // Ejecutar el método para cerrar
                cerrar();
            }
        });
    }
    // Este bloque marca el documento como modificado
    void cambio() {

        // Solo marcar cambios si no se está cargando un archivo
        if (!cargando) {
            modificado = true;
        }
    }
    // Este bloque crea un documento nuevo
    void nuevo() {

        // Verificar si existen cambios sin guardar
        if (!confirmarCambios()) {
            return;
        }
        // Indicar que se está cargando información
        cargando = true;
        // Limpiar el área de texto
        texto.setText("");
        // Quitar el archivo actual
        archivoActual = null;
        // Indicar que no existen cambios
        modificado = false;
        // Finalizar la carga
        cargando = false;
        // Actualizar el título
        actualizarTitulo();
    }
    // Este bloque permite abrir archivos de texto normales
    void abrir() {
        // Verificar cambios antes de abrir otro archivo
        if (!confirmarCambios()) {
            return;
        }
        // Crear selector de archivos
        JFileChooser fc = new JFileChooser();
        // Mostrar ventana para seleccionar archivo
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            cargando = true;
            // Leer el contenido del archivo como UTF-8
            String contenido = new String(
                Files.readAllBytes(
                    fc.getSelectedFile().toPath()
                ),
                StandardCharsets.UTF_8
            );
            // Mostrar el contenido en el bloc
            texto.setText(contenido);
            archivoActual = fc.getSelectedFile();
            modificado = false;
            actualizarTitulo();

        } catch (Exception ex) {
            // Mostrar mensaje de error
            JOptionPane.showMessageDialog(
                this,
                "No se pudo abrir el archivo.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {

            // Finalizar la carga
            cargando = false;
        }
    }
    // Este bloque guarda un archivo de texto normal
    void guardar() {

        // Si no existe archivo, utilizar Guardar como
        if (archivoActual == null) {
            guardarComo();
            return;
        }
        try {
            // Guardar el contenido como UTF-8
            Files.write(
                archivoActual.toPath(),
                texto.getText().getBytes(StandardCharsets.UTF_8)
            );
            // Indicar que el archivo ya está guardado
            modificado = false;
            actualizarTitulo();
            JOptionPane.showMessageDialog(
                this,
                "Archivo guardado correctamente."
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo guardar el archivo.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    // Este bloque permite guardar un archivo con otro nombre
    void guardarComo() {
        // Crear selector de archivos
        JFileChooser fc = new JFileChooser();

        // Mostrar ventana para elegir ubicación
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {

            // Obtener el archivo seleccionado
            archivoActual = fc.getSelectedFile();
            // Guardar el contenido como UTF-8
            Files.write(
                archivoActual.toPath(),
                texto.getText().getBytes(StandardCharsets.UTF_8)
            );
            // Indicar que no existen cambios
            modificado = false;
            actualizarTitulo();
            JOptionPane.showMessageDialog(
                this,
                "Archivo guardado correctamente."
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo guardar el archivo.",
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Este bloque valida que la contraseña cumpla los requisitos
    static boolean contraseñaValida(String contraseña) {
        boolean longitud = contraseña.length() >= 8;
        boolean mayuscula = contraseña.matches(".*[A-Z].*");
        boolean minuscula = contraseña.matches(".*[a-z].*");
        boolean numero = contraseña.matches(".*[0-9].*");
        boolean simbolo = contraseña.matches(
            ".*[^a-zA-Z0-9].*"
        );

        // La contraseña debe cumplir todos los requisitos
        return longitud
                && mayuscula
                && minuscula
                && numero
                && simbolo;
    }
    // Este bloque solicita la contraseña y muestra sus requisitos
    char[] pedirContraseña() {
        // Crear campo para escribir la contraseña
        JPasswordField campo = new JPasswordField();
        // Crear panel para mostrar los requisitos
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        // Crear mensaje con las condiciones
        JLabel mensaje = new JLabel(
            "<html>"
            + "<b>La contraseña debe contener:</b><br>"
            + "• Mínimo 8 caracteres<br>"
            + "• Una letra MAYÚSCULA<br>"
            + "• Una letra minúscula<br>"
            + "• Un número<br>"
            + "• Un símbolo"
            + "</html>"
        );
        // Agregar el mensaje y el campo de contraseña
        panel.add(mensaje, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);

        // Mostrar la ventana de contraseña
        int resultado = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Contraseña para cifrar",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        // Si el usuario cancela, terminar
        if (resultado != JOptionPane.OK_OPTION) {
            return null;
        }
        // Obtener la contraseña
        char[] contraseña = campo.getPassword();
        // Convertir temporalmente la contraseña a String
        String textoContraseña = new String(contraseña);
        // Comprobar que la contraseña sea válida
        if (!contraseñaValida(textoContraseña)) {
            // Mostrar mensaje de error
            JOptionPane.showMessageDialog(
                this,
                "La contraseña NO cumple los requisitos.\n\n"
                + "Debe tener:\n"
                + "✓ Mínimo 8 caracteres\n"
                + "✓ Una mayúscula\n"
                + "✓ Una minúscula\n"
                + "✓ Un número\n"
                + "✓ Un símbolo",
                "Contraseña no válida",
                JOptionPane.ERROR_MESSAGE
            );
            // Limpiar la contraseña de memoria
            Arrays.fill(contraseña, '\0');
            // No permitir continuar
            return null;
        }
        // Devolver la contraseña válida
        return contraseña;
    }
    // Este bloque genera la clave AES utilizando PBKDF2
    static SecretKey clave(char[] contraseña, byte[] sal)
            throws Exception {
        // Crear la configuración de PBKDF2
        PBEKeySpec spec = new PBEKeySpec(
            contraseña,
            sal,
            ITERACIONES,
            CLAVE
        );
        // Crear PBKDF2 utilizando SHA-256
        SecretKeyFactory factory =
            SecretKeyFactory.getInstance(
                "PBKDF2WithHmacSHA256"
            );
        // Generar los bytes de la clave
        byte[] bytes =
            factory.generateSecret(spec).getEncoded();
        // Limpiar la contraseña utilizada
        spec.clearPassword();
        // Convertir los bytes en una clave AES
        return new SecretKeySpec(bytes, "AES");
    }
    // Este bloque cifra y guarda el archivo utilizando AES-GCM
    void guardarAES() {
        // Solicitar la contraseña
        char[] contraseña = pedirContraseña();
        // Si no existe una contraseña válida, terminar
        if (contraseña == null) {
            return;
        }
        // Crear selector de archivos
        JFileChooser fc = new JFileChooser();
        // Proponer el nombre del archivo cifrado
        fc.setSelectedFile(new File("documento.aes"));
        // Mostrar ventana para seleccionar ubicación
        if (fc.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            // Limpiar la contraseña
            Arrays.fill(contraseña, '\0');

            return;
        }
        try {
            // Crear una sal aleatoria
            byte[] sal = new byte[SAL];
            // Generar la sal utilizando SecureRandom
            random.nextBytes(sal);
            // Crear un IV aleatorio
            byte[] iv = new byte[IV];
            // Generar el IV utilizando SecureRandom
            random.nextBytes(iv);
            // Generar la clave AES a partir de la contraseña
            SecretKey claveAES =
                clave(contraseña, sal);
            // Crear el cifrador AES-GCM
            Cipher cipher =
                Cipher.getInstance(
                    "AES/GCM/NoPadding"
                );
            // Configurar AES-GCM para cifrar
            cipher.init(
                Cipher.ENCRYPT_MODE,
                claveAES,
                new GCMParameterSpec(128, iv)
            );
            // Convertir el texto a bytes
            byte[] textoOriginal =
                texto.getText()
                     .getBytes(StandardCharsets.UTF_8);
            // Cifrar el contenido
            byte[] cifrado =
                cipher.doFinal(textoOriginal);
            // Crear memoria temporal
            ByteArrayOutputStream memoria =
                new ByteArrayOutputStream();
            // Crear estructura para guardar los datos
            DataOutputStream out =
                new DataOutputStream(memoria);
            // Guardar el identificador del formato
            out.writeUTF(FORMATO);
            // Guardar la versión del archivo
            out.writeInt(1);
            // Guardar la sal
            out.writeInt(sal.length);
            out.write(sal);
            // Guardar el IV
            out.writeInt(iv.length);
            out.write(iv);
            // Guardar el contenido cifrado
            out.writeInt(cifrado.length);
            out.write(cifrado);
            // Finalizar la escritura
            out.close();
            // Convertir los datos binarios a Base64
            String base64 =
                Base64.getEncoder()
                      .encodeToString(
                          memoria.toByteArray()
                      );

            // Guardar el contenido Base64 en el archivo .aes
            Files.write(
                fc.getSelectedFile().toPath(),
                base64.getBytes(StandardCharsets.UTF_8)
            );
            // Indicar que el archivo ya está guardado
            modificado = false;

            // Mostrar mensaje de confirmación
            JOptionPane.showMessageDialog(
                this,
                "Archivo cifrado correctamente.\n\n"
                + "Se guardó como archivo .aes."
            );

        } catch (Exception ex) {
            // Mostrar mensaje si ocurre un error
            JOptionPane.showMessageDialog(
                this,
                "No se pudo cifrar el archivo.\n"
                + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {
            // Limpiar la contraseña de memoria
            Arrays.fill(contraseña, '\0');
        }
    }
    // Este bloque abre y descifra un archivo .aes
    void abrirAES() {
        // Crear selector de archivos
        JFileChooser fc = new JFileChooser();
        // Seleccionar el archivo cifrado
        if (fc.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {

            return;
        }
        // Solicitar la contraseña
        char[] contraseña = pedirContraseña();
        // Si no existe una contraseña válida, terminar
        if (contraseña == null) {
            return;
        }
        try {
            // Leer el archivo como texto UTF-8
            String base64 =
                new String(
                    Files.readAllBytes(
                        fc.getSelectedFile().toPath()
                    ),
                    StandardCharsets.UTF_8
                );
            // Convertir Base64 nuevamente a datos binarios
            byte[] datos =
                Base64.getDecoder().decode(base64);
            // Crear lector para los datos
            DataInputStream in =
                new DataInputStream(
                    new ByteArrayInputStream(datos)
                );
            // Leer el identificador del formato
            String formato = in.readUTF();
            // Verificar que sea un archivo válido
            if (!FORMATO.equals(formato)) {
                throw new Exception(
                    "El archivo no tiene un formato válido."
                );
            }
            // Leer la versión
            int version = in.readInt();
            // Verificar que la versión sea compatible
            if (version != 1) {
                throw new Exception(
                    "Versión de archivo no compatible."
                );
            }
            // Leer el tamaño de la sal
            int tamañoSal = in.readInt();
            // Crear espacio para la sal
            byte[] sal = new byte[tamañoSal];
            // Leer la sal
            in.readFully(sal);
            // Leer el tamaño del IV
            int tamañoIV = in.readInt();
            // Crear espacio para el IV
            byte[] iv = new byte[tamañoIV];
            // Leer el IV
            in.readFully(iv);
            // Leer el tamaño del contenido cifrado
            int tamañoCifrado = in.readInt();
            // Crear espacio para el contenido cifrado
            byte[] cifrado =
                new byte[tamañoCifrado];
            // Leer el contenido cifrado
            in.readFully(cifrado);
            // Generar nuevamente la clave AES
            SecretKey claveAES =
                clave(contraseña, sal);
            // Crear el cifrador AES-GCM
            Cipher cipher =
                Cipher.getInstance(
                    "AES/GCM/NoPadding"
                );
            // Configurar AES-GCM para descifrar
            cipher.init(
                Cipher.DECRYPT_MODE,
                claveAES,
                new GCMParameterSpec(128, iv)
            );
            // Descifrar el contenido
            byte[] original =
                cipher.doFinal(cifrado);
            // Convertir los datos recuperados a texto
            String contenido =
                new String(
                    original,
                    StandardCharsets.UTF_8
                );
            // Indicar que se está cargando información
            cargando = true;
            // Mostrar el contenido recuperado
            texto.setText(contenido);
            // Guardar el archivo actual
            archivoActual = fc.getSelectedFile();
            modificado = false;
            cargando = false;
            actualizarTitulo();
            // Mostrar mensaje de confirmación
            JOptionPane.showMessageDialog(
                this,
                "Archivo descifrado correctamente."
            );
        } catch (Exception ex) {
            // Mostrar mensaje cuando la contraseña es incorrecta
            // o el archivo fue alterado
            JOptionPane.showMessageDialog(
                this,
                "No se pudo descifrar el archivo.\n\n"
                + "Posibles causas:\n"
                + "• Contraseña incorrecta.\n"
                + "• El archivo fue alterado.\n"
                + "• El archivo está dañado.",
                "Error de descifrado",
                JOptionPane.ERROR_MESSAGE
            );

        } finally {

            // Limpiar la contraseña de memoria
            Arrays.fill(contraseña, '\0');
        }
    }
    // Este bloque actualiza el título de la ventana
    void actualizarTitulo() {
        // Obtener el nombre del archivo
        String nombre =
            archivoActual == null
            ? "Sin título"
            : archivoActual.getName();
        // Agregar un asterisco si existen cambios
        if (modificado) {
            nombre += " *";
        }
        // Mostrar el nombre del archivo en la ventana
        setTitle(
            "Bloc de Notas Cifrado con AES - " + nombre
        );
    }
    // Este bloque pregunta si se desean guardar los cambios
    boolean confirmarCambios() {
        // Si no existen cambios, continuar
        if (!modificado) {
            return true;
        }
        // Mostrar ventana de confirmación
        int opcion = JOptionPane.showConfirmDialog(
            this,
            "Hay cambios sin guardar.\n"
            + "¿Desea guardar antes de continuar?",
            "Cambios sin guardar",
            JOptionPane.YES_NO_CANCEL_OPTION
        );
        // Cancelar la operación
        if (opcion == JOptionPane.CANCEL_OPTION) {
            return false;
        }
        // Guardar los cambios si se selecciona Sí
        if (opcion == JOptionPane.YES_OPTION) {
            // Guardar el archivo
            guardar();
            // Comprobar si todavía existen cambios
            return !modificado;
        }
        // Continuar sin guardar
        return true;
    }
    // Este bloque cierra el programa
    void cerrar() {
        // Verificar si existen cambios sin guardar
        if (!confirmarCambios()) {
            return;
        }
        // Finalizar el programa
        System.exit(0);
    }
    // Este bloque inicia la aplicación
    public static void main(String[] args) {

        // Ejecutar la interfaz gráfica
        SwingUtilities.invokeLater(() -> {
            // Crear una instancia del programa
            BlocNotasAES programa =
                new BlocNotasAES();
            // Mostrar la ventana
            programa.setVisible(true);
        });
    }
}