package cl.cumbres.sendero.controller;

import cl.cumbres.sendero.dao.PersistenciaException;
import cl.cumbres.sendero.model.Camping;
import cl.cumbres.sendero.model.Dificultad;
import cl.cumbres.sendero.model.EstadoPermiso;
import cl.cumbres.sendero.model.Permiso;
import cl.cumbres.sendero.model.PermisoIntermedio;
import cl.cumbres.sendero.model.PermisoPrincipiante;
import cl.cumbres.sendero.model.PermisoProfesional;
import cl.cumbres.sendero.model.ReglaNegocioException;
import cl.cumbres.sendero.model.Turno;
import cl.cumbres.sendero.model.ValidacionException;
import cl.cumbres.sendero.model.Visitante;
import cl.cumbres.sendero.model.Zona;
import cl.cumbres.sendero.repository.PermisoRepository;
import cl.cumbres.sendero.repository.VisitanteRepository;
import cl.cumbres.sendero.util.Alertas;
import cl.cumbres.sendero.util.FormatoUtil;
import cl.cumbres.sendero.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PermisoFormController {
    private static final String SI = "Sí";
    private static final String NO = "No";

    @FXML
    private Label lblTitulo;
    @FXML
    private ComboBox<Zona> cmbZona;
    @FXML
    private TextField txtCodigo;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextField txtPersonas;
    @FXML
    private TextField txtGuardaparque;
    @FXML
    private ComboBox<Turno> cmbTurno;
    @FXML
    private ComboBox<EstadoPermiso> cmbEstado;
    @FXML
    private ToggleGroup grupoVisitante;
    @FXML
    private RadioButton rbExistente;
    @FXML
    private RadioButton rbNuevo;
    @FXML
    private ComboBox<Visitante> cmbVisitante;
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TitledPane panePrincipiante;
    @FXML
    private TextField txtDuracion;
    @FXML
    private ComboBox<Dificultad> cmbDificultad;
    @FXML
    private TitledPane paneIntermedia;
    @FXML
    private TextField txtNoches;
    @FXML
    private ComboBox<Camping> cmbCamping;
    @FXML
    private CheckBox chkEquipoIntermedio;
    @FXML
    private Label lblEquipoIntermedio;
    @FXML
    private TitledPane paneProfesional;
    @FXML
    private TextField txtDias;
    @FXML
    private ComboBox<String> cmbGuia;
    @FXML
    private CheckBox chkEquipoProfesional;
    @FXML
    private Label lblEquipoProfesional;
    @FXML
    private Label lblValor;

    private PermisoRepository permisoRepository;
    private Permiso original;
    private String codigoGuardado;

    @FXML
    private void initialize() {
        cmbZona.getItems().setAll(Zona.values());
        cmbTurno.getItems().setAll(Turno.values());
        cmbDificultad.getItems().setAll(Dificultad.values());
        cmbCamping.getItems().setAll(Camping.values());
        cmbGuia.getItems().setAll(SI, NO);
        lblEquipoIntermedio.setText("Equipo: " + String.join(", ", PermisoIntermedio.EQUIPO_OBLIGATORIO) + ".");
        lblEquipoProfesional.setText("Equipo: " + String.join(", ", PermisoProfesional.EQUIPO_OBLIGATORIO) + ".");
        configurarFecha();

        cmbZona.valueProperty().addListener((obs, anterior, nueva) -> cambiarZona(nueva));
        grupoVisitante.selectedToggleProperty().addListener((obs, anterior, nuevo) -> actualizarModoVisitante());
        txtPersonas.textProperty().addListener((obs, anterior, nuevo) -> actualizarValor());
        txtNoches.textProperty().addListener((obs, anterior, nuevo) -> actualizarValor());
        cmbGuia.valueProperty().addListener((obs, anterior, nuevo) -> actualizarValor());

        habilitarDatosPropios(null);
        actualizarModoVisitante();
    }

    private void configurarFecha() {
        dpFecha.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return FormatoUtil.fecha(fecha);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.trim().isEmpty()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texto.trim(), FormatoUtil.FORMATO_FECHA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        dpFecha.setDayCellFactory(selector -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                if (!vacia && !Validador.fechaPermitida(fecha)) {
                    setDisable(true);
                    getStyleClass().add("fecha-no-permitida");
                }
            }
        });
    }

    public void inicializar(PermisoRepository permisoRepository, VisitanteRepository visitanteRepository, Permiso permiso) {
        this.permisoRepository = permisoRepository;
        this.original = permiso;
        cmbVisitante.getItems().setAll(visitanteRepository.listar());
        if (permiso == null) {
            prepararNuevo();
        } else {
            cargarPermiso(permiso);
        }
    }

    public String getCodigoGuardado() {
        return codigoGuardado;
    }

    private void prepararNuevo() {
        lblTitulo.setText("Nuevo permiso de excursión");
        cmbEstado.getItems().setAll(EstadoPermiso.inicial());
        cmbEstado.getSelectionModel().selectFirst();
        cmbEstado.setDisable(true);
        dpFecha.setValue(LocalDate.now());
        if (cmbVisitante.getItems().isEmpty()) {
            rbNuevo.setSelected(true);
        }
    }

    private void cargarPermiso(Permiso permiso) {
        lblTitulo.setText("Editar permiso " + permiso.getCodigo());
        cmbZona.setValue(permiso.getZona());
        cmbZona.setDisable(true);
        txtCodigo.setText(permiso.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.setDisable(true);
        dpFecha.setValue(permiso.getFechaIngreso());
        txtPersonas.setText(String.valueOf(permiso.getCantidadPersonas()));
        txtGuardaparque.setText(permiso.getGuardaparque());
        cmbTurno.setValue(permiso.getTurno());

        cmbEstado.getItems().setAll(permiso.getEstado());
        if (permiso.getEstado().siguiente() != null) {
            cmbEstado.getItems().add(permiso.getEstado().siguiente());
        }
        cmbEstado.setValue(permiso.getEstado());

        rbExistente.setSelected(true);
        for (Visitante visitante : cmbVisitante.getItems()) {
            if (visitante.getRut().equals(permiso.getVisitante().getRut())) {
                cmbVisitante.setValue(visitante);
                break;
            }
        }

        if (permiso instanceof PermisoPrincipiante) {
            PermisoPrincipiante principiante = (PermisoPrincipiante) permiso;
            txtDuracion.setText(String.valueOf(principiante.getDuracionHoras()));
            cmbDificultad.setValue(principiante.getDificultad());
        } else if (permiso instanceof PermisoIntermedio) {
            PermisoIntermedio intermedio = (PermisoIntermedio) permiso;
            txtNoches.setText(String.valueOf(intermedio.getNoches()));
            cmbCamping.setValue(intermedio.getCamping());
            chkEquipoIntermedio.setSelected(intermedio.isEquipoRevisado());
        } else if (permiso instanceof PermisoProfesional) {
            PermisoProfesional profesional = (PermisoProfesional) permiso;
            txtDias.setText(String.valueOf(profesional.getDiasExpedicion()));
            cmbGuia.setValue(profesional.isGuiaCertificado() ? SI : NO);
            chkEquipoProfesional.setSelected(profesional.isEquipoRevisado());
        }
        actualizarValor();
    }

    private void cambiarZona(Zona zona) {
        habilitarDatosPropios(zona);
        if (original == null && zona != null && permisoRepository != null) {
            try {
                txtCodigo.setText(permisoRepository.sugerirCodigo(zona));
            } catch (PersistenciaException e) {
                txtCodigo.setText(zona.getPrefijo() + "-");
            }
        }
        actualizarValor();
    }

    private void habilitarDatosPropios(Zona zona) {
        panePrincipiante.setDisable(zona != Zona.PRINCIPIANTE);
        paneIntermedia.setDisable(zona != Zona.INTERMEDIA);
        paneProfesional.setDisable(zona != Zona.PROFESIONAL);
    }

    private void actualizarModoVisitante() {
        boolean nuevo = rbNuevo.isSelected();
        cmbVisitante.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    private void actualizarValor() {
        Zona zona = cmbZona.getValue();
        if (zona == null) {
            lblValor.setText("—");
            return;
        }
        try {
            Permiso vistaPrevia = Permiso.crear(zona, zona.getPrefijo() + "-0000");
            vistaPrevia.setCantidadPersonas(Validador.entero(txtPersonas.getText(), "cantidad de personas"));
            if (vistaPrevia instanceof PermisoIntermedio) {
                ((PermisoIntermedio) vistaPrevia).setNoches(Validador.entero(txtNoches.getText(), "noches"));
            } else if (vistaPrevia instanceof PermisoProfesional) {
                ((PermisoProfesional) vistaPrevia).setGuiaCertificado(leerGuia());
            }
            lblValor.setText(FormatoUtil.moneda(vistaPrevia));
        } catch (ValidacionException e) {
            lblValor.setText("—");
        }
    }

    @FXML
    private void guardar() {
        try {
            Zona zona = Validador.seleccion(cmbZona.getValue(), "la zona");
            String codigo = original == null ? Validador.codigo(txtCodigo.getText(), zona) : original.getCodigo();
            Permiso permiso = construirPermiso(zona, codigo);

            if (original == null || !permiso.getFechaIngreso().equals(original.getFechaIngreso())) {
                Validador.fechaIngreso(permiso.getFechaIngreso());
            }

            Visitante nuevoVisitante = null;
            if (rbNuevo.isSelected()) {
                nuevoVisitante = new Visitante(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
                permiso.setVisitante(nuevoVisitante);
            } else {
                permiso.setVisitante(Validador.seleccion(cmbVisitante.getValue(), "el visitante responsable"));
            }

            if (original == null) {
                permisoRepository.registrar(permiso, nuevoVisitante);
            } else {
                permiso.setEstado(original.getEstado());
                permiso.cambiarEstado(cmbEstado.getValue());
                permisoRepository.actualizar(permiso, nuevoVisitante);
            }

            codigoGuardado = permiso.getCodigo();
            Alertas.informacion(original == null ? "Permiso registrado" : "Permiso actualizado",
                    "El permiso " + permiso.getCodigo() + " fue " + (original == null ? "registrado" : "actualizado")
                            + " correctamente.\nValor del permiso: " + FormatoUtil.moneda(permiso));
            cerrar();
        } catch (ValidacionException e) {
            Alertas.advertencia("Dato inválido", e.getMessage());
        } catch (ReglaNegocioException e) {
            Alertas.advertencia("Registro rechazado", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getDetalle());
        }
    }

    private Permiso construirPermiso(Zona zona, String codigo) {
        Permiso permiso = Permiso.crear(zona, codigo);
        permiso.setFechaIngreso(leerFecha());
        permiso.setCantidadPersonas(Validador.entero(txtPersonas.getText(), "cantidad de personas"));
        permiso.setGuardaparque(txtGuardaparque.getText());
        permiso.setTurno(cmbTurno.getValue());
        if (permiso instanceof PermisoPrincipiante) {
            PermisoPrincipiante principiante = (PermisoPrincipiante) permiso;
            principiante.setDuracionHoras(Validador.entero(txtDuracion.getText(), "duración (horas)"));
            principiante.setDificultad(cmbDificultad.getValue());
        } else if (permiso instanceof PermisoIntermedio) {
            PermisoIntermedio intermedio = (PermisoIntermedio) permiso;
            intermedio.setNoches(Validador.entero(txtNoches.getText(), "noches"));
            intermedio.setCamping(cmbCamping.getValue());
            intermedio.setEquipoRevisado(chkEquipoIntermedio.isSelected());
        } else if (permiso instanceof PermisoProfesional) {
            PermisoProfesional profesional = (PermisoProfesional) permiso;
            profesional.setDiasExpedicion(Validador.entero(txtDias.getText(), "días de expedición"));
            profesional.setGuiaCertificado(leerGuia());
            profesional.setEquipoRevisado(chkEquipoProfesional.isSelected());
        }
        return permiso;
    }

    private LocalDate leerFecha() {
        String texto = Validador.requerido(dpFecha.getEditor().getText(), "fecha de ingreso");
        LocalDate fecha = dpFecha.getConverter().fromString(texto);
        if (fecha == null) {
            throw new ValidacionException("La fecha de ingreso debe tener el formato dd-mm-aaaa (por ejemplo "
                    + FormatoUtil.fecha(LocalDate.now()) + ").");
        }
        dpFecha.setValue(fecha);
        return fecha;
    }

    private boolean leerGuia() {
        return SI.equals(Validador.seleccion(cmbGuia.getValue(), "si lleva guía certificado"));
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) lblTitulo.getScene().getWindow()).close();
    }
}
