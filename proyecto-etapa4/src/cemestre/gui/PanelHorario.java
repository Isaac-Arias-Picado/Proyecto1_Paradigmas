package cemestre.gui;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.CursoMatriculado;
import cemestre.modelo.Dia;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Dibuja una combinacion como horario semanal, con una columna por dia y una
 * franja por hora. Cada curso aparece en su bloque con codigo, grupo y nombre.
 */
public class PanelHorario extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int HORA_INICIO = 7;
    private static final int HORA_FIN = 22;
    private static final int ANCHO_HORAS = 48;
    private static final int ALTO_ENCABEZADO = 26;
    private static final Color LINEA = new Color(225, 225, 225);
    private static final Color[] COLORES = {
        new Color(255, 214, 165), new Color(202, 255, 191), new Color(160, 196, 255),
        new Color(255, 198, 255), new Color(253, 255, 182), new Color(155, 246, 255),
        new Color(255, 173, 173), new Color(189, 178, 255)
    };

    private transient Combinacion combinacion;

    public PanelHorario() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(620, 480));
    }

    /** Muestra la combinacion indicada, o deja la cuadricula vacia si es null. */
    public void mostrar(Combinacion combinacion) {
        this.combinacion = combinacion;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        dibujarCuadricula(g2);
        if (combinacion != null) {
            List<CursoMatriculado> cursos = combinacion.getCursos();
            for (int i = 0; i < cursos.size(); i++) {
                // Todos los bloques de un mismo curso comparten color
                Color color = COLORES[i % COLORES.length];
                for (BloqueHorario bloque : cursos.get(i).getBloques()) {
                    dibujarBloque(g2, cursos.get(i), bloque, color);
                }
            }
        }
        g2.dispose();
    }

    private double anchoDia() {
        return (getWidth() - ANCHO_HORAS) / (double) Dia.values().length;
    }

    /** Convierte una hora del dia en la coordenada vertical del panel. */
    private int aY(LocalTime hora) {
        double horas = hora.getHour() + hora.getMinute() / 60.0 - HORA_INICIO;
        double altoHora = (getHeight() - ALTO_ENCABEZADO) / (double) (HORA_FIN - HORA_INICIO);
        return (int) Math.round(ALTO_ENCABEZADO + horas * altoHora);
    }

    private void dibujarCuadricula(Graphics2D g) {
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        FontMetrics fm = g.getFontMetrics();
        for (Dia dia : Dia.values()) {
            int x = (int) (ANCHO_HORAS + dia.ordinal() * anchoDia());
            int centrado = (int) (anchoDia() - fm.stringWidth(dia.getNombre())) / 2;
            g.setColor(Color.DARK_GRAY);
            g.drawString(dia.getNombre(), x + centrado, ALTO_ENCABEZADO - 8);
            g.setColor(LINEA);
            g.drawLine(x, 0, x, getHeight());
        }
        g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        for (int hora = HORA_INICIO; hora < HORA_FIN; hora++) {
            int y = aY(LocalTime.of(hora, 0));
            g.setColor(LINEA);
            g.drawLine(0, y, getWidth(), y);
            g.setColor(Color.GRAY);
            g.drawString(String.format("%02d:00", hora), 6, y + 13);
        }
    }

    private void dibujarBloque(Graphics2D g, CursoMatriculado curso, BloqueHorario bloque,
                               Color color) {
        int x = (int) (ANCHO_HORAS + bloque.getDia().ordinal() * anchoDia()) + 2;
        int y = aY(bloque.getInicio()) + 1;
        int ancho = (int) anchoDia() - 4;
        int alto = aY(bloque.getFin()) - y - 1;
        g.setColor(color);
        g.fillRoundRect(x, y, ancho, alto, 8, 8);
        g.setColor(color.darker());
        g.drawRoundRect(x, y, ancho, alto, 8, 8);

        // El texto que no cabe en el bloque se recorta en vez de salirse
        Graphics2D texto = (Graphics2D) g.create();
        texto.clipRect(x, y, ancho, alto);
        texto.setColor(Color.BLACK);
        texto.setFont(getFont().deriveFont(Font.BOLD, 11f));
        int base = y + texto.getFontMetrics().getAscent() + 3;
        texto.drawString(curso.getCodigo() + "  G" + curso.getGrupo(), x + 5, base);
        texto.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        FontMetrics fm = texto.getFontMetrics();
        for (String linea : partirEnLineas(curso.getNombre(), fm, ancho - 10)) {
            base += fm.getHeight();
            texto.drawString(linea, x + 5, base);
        }
        texto.dispose();
    }

    /** Reparte el nombre en lineas que caben en el ancho del bloque. */
    private static List<String> partirEnLineas(String texto, FontMetrics fm, int ancho) {
        List<String> lineas = new ArrayList<>();
        String actual = "";
        for (String palabra : texto.split(" ")) {
            String prueba = actual.isEmpty() ? palabra : actual + " " + palabra;
            if (fm.stringWidth(prueba) > ancho && !actual.isEmpty()) {
                lineas.add(actual);
                actual = palabra;
            } else {
                actual = prueba;
            }
        }
        if (!actual.isEmpty()) {
            lineas.add(actual);
        }
        return lineas;
    }
}
