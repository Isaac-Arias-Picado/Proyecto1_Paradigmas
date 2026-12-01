package cemestre.gui;

import cemestre.carga.ExcepcionCarga;
import cemestre.carga.FuenteCombinaciones;
import cemestre.carga.Juego;
import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.orden.CriterioOrden;
import cemestre.orden.OrdenHoraInicioPromedio;
import cemestre.orden.OrdenMasCreditos;
import cemestre.orden.OrdenMenosDias;
import cemestre.orden.OrdenMenosHuecos;
import cemestre.orden.OrdenadorCombinaciones;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Color;

import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.JButton;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;

public class VentanaPrincipal extends JFrame {
    private FuenteCombinaciones fuente;
    private OrdenadorCombinaciones ordenador;
    private List<Combinacion> combinacionesCargadas;

    private JComboBox<Juego> comboJuego;
    private JComboBox<CriterioOrden> comboCriterio;
    private DefaultListModel<Combinacion> modeloLista;
    private JList<Combinacion> listaCombinaciones;
    private JLabel etiquetaEstado;
    private JTextArea areaDetalle;
    private Color azul = new Color(0,130, 242);
    private Color celeste = new Color(0,160, 242);
    private Color celeste2 = new Color(0,200, 242);

    static {
    try {
        MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme() {
            @Override
            public ColorUIResource getWindowTitleBackground() {
                return new ColorUIResource(0,130, 242);
            }
            @Override
            public ColorUIResource getWindowTitleInactiveBackground() {
                return new ColorUIResource(0,130, 242);
            }
            @Override
            public ColorUIResource getPrimaryControlHighlight() {
                return new ColorUIResource(0, 130, 242);
            }
            @Override
            public ColorUIResource getPrimaryControlDarkShadow() {
                return new ColorUIResource(0, 130, 242);
            }
            
        });
        UIManager.setLookAndFeel(new MetalLookAndFeel());
        JFrame.setDefaultLookAndFeelDecorated(true);
    } catch (Exception e) {
        e.printStackTrace();
    }
    }
    public VentanaPrincipal(FuenteCombinaciones fuente) {
        super("CEmestre - Visualizador de Horarios");
        this.fuente = fuente;
        this.combinacionesCargadas = new ArrayList<>();
        this.ordenador = new OrdenadorCombinaciones(new OrdenMenosDias());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setIconImage(new ImageIcon(getClass().getResource("/resources/calendario.png")).getImage());
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        UIManager.put("ComboBox.selectionBackground",celeste);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.focus", celeste);
        getContentPane().setBackground(azul);
        add(construirPanelSuperior(), BorderLayout.NORTH);
        add(construirPanelCentral(), BorderLayout.CENTER);

        cargarCombinaciones();
    }

    private JPanel construirPanelSuperior() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBackground(azul);
        panel.add(new JLabel("Carrera:"));
        comboJuego = new JComboBox<>(Juego.values());
        comboJuego.setBackground(celeste);

        /*Quitar borde gris de comboJuego*/
        comboJuego.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton boton = super.createArrowButton();
                boton.setBackground(celeste);
                boton.setBorder(BorderFactory.createEmptyBorder());
                return boton;
            }
        });


        comboJuego.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarCombinaciones();
            }
        });
        panel.add(comboJuego);

        panel.add(new JLabel("Ordenar por:"));
        CriterioOrden[] criterios = {
            new OrdenMenosDias(),
            new OrdenMenosHuecos(),
            new OrdenHoraInicioPromedio(),
            new OrdenMasCreditos()
        };
        comboCriterio = new JComboBox<>(criterios);
        comboCriterio.setBackground(celeste);

        /*Quitar borde gris  de comboJuego*/
        comboCriterio.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton boton = super.createArrowButton();
                boton.setBackground(celeste);
                boton.setBorder(BorderFactory.createEmptyBorder());
                return boton;
            }
        });

        comboCriterio.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aplicarOrden();
            }
        });
        panel.add(comboCriterio);

        return panel;
    }

    private JSplitPane construirPanelCentral() {
        modeloLista = new DefaultListModel<>();
        listaCombinaciones = new JList<>(modeloLista);
        listaCombinaciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCombinaciones.setBackground(celeste);
        listaCombinaciones.setSelectionBackground(celeste);
        listaCombinaciones.setSelectionForeground(Color.WHITE);

        listaCombinaciones.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                        boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                Combinacion c = (Combinacion) value;

                String colorEstado = isSelected ? "#FFFFFF" : (c.esValida() ? "#1E7E34" : "#C82333");
                String colorSub = isSelected ? "#E6F4FF" : "#666666";
                String estado = c.esValida() ? "Válida" : "Rechazada";
                
                lbl.setBackground(isSelected ?  celeste2: celeste);
                lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN));
                lbl.setText("<html>"
                        + "<b>Horario #" + c.getId() + "</b>"
                        + " &nbsp;<span style='color:" + colorEstado + ";'>● " + estado + "</span><br>"
                        + "<span style='color:" + colorSub + "; font-size:9px;'>" + c.getCreditos() + " créditos</span>"
                        + "</html>");
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
                return lbl;
            }
        });
        listaCombinaciones.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    mostrarSeleccionada();
                }
            }
        });
        JScrollPane scrollLista = new JScrollPane(listaCombinaciones);

        /*Poner color al scroll*/
        scrollLista.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = Color.BLACK;
                this.trackColor = azul;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                JButton b = new BasicArrowButton(orientation, celeste, celeste, Color.WHITE, celeste);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                JButton b = new BasicArrowButton(orientation, celeste, celeste, Color.WHITE, celeste);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });

        JPanel panelDerecho = new JPanel(new BorderLayout(8, 8));
        panelDerecho.setBackground(celeste);
        etiquetaEstado = new JLabel("Seleccione una combinación");
        etiquetaEstado.setOpaque(true);
        etiquetaEstado.setBackground(celeste);
        etiquetaEstado.setForeground(Color.WHITE);
        panelDerecho.add(etiquetaEstado, BorderLayout.NORTH);

        areaDetalle = new JTextArea();
        areaDetalle.setEditable(false);
        panelDerecho.add(new JScrollPane(areaDetalle), BorderLayout.CENTER);

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollLista, panelDerecho);

        division.setBorder(null);

        /*Color a la division*/
        division.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(celeste);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });

        division.setDividerLocation(300);
        return division;
    }

    private void cargarCombinaciones() {
        Juego juego = (Juego) comboJuego.getSelectedItem();
        if (juego == null) {
            return;
        }
        try {
            combinacionesCargadas = fuente.cargar(juego);
            aplicarOrden();
        } catch (ExcepcionCarga ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar datos: " + ex.getMessage(),
                    "Error de carga",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void aplicarOrden() {
        CriterioOrden criterio = (CriterioOrden) comboCriterio.getSelectedItem();
        if (criterio == null) {
            return;
        }
        ordenador.setCriterio(criterio);
        List<Combinacion> ordenadas = ordenador.ordenar(combinacionesCargadas);

        modeloLista.clear();
        for (int i = 0; i < ordenadas.size(); i++) {
            modeloLista.addElement(ordenadas.get(i));
        }

        if (!modeloLista.isEmpty()) {
            listaCombinaciones.setSelectedIndex(0);
        } else {
            etiquetaEstado.setText("Sin combinaciones disponibles");
            areaDetalle.setText("");
        }
    }

    private void mostrarSeleccionada() {
        Combinacion combinacion = listaCombinaciones.getSelectedValue();
        if (combinacion == null) {
            return;
        }

        String estado;
        if (combinacion.esValida()) {
            estado = "VÁLIDA";
        } else {
            estado = "RECHAZADA";
        }
        etiquetaEstado.setText(estado + " - " + combinacion.getDescripcionEstado());

        String texto = "Combinación #" + combinacion.getId() + "\n";
        texto += "Créditos totales: " + combinacion.getCreditos() + "\n\n";
        texto += "Bloques de horario:\n";

        List<BloqueHorario> bloques = combinacion.getBloques();
        for (int i = 0; i < bloques.size(); i++) {
            BloqueHorario bloque = bloques.get(i);
            texto += "  " + bloque.getDia() + "  " + bloque.getInicio() + " - " + bloque.getFin() + "\n";
        }

        areaDetalle.setText(texto);
    }
}