import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class biblioteca {
    
    // Clases del modelo
    static class Libro {
        private String isbn;
        private String titulo;
        private String autor;
        private String editorial;
        private int año;
        private boolean disponible;
        public transient int coincidencias; // Para búsqueda avanzada
        
        public Libro(String isbn, String titulo, String autor, String editorial, int año) {
            this.isbn = isbn;
            this.titulo = titulo;
            this.autor = autor;
            this.editorial = editorial;
            this.año = año;
            this.disponible = true;
        }
        
        // Getters y setters
        public String getIsbn() { return isbn; }
        public String getTitulo() { return titulo; }
        public String getAutor() { return autor; }
        public String getEditorial() { return editorial; }
        public int getAño() { return año; }
        public boolean isDisponible() { return disponible; }
        public void setDisponible(boolean disponible) { this.disponible = disponible; }
    }
    
    // Lista para almacenar libros
    private static List<Libro> libros = new ArrayList<>();
    
    // 🔥 SISTEMA DE NOTIFICACIONES
    static class NotificadorBiblioteca {
        private static Timer timerNotificaciones;
        private static JTextArea areaNotificaciones;
        private static int notificacionCount = 0;
        
        public static void iniciarNotificaciones(JTextArea areaResultados) {
            areaNotificaciones = areaResultados;
            
            // Crear timer que se ejecuta cada 45 segundos (45000 ms)
            timerNotificaciones = new Timer(45000, e -> {
                verificarNotificaciones();
            });
            
            timerNotificaciones.setInitialDelay(10000); // Primera notificación a los 10 segundos
            timerNotificaciones.start();
            
            mostrarMensajeInicial();
        }
        
        private static void verificarNotificaciones() {
            new Thread(() -> {
                try {
                    // Simular procesamiento en segundo plano
                    Thread.sleep(1500);
                    
                    // Generar notificaciones basadas en el estado real de los libros
                    List<String> notificaciones = generarNotificacionesReales();
                    
                    // Mostrar notificaciones en el EDT
                    SwingUtilities.invokeLater(() -> {
                        if (!notificaciones.isEmpty()) {
                            mostrarNotificaciones(notificaciones);
                        }
                    });
                    
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
        
        private static List<String> generarNotificacionesReales() {
            List<String> notificaciones = new ArrayList<>();
            notificacionCount++;
            
            // 1. Notificación de libros populares
            if (notificacionCount % 2 == 0) {
                notificaciones.add("**Libros más buscados**: 'Effective Java' y 'Head First Java'");
            }
            
            // 2. Notificación de disponibilidad
            long disponibles = libros.stream().filter(Libro::isDisponible).count();
            long total = libros.size();
            
            if (disponibles < total * 0.5) {
                notificaciones.add("**Solo " + disponibles + " de " + total + " libros disponibles**");
            }
            
            // 3. Notificación de mantenimiento del sistema
            if (notificacionCount % 3 == 0) {
                notificaciones.add("**Recordatorio**: Realizar backup de la base de datos");
            }
            
            // 4. Notificación de nuevos libros sugeridos
            if (notificacionCount % 4 == 0) {
                notificaciones.add("**Sugerencia**: Considere agregar libros de Python y C++");
            }
            
            // 5. Notificación de estadísticas
            if (notificacionCount % 5 == 0) {
                String libroMasAntiguo = libros.stream()
                    .min(Comparator.comparingInt(Libro::getAño))
                    .map(Libro::getTitulo)
                    .orElse("N/A");
                notificaciones.add("**Estadística**: Libro más antiguo: '" + libroMasAntiguo + "'");
            }
            
            return notificaciones;
        }
        
        private static void mostrarNotificaciones(List<String> notificaciones) {
            StringBuilder mensaje = new StringBuilder();
            mensaje.append("**NOTIFICACIONES DEL SISTEMA**\n");
            mensaje.append("═══════════════════════════════\n\n");
            
            for (String notificacion : notificaciones) {
                mensaje.append("• ").append(notificacion).append("\n");
            }
            
            mensaje.append("\n─────────────────────────────\n");
            mensaje.append("Próxima verificación en 45 segundos\n\n");
            
            // Preservar el contenido anterior si existe
            String contenidoAnterior = areaNotificaciones.getText();
            if (!contenidoAnterior.startsWith("**NOTIFICACIONES DEL SISTEMA**")) {
                areaNotificaciones.setText(mensaje.toString() + contenidoAnterior);
            } else {
                areaNotificaciones.setText(mensaje.toString());
            }
        }
        
        private static void mostrarMensajeInicial() {
            String mensajeInicial = "**SISTEMA DE NOTIFICACIONES ACTIVADO**\n" +
                                   "══════════════════════════════════════\n\n" +
                                   "• Las notificaciones se verificarán automáticamente\n" +
                                   "• Intervalo: cada 45 segundos\n" +
                                   "• Próxima verificación en: 45 segundos\n\n" +
                                   "──────────────────────────────────────\n\n";
            
            areaNotificaciones.setText(mensajeInicial + areaNotificaciones.getText());
        }
        
        public static void detenerNotificaciones() {
            if (timerNotificaciones != null) {
                timerNotificaciones.stop();
                areaNotificaciones.setText("Notificaciones desactivadas\n\n" + areaNotificaciones.getText());
            }
        }
    }
    
    // 🔥 BÚSQUEDA EN TIEMPO REAL
    static class BuscadorTiempoReal {
        private static Timer timerBusqueda;
        private static String ultimaBusqueda = "";
        private static boolean busquedaActiva = false;
        
        public static void configurarBusquedaTiempoReal(JTextField campoBusqueda, JTextArea areaResultados) {
            // Configurar timer con delay de 400ms después de escribir
            timerBusqueda = new Timer(400, e -> {
                String textoActual = campoBusqueda.getText().trim();
                
                if (!textoActual.equals(ultimaBusqueda) && !textoActual.isEmpty()) {
                    ultimaBusqueda = textoActual;
                    ejecutarBusquedaTiempoReal(textoActual, areaResultados);
                } else if (textoActual.isEmpty() && busquedaActiva) {
                    // Si se borra el texto, mostrar mensaje
                    areaResultados.setText("Escriba para buscar en tiempo real...");
                    busquedaActiva = false;
                }
            });
            
            timerBusqueda.setRepeats(false); // Solo se ejecuta una vez por trigger
            
            // Configurar el DocumentListener para el campo de búsqueda
            campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    programarBusqueda();
                }
                
                @Override
                public void removeUpdate(DocumentEvent e) {
                    programarBusqueda();
                }
                
                @Override
                public void changedUpdate(DocumentEvent e) {
                    programarBusqueda();
                }
                
                private void programarBusqueda() {
                    if (timerBusqueda != null) {
                        timerBusqueda.restart();
                    }
                }
            });
            
            // Configurar tooltip y estilo
            campoBusqueda.setToolTipText("Búsqueda en tiempo real - Escriba para buscar automáticamente");
            campoBusqueda.setBackground(new Color(255, 255, 240)); // Fondo ligeramente amarillo
        }
        
        private static void ejecutarBusquedaTiempoReal(String termino, JTextArea areaResultados) {
            busquedaActiva = true;
            
            SwingWorker<String, Void> worker = new SwingWorker<>() {
                @Override
                protected String doInBackground() throws Exception {
                    // Pequeña simulación de procesamiento
                    Thread.sleep(100);
                    
                    // Búsqueda optimizada
                    return realizarBusquedaEficiente(termino);
                }
                
                @Override
                protected void done() {
                    try {
                        String resultado = get();
                        
                        // Solo actualizar si la búsqueda sigue siendo relevante
                        if (busquedaActiva && termino.equals(ultimaBusqueda)) {
                            areaResultados.setText(resultado);
                            
                            // Efecto visual sutil para confirmar búsqueda
                            efectoBusquedaCompletada(areaResultados);
                        }
                        
                    } catch (Exception ex) {
                        if (busquedaActiva) {
                            areaResultados.setText("Error en búsqueda: " + ex.getMessage());
                        }
                    }
                }
            };
            
            // Mostrar indicador de búsqueda
            areaResultados.setText("Buscando: \"" + termino + "\"...");
            worker.execute();
        }
        
        private static String realizarBusquedaEficiente(String termino) {
            if (termino.length() < 2) {
                return "Continue escribiendo... (mínimo 2 caracteres)";
            }
            
            StringBuilder resultado = new StringBuilder();
            resultado.append("**BÚSQUEDA EN TIEMPO REAL**\n");
            resultado.append("Término: \"").append(termino).append("\"\n");
            resultado.append("══════════════════════════════\n\n");
            
            String terminoLower = termino.toLowerCase();
            List<Libro> encontrados = new ArrayList<>();
            
            // Búsqueda con prioridad
            for (Libro libro : libros) {
                int coincidencias = calcularCoincidencias(libro, terminoLower);
                if (coincidencias > 0) {
                    libro.coincidencias = coincidencias; // Temporal para ordenar
                    encontrados.add(libro);
                }
            }
            
            // Ordenar por relevancia
            encontrados.sort((a, b) -> Integer.compare(b.coincidencias, a.coincidencias));
            
            if (encontrados.isEmpty()) {
                resultado.append("No se encontraron coincidencias\n\n");
                resultado.append("Sugerencias:\n");
                resultado.append("• Verifique la ortografía\n");
                resultado.append("• Use términos más generales\n");
                resultado.append("• Intente buscar por autor o ISBN\n");
            } else {
                resultado.append("Se encontraron ").append(encontrados.size())
                       .append(" libro(s)\n\n");
                
                for (int i = 0; i < Math.min(encontrados.size(), 5); i++) {
                    Libro libro = encontrados.get(i);
                    resultado.append("📗 ").append(libro.getTitulo()).append("\n");
                    resultado.append("   👤 ").append(libro.getAutor()).append("\n");
                    resultado.append("   🏷  ").append(libro.getIsbn()).append("\n");
                    resultado.append("   ").append(libro.isDisponible() ? "Disponible" : "Prestado").append("\n\n");
                }
                
                if (encontrados.size() > 5) {
                    resultado.append("... y ").append(encontrados.size() - 5).append(" más\n\n");
                }
            }
            
            resultado.append("─────────────────────────────\n");
            resultado.append("Búsqueda en tiempo real activa\n");
            
            return resultado.toString();
        }
        
        private static int calcularCoincidencias(Libro libro, String terminoLower) {
            int coincidencias = 0;
            
            // Ponderaciones para diferentes campos
            if (libro.getTitulo().toLowerCase().contains(terminoLower)) {
                coincidencias += 3; // Mayor peso para título
            }
            if (libro.getAutor().toLowerCase().contains(terminoLower)) {
                coincidencias += 2; // Peso medio para autor
            }
            if (libro.getIsbn().toLowerCase().contains(terminoLower)) {
                coincidencias += 4; // Máximo peso para ISBN (búsqueda exacta)
            }
            if (libro.getEditorial().toLowerCase().contains(terminoLower)) {
                coincidencias += 1; // Menor peso para editorial
            }
            
            return coincidencias;
        }
        
        private static void efectoBusquedaCompletada(JTextArea areaResultados) {
            Timer efecto = new Timer(100, new ActionListener() {
                int count = 0;
                Color original = areaResultados.getBackground();
                
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (count < 2) {
                        areaResultados.setBackground(count % 2 == 0 ? 
                            new Color(230, 255, 230) : original); // Verde muy claro
                        count++;
                    } else {
                        ((Timer)e.getSource()).stop();
                        areaResultados.setBackground(original);
                    }
                }
            });
            efecto.start();
        }
    }
    
    public static void main(String[] args) {
        // Agregar libros de ejemplo ampliados
        
        // 📖 LIBROS DE PROGRAMACIÓN
        libros.add(new Libro("978-0134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", 2018));
        libros.add(new Libro("978-1449370820", "Java Concurrency in Practice", "Brian Goetz", "Addison-Wesley", 2006));
        libros.add(new Libro("978-0596009205", "Head First Java", "Kathy Sierra", "O'Reilly", 2005));
        libros.add(new Libro("978-1491952023", "Python Crash Course", "Eric Matthes", "No Starch Press", 2019));
        libros.add(new Libro("978-0135957059", "The Rust Programming Language", "Steve Klabnik", "No Starch Press", 2019));
        libros.add(new Libro("978-0201633610", "Design Patterns", "Erich Gamma", "Addison-Wesley", 1994));
        libros.add(new Libro("978-0132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", 2008));
        libros.add(new Libro("978-0137081073", "The Clean Coder", "Robert C. Martin", "Prentice Hall", 2011));
        
        // 🔬 CIENCIA Y DIVULGACIÓN
        libros.add(new Libro("978-8498923638", "Breves respuestas a las grandes preguntas", "Stephen Hawking", "Crítica", 2018));
        libros.add(new Libro("978-8491990525", "El gen egoísta", "Richard Dawkins", "Salvat", 2017));
        libros.add(new Libro("978-8483066862", "Sapiens: De animales a dioses", "Yuval Noah Harari", "Debate", 2014));
        libros.add(new Libro("978-8418117014", "Homo Deus: Breve historia del mañana", "Yuval Noah Harari", "Debate", 2016));
        libros.add(new Libro("978-6077477106", "El universo en una cáscara de nuez", "Stephen Hawking", "Critica", 2018));
        libros.add(new Libro("978-8499927023", "Cosmos", "Carl Sagan", "Planeta", 2017));
        
        // 🎭 LITERATURA CLÁSICA
        libros.add(new Libro("978-8491053553", "Cien años de soledad", "Gabriel García Márquez", "Penguin Random House", 2017));
        libros.add(new Libro("978-8420471833", "Don Quijote de la Mancha", "Miguel de Cervantes", "Penguin Clásicos", 2015));
        libros.add(new Libro("978-8466338421", "1984", "George Orwell", "Debolsillo", 2019));
        libros.add(new Libro("978-8497593794", "Un mundo feliz", "Aldous Huxley", "Debolsillo", 2014));
        libros.add(new Libro("978-8420412149", "Crimen y castigo", "Fiódor Dostoyevski", "Alianza Editorial", 2016));
        libros.add(new Libro("978-8466337165", "Orgullo y prejuicio", "Jane Austen", "Penguin Clásicos", 2017));
        libros.add(new Libro("978-8491053805", "Rayuela", "Julio Cortázar", "Penguin Random House", 2017));
        
        // 📈 NEGOCIOS Y ECONOMÍA
        libros.add(new Libro("978-0062457714", "El libro de la estrategia", "Robert Greene", "Océano", 2018));
        libros.add(new Libro("978-1644731083", "Padre rico, padre pobre", "Robert Kiyosaki", "Aguilar", 2019));
        libros.add(new Libro("978-1644732073", "Los 7 hábitos de la gente altamente efectiva", "Stephen Covey", "Paidós", 2020));
        libros.add(new Libro("978-1644732097", "Piense y hágase rico", "Napoleon Hill", "Obelisco", 2019));
        libros.add(new Libro("978-1644732103", "El hombre más rico de Babilonia", "George S. Clason", "Aguilar", 2019));
        
        // 🧠 PSICOLOGÍA Y DESARROLLO PERSONAL
        libros.add(new Libro("978-8418117038", "Inteligencia emocional", "Daniel Goleman", "Kairos", 2020));
        libros.add(new Libro("978-8499088042", "El poder de los hábitos", "Charles Duhigg", "Urano", 2019));
        libros.add(new Libro("978-8418117090", "Fluir (Flow)", "Mihaly Csikszentmihalyi", "Kairos", 2020));
        libros.add(new Libro("978-8491111247", "El sutil arte de que te importe un carajo", "Mark Manson", "Planeta", 2018));
        
        // 🌍 CIENCIA FICCIÓN Y FANTASÍA
        libros.add(new Libro("978-8497594869", "Fundación", "Isaac Asimov", "Debolsillo", 2019));
        libros.add(new Libro("978-8445005640", "Dune", "Frank Herbert", "Nova", 2020));
        libros.add(new Libro("978-8466354568", "Ready Player One", "Ernest Cline", "Salamandra", 2018));
        libros.add(new Libro("978-8498009948", "Juego de Tronos", "George R. R. Martin", "Gigamesh", 2019));
        libros.add(new Libro("978-8417347916", "El nombre del viento", "Patrick Rothfuss", "Plaza & Janés", 2020));
        libros.add(new Libro("978-8466338117", "El hobbit", "J.R.R. Tolkien", "Minotauro", 2019));
        
        // 🔍 MISTERIO Y SUSPENSO
        libros.add(new Libro("978-8466337172", "El código Da Vinci", "Dan Brown", "Umbriel", 2018));
        libros.add(new Libro("978-8423356438", "La chica del tren", "Paula Hawkins", "Planeta", 2019));
        libros.add(new Libro("978-8466337158", "Asesinato en el Orient Express", "Agatha Christie", "Molino", 2017));
        
        // 📱 TECNOLOGÍA E INNOVACIÓN
        libros.add(new Libro("978-8466348079", "Elon Musk: Tesla, SpaceX y la búsqueda de un futuro fantástico", "Ashlee Vance", "Peninsula", 2020));
        libros.add(new Libro("978-8423429989", "Steve Jobs", "Walter Isaacson", "Debate", 2019));
        libros.add(new Libro("978-8423430541", "Los innovadores", "Walter Isaacson", "Debate", 2020));
        
        // 🎨 ARTE Y DISEÑO
        libros.add(new Libro("978-8417347954", "Historia del arte", "E.H. Gombrich", "Phaidon", 2019));
        libros.add(new Libro("978-8417070371", "El diseño de lo cotidiano", "Don Norman", "Nerea", 2018));
        
        crearInterfaz();
    }
    
    private static void crearInterfaz() {
        JFrame frame = new JFrame("Sistema de Gestión de Biblioteca");
        frame.setSize(700, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(new Color(245, 245, 245));
        
        // Panel principal con borde
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panelPrincipal.setBackground(new Color(245, 245, 245));
        
        // Título
        JLabel titulo = new JLabel("SISTEMA DE BIBLIOTECA CON HILOS", JLabel.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setForeground(new Color(0, 51, 102));
        panelPrincipal.add(titulo, BorderLayout.NORTH);
        
        // Panel de formulario
        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 10, 10));
        panelFormulario.setBackground(new Color(245, 245, 245));
        
        // Campos de texto
        JTextField txtISBN = new JTextField();
        JTextField txtTitulo = new JTextField();
        JTextField txtAutor = new JTextField();
        JTextField txtEditorial = new JTextField();
        JTextField txtAño = new JTextField();
        
        // Personalizar campos de texto
        Font fontCampos = new Font("Arial", Font.PLAIN, 14);
        txtISBN.setFont(fontCampos);
        txtTitulo.setFont(fontCampos);
        txtAutor.setFont(fontCampos);
        txtEditorial.setFont(fontCampos);
        txtAño.setFont(fontCampos);
        
        // Botones principales
        JButton btnAgregar = new JButton("Agregar Libro");
        JButton btnBuscar = new JButton("Buscar Libro");
        JButton btnListar = new JButton("Listar Todos");
        JButton btnLimpiar = new JButton("Limpiar Campos");
        
        // Personalizar botones
        Color colorBoton = new Color(0, 102, 204);
        Color colorTextoBoton = Color.WHITE;
        
        for (JButton boton : new JButton[]{btnAgregar, btnBuscar, btnListar, btnLimpiar}) {
            boton.setBackground(colorBoton);
            boton.setForeground(colorTextoBoton);
            boton.setFont(new Font("Arial", Font.BOLD, 12));
            boton.setFocusPainted(false);
        }
        
        // Agregar componentes al formulario
        panelFormulario.add(new JLabel("ISBN:"));
        panelFormulario.add(txtISBN);
        panelFormulario.add(new JLabel("Título:"));
        panelFormulario.add(txtTitulo);
        panelFormulario.add(new JLabel("Autor:"));
        panelFormulario.add(txtAutor);
        panelFormulario.add(new JLabel("Editorial:"));
        panelFormulario.add(txtEditorial);
        panelFormulario.add(new JLabel("Año:"));
        panelFormulario.add(txtAño);
        panelFormulario.add(new JLabel("")); // Espacio vacío
        panelFormulario.add(btnAgregar);
        
        // Área de texto para resultados
        JTextArea areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        areaResultados.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaResultados.setBackground(new Color(240, 240, 240));
        areaResultados.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        JScrollPane scrollResultados = new JScrollPane(areaResultados);
        scrollResultados.setPreferredSize(new Dimension(500, 250));
        
        // Panel de botones principales
        JPanel panelBotones = new JPanel(new FlowLayout());
        panelBotones.setBackground(new Color(245, 245, 245));
        panelBotones.add(btnBuscar);
        panelBotones.add(btnListar);
        panelBotones.add(btnLimpiar);
        
        // 🔥 PANEL DE CONTROL DE HILOS
        JPanel panelControl = new JPanel(new FlowLayout());
        panelControl.setBackground(new Color(245, 245, 245));
        panelControl.setBorder(BorderFactory.createTitledBorder("Sistema de Hilos"));
        
        JButton btnActivarNotificaciones = new JButton("🔔 Activar Notificaciones");
        JButton btnDesactivarNotificaciones = new JButton("🔕 Desactivar Notificaciones");
        JButton btnBusquedaAvanzada = new JButton("⚡ Configurar Búsqueda");
        
        // Estilo de botones de control
        Color colorNotificacion = new Color(255, 165, 0); // Naranja
        btnActivarNotificaciones.setBackground(colorNotificacion);
        btnActivarNotificaciones.setForeground(Color.WHITE);
        btnDesactivarNotificaciones.setBackground(Color.GRAY);
        btnDesactivarNotificaciones.setForeground(Color.WHITE);
        btnBusquedaAvanzada.setBackground(new Color(0, 150, 0));
        btnBusquedaAvanzada.setForeground(Color.WHITE);
        
        for (JButton boton : new JButton[]{btnActivarNotificaciones, btnDesactivarNotificaciones, btnBusquedaAvanzada}) {
            boton.setFont(new Font("Arial", Font.BOLD, 11));
            boton.setFocusPainted(false);
        }
        
        panelControl.add(btnActivarNotificaciones);
        panelControl.add(btnDesactivarNotificaciones);
        panelControl.add(btnBusquedaAvanzada);
        
        // Agregar componentes al panel principal
        panelPrincipal.add(panelFormulario, BorderLayout.CENTER);
        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
        
        // Agregar al frame
        frame.add(panelPrincipal, BorderLayout.NORTH);
        frame.add(panelControl, BorderLayout.CENTER);
        frame.add(scrollResultados, BorderLayout.SOUTH);
        
        // 🔥 CONFIGURAR BÚSQUEDA EN TIEMPO REAL
        BuscadorTiempoReal.configurarBusquedaTiempoReal(txtTitulo, areaResultados);
        
        // 🔥 EVENTOS PARA BOTONES DE HILOS
        btnActivarNotificaciones.addActionListener(e -> {
            NotificadorBiblioteca.iniciarNotificaciones(areaResultados);
            btnActivarNotificaciones.setEnabled(false);
            btnDesactivarNotificaciones.setEnabled(true);
        });
        
        btnDesactivarNotificaciones.addActionListener(e -> {
            NotificadorBiblioteca.detenerNotificaciones();
            btnActivarNotificaciones.setEnabled(true);
            btnDesactivarNotificaciones.setEnabled(false);
        });
        
        btnBusquedaAvanzada.addActionListener(e -> {
            // Cambiar entre campos de búsqueda
            String[] opciones = {"Título", "Autor", "ISBN", "Editorial"};
            String seleccion = (String) JOptionPane.showInputDialog(
                frame,
                "Seleccione campo para búsqueda en tiempo real:",
                "Configurar Búsqueda",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                "Título"
            );
            
            if (seleccion != null) {
                JTextField campoBusqueda = null;
                switch(seleccion) {
                    case "Título": campoBusqueda = txtTitulo; break;
                    case "Autor": campoBusqueda = txtAutor; break;
                    case "ISBN": campoBusqueda = txtISBN; break;
                    case "Editorial": campoBusqueda = txtEditorial; break;
                }
                
                if (campoBusqueda != null) {
                    BuscadorTiempoReal.configurarBusquedaTiempoReal(campoBusqueda, areaResultados);
                    areaResultados.setText("⚡ Búsqueda en tiempo real configurada en: " + seleccion);
                }
            }
        });
        
        // 🔥 PROGRAMACIÓN ORIENTADA A EVENTOS - KEY EVENTS
        KeyAdapter adaptadorTeclado = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                Component fuente = (Component) e.getSource();
                
                // Navegación con ENTER
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (fuente == txtISBN) txtTitulo.requestFocus();
                    else if (fuente == txtTitulo) txtAutor.requestFocus();
                    else if (fuente == txtAutor) txtEditorial.requestFocus();
                    else if (fuente == txtEditorial) txtAño.requestFocus();
                    else if (fuente == txtAño) btnAgregar.requestFocus();
                    else if (fuente == btnAgregar) agregarLibro(txtISBN, txtTitulo, txtAutor, txtEditorial, txtAño, areaResultados);
                }
                
                // Validación en tiempo real para el campo año (solo números)
                if (fuente == txtAño && e.getKeyChar() != KeyEvent.VK_ENTER) {
                    char c = e.getKeyChar();
                    if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE && c != KeyEvent.VK_DELETE) {
                        e.consume(); // Ignorar caracteres no numéricos
                        Toolkit.getDefaultToolkit().beep(); // Beep de advertencia
                    }
                }
                
                // Atajo Ctrl+L para limpiar campos
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_L) {
                    limpiarCampos(txtISBN, txtTitulo, txtAutor, txtEditorial, txtAño);
                    areaResultados.setText("Campos limpiados con Ctrl+L");
                }
                
                // Atajo Ctrl+B para buscar
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_B) {
                    buscarLibro(txtTitulo.getText(), areaResultados);
                }
                
                // Atajo Ctrl+N para activar notificaciones
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_N) {
                    if (btnActivarNotificaciones.isEnabled()) {
                        NotificadorBiblioteca.iniciarNotificaciones(areaResultados);
                        btnActivarNotificaciones.setEnabled(false);
                        btnDesactivarNotificaciones.setEnabled(true);
                    }
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {
                // Búsqueda en tiempo real mientras se escribe en título
                if (((Component) e.getSource()) == txtTitulo && !txtTitulo.getText().isEmpty()) {
                    // Ya manejado por BuscadorTiempoReal
                }
            }
        };
        
        // Agregar KeyListener a todos los campos
        txtISBN.addKeyListener(adaptadorTeclado);
        txtTitulo.addKeyListener(adaptadorTeclado);
        txtAutor.addKeyListener(adaptadorTeclado);
        txtEditorial.addKeyListener(adaptadorTeclado);
        txtAño.addKeyListener(adaptadorTeclado);
        btnAgregar.addKeyListener(adaptadorTeclado);
        
        // 🔥 EVENTOS DE ACCIÓN (Alto nivel)
        
        // Evento para agregar libro
        btnAgregar.addActionListener(e -> {
            agregarLibro(txtISBN, txtTitulo, txtAutor, txtEditorial, txtAño, areaResultados);
        });
        
        // Evento para buscar libro
        btnBuscar.addActionListener(e -> {
            String termino = JOptionPane.showInputDialog(frame, 
                "Ingrese título o autor a buscar:", "Búsqueda de Libros", JOptionPane.QUESTION_MESSAGE);
            if (termino != null && !termino.trim().isEmpty()) {
                buscarLibro(termino, areaResultados);
            }
        });
        
        // Evento para listar todos los libros
        btnListar.addActionListener(e -> {
            listarLibros(areaResultados);
        });
        
        // Evento para limpiar campos
        btnLimpiar.addActionListener(e -> {
            limpiarCampos(txtISBN, txtTitulo, txtAutor, txtEditorial, txtAño);
            areaResultados.setText("Campos limpiados correctamente");
        });
        
        // Evento de ventana para focus inicial
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtISBN.requestFocus(); // Focus inicial al abrir la ventana
            }
        });
        
        // Mostrar ventana
        frame.setVisible(true);
        
        // Mensaje inicial
        areaResultados.setText("SISTEMA DE BIBLIOTECA CON HILOS INICIADO\n\n" +
                              "• Búsqueda en tiempo real ACTIVADA en campo Título\n" +
                              "• Presione 🔔 para activar notificaciones automáticas\n" +
                              "• Use ⚡ para configurar búsqueda en otros campos\n\n" +
                              "─────────────────────────────────────────────\n");
    }
    
    // Método para agregar libro
    private static void agregarLibro(JTextField txtISBN, JTextField txtTitulo, 
                                   JTextField txtAutor, JTextField txtEditorial, 
                                   JTextField txtAño, JTextArea areaResultados) {
        try {
            // Validar campos obligatorios
            if (txtISBN.getText().trim().isEmpty() || txtTitulo.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, 
                    "ISBN y Título son campos obligatorios", 
                    "Error de validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validar año
            int año = 0;
            if (!txtAño.getText().trim().isEmpty()) {
                año = Integer.parseInt(txtAño.getText());
                if (año < 1000 || año > 2030) {
                    JOptionPane.showMessageDialog(null, 
                        "El año debe estar entre 1000 y 2030", 
                        "Error de validación", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            // Verificar si el ISBN ya existe
            String isbn = txtISBN.getText().trim();
            for (Libro libro : libros) {
                if (libro.getIsbn().equalsIgnoreCase(isbn)) {
                    JOptionPane.showMessageDialog(null, 
                        "El ISBN ya existe en el sistema", 
                        "Error de duplicado", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            // Crear y agregar el nuevo libro
            Libro nuevoLibro = new Libro(
                isbn,
                txtTitulo.getText().trim(),
                txtAutor.getText().trim(),
                txtEditorial.getText().trim(),
                año
            );
            
            libros.add(nuevoLibro);
            
            // Mostrar confirmación
            String mensaje = "LIBRO AGREGADO EXITOSAMENTE:\n\n" +
                           "ISBN: " + nuevoLibro.getIsbn() + "\n" +
                           "Título: " + nuevoLibro.getTitulo() + "\n" +
                           "Autor: " + nuevoLibro.getAutor() + "\n" +
                           "Editorial: " + nuevoLibro.getEditorial() + "\n" +
                           "Año: " + nuevoLibro.getAño() + "\n" +
                           "Disponible: " + (nuevoLibro.isDisponible() ? "Sí" : "No");
            
            areaResultados.setText(mensaje);
            
            // Limpiar campos después de agregar
            limpiarCampos(txtISBN, txtTitulo, txtAutor, txtEditorial, txtAño);
            txtISBN.requestFocus(); // Volver al primer campo
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, 
                "El año debe ser un número válido", 
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Método para buscar libro
    private static void buscarLibro(String termino, JTextArea areaResultados) {
        if (termino == null || termino.trim().isEmpty()) {
            areaResultados.setText("Ingrese un término de búsqueda");
            return;
        }
        
        StringBuilder resultado = new StringBuilder("RESULTADOS DE BÚSQUEDA:\n\n");
        String terminoLower = termino.toLowerCase();
        int encontrados = 0;
        
        for (Libro libro : libros) {
            if (libro.getTitulo().toLowerCase().contains(terminoLower) ||
                libro.getAutor().toLowerCase().contains(terminoLower) ||
                libro.getIsbn().toLowerCase().contains(terminoLower)) {
                
                resultado.append("libro").append(libro.getTitulo()).append("\n");
                resultado.append("   Autor: ").append(libro.getAutor()).append("\n");
                resultado.append("   ISBN: ").append(libro.getIsbn()).append("\n");
                resultado.append("   Editorial: ").append(libro.getEditorial()).append("\n");
                resultado.append("   Año: ").append(libro.getAño()).append("\n");
                resultado.append("   Disponible: ").append(libro.isDisponible() ? "Sí" : "No").append("\n\n");
                encontrados++;
            }
        }
        
        if (encontrados == 0) {
            resultado.append("No se encontraron libros que coincidan con: '").append(termino).append("'");
        } else {
            resultado.insert(0, "Se encontraron " + encontrados + " libro(s):\n\n");
        }
        
        areaResultados.setText(resultado.toString());
    }
    
    // Método para listar todos los libros
    private static void listarLibros(JTextArea areaResultados) {
        if (libros.isEmpty()) {
            areaResultados.setText("No hay libros registrados en el sistema");
            return;
        }
        
        StringBuilder lista = new StringBuilder("LISTA COMPLETA DE LIBROS:\n\n");
        
        for (int i = 0; i < libros.size(); i++) {
            Libro libro = libros.get(i);
            lista.append(i + 1).append(". ").append(libro.getTitulo()).append("\n");
            lista.append("   ISBN: ").append(libro.getIsbn()).append(" | ");
            lista.append("Autor: ").append(libro.getAutor()).append(" | ");
            lista.append("Disponible: ").append(libro.isDisponible() ? "si" : "no").append("\n\n");
        }
        
        lista.append("Total de libros: ").append(libros.size());
        areaResultados.setText(lista.toString());
    }
    
    // Método para limpiar campos
    private static void limpiarCampos(JTextField... campos) {
        for (JTextField campo : campos) {
            campo.setText("");
        }
    }
}