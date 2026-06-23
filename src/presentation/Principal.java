package presentation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import business.Consumer;
import business.FileListListener;
import business.Monitor;
import business.Producer;
import data.FolderScanner;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Principal extends JPanel implements FileListListener {

    ArrayList<Path> rutasFolder;
    
    private Producer productor;
    private Consumer consumidor;
    private Monitor monitor;

    private JTable tablaRutas;
    private JTable tablaCoincidencias;
    private JTextField campoPalabra;
    private JButton botonSeleccionarCarpeta;
    private JButton botonBuscar;
    private JButton botonLimpiarTotal;
    private JButton botonLimpiarParcial;
    private JFileChooser selectorCarpeta;
    private File carpetaSeleccionada;

    public Principal() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 250));

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelSuperior.setBackground(new Color(230, 230, 240));

        botonSeleccionarCarpeta = new JButton("Seleccionar Carpeta");
        botonBuscar = new JButton("Iniciar Búsqueda");
        botonLimpiarParcial = new JButton("Nueva Busqueda");
        botonLimpiarTotal = new JButton("Borrar Todo");
        campoPalabra = new JTextField(20);
        campoPalabra.setToolTipText("Ingrese la palabra a buscar en los archivos");

        panelSuperior.add(botonSeleccionarCarpeta);
        panelSuperior.add(new JLabel("Palabra:"));
        panelSuperior.add(campoPalabra);
        panelSuperior.add(botonBuscar);
        panelSuperior.add(botonLimpiarParcial);
        panelSuperior.add(botonLimpiarTotal);

        add(panelSuperior, BorderLayout.NORTH);

        generarTablaRutasObjetivo();
        generarTablaRutasCoincidencias();

        JScrollPane scrollRutas = new JScrollPane(tablaRutas);
        JScrollPane scrollCoincidencias = new JScrollPane(tablaCoincidencias);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollRutas, scrollCoincidencias);
        
        splitPane.setDividerLocation(400);
        add(splitPane, BorderLayout.CENTER);

        selectorCarpeta = new JFileChooser();
        selectorCarpeta.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        botonSeleccionarCarpeta.addActionListener(this::seleccionarCarpeta);
        botonBuscar.addActionListener(this::iniciarBusqueda);
        botonLimpiarParcial.addActionListener(this::limpiarParcial);
        botonLimpiarTotal.addActionListener(this::limpiarTodo);
    }

    private void generarTablaRutasCoincidencias() {
        String[] columnasCoincidencias = { "Ruta con coincidencia" };
        DefaultTableModel modeloCoincidencias = new DefaultTableModel(columnasCoincidencias, 0);
        tablaCoincidencias = new JTable(modeloCoincidencias);
        tablaCoincidencias.setFillsViewportHeight(true);
    }

    private void generarTablaRutasObjetivo() {
        String[] columnasRutas = { "Procesado", "Ruta" };
        DefaultTableModel modeloRutas = new DefaultTableModel(columnasRutas, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                if (column == 0) {
                    Object valor = getValueAt(row, 0);
                    return valor != null;
                }
                return false;
            }
        };
        tablaRutas = new JTable(modeloRutas);
        tablaRutas.setFillsViewportHeight(true);
        tablaRutas.getColumnModel().getColumn(0).setMaxWidth(80);
    }

    private void seleccionarCarpeta(ActionEvent e) {
        int resultado = selectorCarpeta.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            carpetaSeleccionada = selectorCarpeta.getSelectedFile();
        }
        Path ruta = carpetaSeleccionada.toPath();
        rutasFolder = FolderScanner.scanFolder(ruta);
        cargaRutas(rutasFolder, ruta);
    }

    private void iniciarBusqueda(ActionEvent e) {
        String palabra = campoPalabra.getText();
        Path ruta = carpetaSeleccionada.toPath();

        monitor = new Monitor();
        productor = new Producer(ruta, monitor, this);
        consumidor = new Consumer(monitor, palabra, ruta, this);

        productor.start();
        consumidor.start();
    }

    private void limpiarTodo(ActionEvent e) {
        ((DefaultTableModel) tablaRutas.getModel()).setRowCount(0);
        ((DefaultTableModel) tablaCoincidencias.getModel()).setRowCount(0);
        carpetaSeleccionada = null;
        campoPalabra.setText("");
    }

    private void limpiarParcial(ActionEvent e) {
        DefaultTableModel modeloRutas = (DefaultTableModel) tablaRutas.getModel();
        for (int row = 0; row < modeloRutas.getRowCount(); row++) {
            Object procObj = modeloRutas.getValueAt(row, 0);
            if (procObj != null && procObj instanceof Boolean) {
                modeloRutas.setValueAt(Boolean.FALSE, row, 0);
            }
        }
        
        ((DefaultTableModel) tablaCoincidencias.getModel()).setRowCount(0);
        campoPalabra.setText("");
    }

    @Override
    public void onFilesMatched(List<String> files) {
        SwingUtilities.invokeLater(() -> {
            DefaultTableModel model = (DefaultTableModel) tablaCoincidencias.getModel();
            files.forEach(
                    file -> model.addRow(new Object[] { file.toString() }));
        });
    }

    @Override
    public void onFilesProduced(List<String> files) {
        SwingUtilities.invokeLater(() -> {
            DefaultTableModel model = (DefaultTableModel) tablaRutas.getModel();
            if (files == null || files.isEmpty()) {
                return;
            }

            for (String produced : files) {
                String producedStr = produced.toString();
                for (int row = 0; row < model.getRowCount(); row++) {
                    Object rutaObj = model.getValueAt(row, 1);
                    if (rutaObj == null) continue;
                    String rutaCell = rutaObj.toString().trim();
                    if (rutaCell.equals(producedStr)) {
                        Object procObj = model.getValueAt(row, 0);
                        if (procObj != null && procObj instanceof Boolean) {
                            model.setValueAt(Boolean.TRUE, row, 0);
                        }
                        break;
                    }
                }
            }
        });        
    }

    public void cargaRutas(List<Path> files, Path rootFolder) {
        SwingUtilities.invokeLater(() -> {
            DefaultTableModel model = (DefaultTableModel) tablaRutas.getModel();
            model.setRowCount(0);
            for (Path file : files) {
                int profundidad = file.getNameCount();
                String ruta = file.toString();
                String indentacion = " ".repeat(Math.max(0, profundidad - 1) * 2);

                Path absolute = rootFolder.resolve(file);
                Object procesado = Files.isDirectory(absolute) ? null : Boolean.FALSE;

                model.addRow(new Object[] {
                        procesado, indentacion + ruta
                });
            }
        });
    }

}
