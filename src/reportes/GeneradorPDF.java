/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reportes;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import modelo.Cita;
import seguridad.SesionUsuario;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 *
 * @author edgar
 */
public final class GeneradorPDF {

    private static final Color TEXTO = new Color(38, 44, 48);
    private static final Color GRIS = new Color(94, 101, 106);
    private static final Color LINEA = new Color(205, 210, 213);
    private static final Color FONDO_CABECERA = new Color(242, 244, 245);
    private static final Color ACENTO = new Color(4, 65, 78);
    private static final PDFont NORMAL = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDFont NEGRITA = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter H = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FH = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final float REPORT_W = PDRectangle.A4.getHeight();
    private static final float REPORT_H = PDRectangle.A4.getWidth();
    private static final float FORM_W = PDRectangle.A4.getWidth();
    private static final float FORM_H = PDRectangle.A4.getHeight();
    private static final float[] ANCHOS = {46, 70, 49, 88, 157, 127, 149, 84};
    private static final String[] CABECERAS = {
        "N.º", "FECHA", "HORA", "DOCUMENTO", "PACIENTE",
        "ESPECIALIDAD", "MÉDICO", "ESTADO"
    };

    private GeneradorPDF() {
    }

   
    public static void exportarReporte(List<Cita> citas, LocalDate desde,LocalDate hasta, File destino) throws IOException {
        exportarReporte(citas, desde, hasta, "", destino);
    }

   
    public static void exportarReporte(List<Cita> citas, LocalDate desde, LocalDate hasta, String filtros, File destino) throws IOException {
        if (citas == null || desde == null || hasta == null || destino == null) {
            throw new IllegalArgumentException("Faltan datos del reporte.");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial supera la final.");
        }
        int programadas = 0, atendidas = 0, canceladas = 0, inasistencias = 0;
        for (Cita cita : citas) {
            switch (cita.getEstado()) {
                case PROGRAMADA:
                    programadas++;
                    break;
                case ATENDIDA:
                    atendidas++;
                    break;
                case CANCELADA:
                    canceladas++;
                    break;
                case NO_ASISTIO:
                    inasistencias++;
                    break;
                default:
                    break;
            }
        }
        int capacidadPrimera = 10;
        int capacidadSiguientes = 15;
        int restantes = Math.max(0, citas.size() - capacidadPrimera);
        int paginas = 1 + (restantes + capacidadSiguientes - 1) / capacidadSiguientes;
        String emision = LocalDateTime.now().format(FH);
        String usuario = usuarioActual();

        try (PDDocument doc = new PDDocument()) {
            doc.getDocumentInformation().setTitle("Reporte de citas - VidaPlena");
            doc.getDocumentInformation().setAuthor("Centro de Salud VidaPlena");
            PDImageXObject logo = logo(doc);
            int indice = 0;
            for (int pagina = 1; pagina <= paginas; pagina++) {
                PDPage hoja = new PDPage(new PDRectangle(REPORT_W, REPORT_H));
                doc.addPage(hoja);
                try (PDPageContentStream cs = new PDPageContentStream(doc, hoja)) {
                    cabecera(cs, logo, REPORT_W, REPORT_H, "REPORTE DE CITAS MÉDICAS");
                    float topTabla;
                    if (pagina == 1) {
                        escribir(cs, NEGRITA, 10, TEXTO, 36, 109, "Período:", REPORT_H);
                        escribir(cs, NORMAL, 10, TEXTO, 91, 109,desde.format(F) + " al " + hasta.format(F), REPORT_H);
                        escribir(cs, NORMAL, 9, GRIS, 480, 109,"Emisión: " + emision, REPORT_H);
                        escribir(cs, NORMAL, 9, GRIS, 36, 129,"Responsable: " + usuario, REPORT_H);
                        textoVariasLineas(cs, "Filtros: " + ((filtros == null || filtros.isBlank())
                                ? "Según selección de la pantalla" : filtros),36, 147, 770, 2, 11, REPORT_H);
                        linea(cs, 36, 171, REPORT_W - 36, REPORT_H);
                        escribir(cs, NEGRITA, 10, TEXTO, 36, 192, "Resumen", REPORT_H);
                        escribir(cs, NORMAL, 9.2f, TEXTO, 36, 211, "Total: " + citas.size() + "     Programadas: " + programadas
                                + "     Atendidas: " + atendidas + "     Canceladas: " + canceladas + "     Inasistencias: " + inasistencias,REPORT_H);
                        linea(cs, 36, 226, REPORT_W - 36, REPORT_H);
                        escribir(cs, NEGRITA, 10, TEXTO, 36, 249, "Detalle de citas", REPORT_H);
                        topTabla = 263;
                    } else {
                        escribir(cs, NORMAL, 9, GRIS, 36, 109, "Período: " + desde.format(F) + " al " + hasta.format(F),REPORT_H);
                        escribir(cs, NEGRITA, 10, TEXTO, 36, 135, "Detalle de citas (continuación)", REPORT_H);
                        topTabla = 149;
                    }
                    encabezadoTabla(cs, topTabla);
                    float y = topTabla + 24;
                    int maxFilas = pagina == 1 ? capacidadPrimera : capacidadSiguientes;
                    for (int fila = 0; indice < citas.size() && fila < maxFilas; fila++, indice++) {
                        filaTabla(cs, citas.get(indice), y);
                        y += 22;
                    }
                    if (citas.isEmpty()) {
                        escribir(cs, NORMAL, 10, GRIS, 44, y + 25, "No hay citas con los filtros seleccionados.", REPORT_H);
                    }
                    pie(cs, REPORT_W, REPORT_H, pagina, paginas);
                }
            }
            doc.save(destino);
        }
    }

    public static void generarComprobante(Cita cita, File destino) throws IOException {
        if (cita == null || destino == null) {
            throw new IllegalArgumentException("Seleccione una cita válida.");
        }
        try (PDDocument doc = new PDDocument()) {
            doc.getDocumentInformation().setTitle("Comprobante de cita " + cita.getIdCita() + " - VidaPlena");
            doc.getDocumentInformation().setAuthor("Centro de Salud VidaPlena");
            PDImageXObject logo = logo(doc);
            PDPage hoja = new PDPage(PDRectangle.A4);
            doc.addPage(hoja);
            try (PDPageContentStream cs = new PDPageContentStream(doc, hoja)) {
                cabecera(cs, logo, FORM_W, FORM_H, "COMPROBANTE DE CITA MÉDICA");
                escribir(cs, NEGRITA, 12, TEXTO, 42, 132, "COMPROBANTE DE CITA MÉDICA", FORM_H);
                escribir(cs, NORMAL, 9.5f, GRIS, 42, 153, "Cita N.º " + cita.getIdCita() + "    |    Estado: " + estado(cita.getEstado()), FORM_H);
                escribir(cs, NORMAL, 9, GRIS, 42, 173, "Emitido: " + LocalDateTime.now().format(FH) + "    |    Usuario: " + usuarioActual(), FORM_H);

                seccion(cs, "1. DATOS DEL PACIENTE", 214);
                dato(cs, "Nombres y apellidos", cita.getPaciente().getNombreCompleto(), 238);
                dato(cs, "Tipo de documento", cita.getPaciente().getTipoDocumento(), 266);
                dato(cs, "Número de documento", cita.getPaciente().getNumeroDocumento(), 294);

                seccion(cs, "2. DATOS DE LA CITA", 333);
                dato(cs, "Fecha programada", cita.getFecha().format(F), 357);
                dato(cs, "Hora de inicio", cita.getHoraInicio().format(H), 385);
                dato(cs, "Hora de fin", cita.obtenerHoraFin().format(H), 413);
                dato(cs, "Duración estimada", cita.getDuracionMinutos() + " minutos", 441);
                dato(cs, "Estado", estado(cita.getEstado()), 469);

                seccion(cs, "3. PROFESIONAL ASIGNADO", 508);
                dato(cs, "Médico", cita.getMedico().getNombreCompleto(), 532);
                dato(cs, "N.º de colegiatura", cita.getMedico().getNumeroColegiatura(), 560);
                dato(cs, "Especialidad", cita.getMedico().getEspecialidad().getNombre(), 588);

                seccion(cs, "4. OBSERVACIONES", 627);
                String observaciones = cita.getObservaciones();
                if (observaciones == null || observaciones.isBlank()) {
                    observaciones = "Sin observaciones registradas.";
                }
                textoVariasLineas(cs, observaciones, 42, 651, 510, 3, 15, FORM_H);
                linea(cs, 42, 714, FORM_W - 42, FORM_H);
                escribir(cs, NORMAL, 9, GRIS, 42, 735, "Documento administrativo de programación de citas.", FORM_H);
                escribir(cs, NORMAL, 9, GRIS, 42, 751, "No acredita atención médica ni reemplaza una historia clínica.", FORM_H);
                pie(cs, FORM_W, FORM_H, 1, 1);
            }
            doc.save(destino);
        }
    }

    private static void cabecera(PDPageContentStream cs, PDImageXObject logo, float ancho, float alto, String tipo) throws IOException {
        if (logo != null) {
            float escala = Math.min(43f / logo.getWidth(), 43f / logo.getHeight());
            float w = logo.getWidth() * escala, h = logo.getHeight() * escala; cs.drawImage(logo, 38 + (43 - w) / 2, alto - 29 - (43 + h) / 2, w, h);
        }
        escribir(cs, NEGRITA, 11.5f, TEXTO, 90, 47, "CENTRO DE SALUD VIDAPLENA", alto);
        escribir(cs, NORMAL, 9, GRIS, 90, 63,  "Sistema de gestión de citas médicas", alto);
        escribirDerecha(cs, NORMAL, 8.5f, GRIS, ancho - 38, 46, tipo, alto);
        linea(cs, 36, 88, ancho - 36, alto);
    }

    private static void seccion(PDPageContentStream cs, String titulo, float top) throws IOException {
        escribir(cs, NEGRITA, 10.2f, ACENTO, 42, top, titulo, FORM_H);
        linea(cs, 42, top + 9, FORM_W - 42, FORM_H);
    }

    private static void dato(PDPageContentStream cs, String etiqueta, String valor, float top) throws IOException {
        escribir(cs, NORMAL, 9, GRIS, 42, top, etiqueta + ":", FORM_H);
        escribir(cs, NORMAL, 10, TEXTO, 191, top, abreviar(valor, NORMAL, 10, 355), FORM_H);
        linea(cs, 42, top + 10, FORM_W - 42, FORM_H);
    }

    private static void encabezadoTabla(PDPageContentStream cs, float top) throws IOException {
        rectangulo(cs, 36, top, 770, 24, FONDO_CABECERA, REPORT_H);
        linea(cs, 36, top + 24, 806, REPORT_H);
        float x = 36;
        for (int i = 0; i < CABECERAS.length; i++) {
            escribir(cs, NEGRITA, 7.6f, TEXTO, x + 5, top + 16, CABECERAS[i], REPORT_H);
            x += ANCHOS[i];
        }
    }

    private static void filaTabla(PDPageContentStream cs, Cita c, float top) throws IOException {
        String[] datos = {
            String.valueOf(c.getIdCita()), c.getFecha().format(F),
            c.getHoraInicio().format(H), c.getPaciente().getNumeroDocumento(),
            c.getPaciente().getNombreCompleto(),
            c.getMedico().getEspecialidad().getNombre(),
            c.getMedico().getNombreCompleto(), estado(c.getEstado())
        };
        float x = 36;
        for (int i = 0; i < datos.length; i++) {
            escribir(cs, NORMAL, 8, TEXTO, x + 5, top + 14, abreviar(datos[i], NORMAL, 8, ANCHOS[i] - 10), REPORT_H);
            x += ANCHOS[i];
        }
        linea(cs, 36, top + 22, 806, REPORT_H);
    }

    private static void pie(PDPageContentStream cs, float ancho, float alto, int pagina, int paginas) throws IOException {
        linea(cs, 36, alto - 44, ancho - 36, alto);
        escribir(cs, NORMAL, 8, GRIS, 36, alto - 28, "VidaPlena - Documento administrativo", alto);
        escribirDerecha(cs, NORMAL, 8, GRIS, ancho - 36, alto - 28, "Página " + pagina + " de " + paginas, alto);
    }

    private static PDImageXObject logo(PDDocument doc) throws IOException {
        try (InputStream entrada = GeneradorPDF.class .getResourceAsStream("/recursos/logo.png")) {
            return entrada == null ? null : PDImageXObject.createFromByteArray(doc, entrada.readAllBytes(), "logo.png");
        }
    }

    private static void rectangulo(PDPageContentStream cs, float x, float top, float ancho, float alto, Color color,float alturaPagina) throws IOException {
        cs.setNonStrokingColor(color);
        cs.addRect(x, alturaPagina - top - alto, ancho, alto);
        cs.fill();
    }

    private static void linea(PDPageContentStream cs, float x1, float top, float x2, float alturaPagina) throws IOException {
        cs.setStrokingColor(LINEA);
        cs.setLineWidth(0.5f);
        cs.moveTo(x1, alturaPagina - top);
        cs.lineTo(x2, alturaPagina - top);
        cs.stroke();
    }

    private static void escribir(PDPageContentStream cs, PDFont font, float tam, Color color, float x, float top,
            String valor, float alturaPagina) throws IOException {
        cs.beginText();
        cs.setFont(font, tam);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(x, alturaPagina - top);
        cs.showText(seguro(valor, font));
        cs.endText();
    }

    private static void escribirDerecha(PDPageContentStream cs, PDFont font,
            float tam, Color color, float derecha, float top,
            String valor, float alturaPagina) throws IOException {
        String txt = seguro(valor, font);
        float ancho = font.getStringWidth(txt) * tam / 1000f;
        escribir(cs, font, tam, color, derecha - ancho, top, txt, alturaPagina);
    }

    private static void textoVariasLineas(PDPageContentStream cs, String valor, float x, float top, float ancho,
            int maxLineas, float interlineado, float altoPagina) throws IOException {
        String[] palabras = seguro(valor, NORMAL).split("\\s+");
        StringBuilder lineaActual = new StringBuilder();
        int num = 0;
        for (String palabra : palabras) {
            String prueba = lineaActual.length() == 0 ? palabra : lineaActual + " " + palabra;
            if (lineaActual.length() > 0 && NORMAL.getStringWidth(prueba) * 9 / 1000f > ancho) {
                escribir(cs, NORMAL, 9, TEXTO, x, top + num * interlineado, abreviar(lineaActual.toString(), NORMAL, 9, ancho), altoPagina);
                num++;
                if (num >= maxLineas) {
                    return;
                }
                lineaActual.setLength(0);
                lineaActual.append(palabra);
            } else {
                lineaActual.setLength(0);
                lineaActual.append(prueba);
            }
        }
        if (num < maxLineas && lineaActual.length() > 0) {
            escribir(cs, NORMAL, 9, TEXTO, x, top + num * interlineado,abreviar(lineaActual.toString(), NORMAL, 9, ancho), altoPagina);
        }
    }

    private static String abreviar(String valor, PDFont font, float tam, float ancho) throws IOException {
        String texto = seguro(valor, font);
        if (font.getStringWidth(texto) * tam / 1000f <= ancho) {
            return texto;
        }
        while (!texto.isEmpty() && font.getStringWidth(texto + "...") * tam / 1000f > ancho) {
            texto = texto.substring(0, texto.length() - 1);
        }
        return texto + "...";
    }

    private static String seguro(String texto, PDFont font) {
        if (texto == null) {
            return "";
        }
        String normalizado = texto.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ').replace('—', '-').replace('–', '-');
        StringBuilder resultado = new StringBuilder();
        for (char c : normalizado.toCharArray()) {
            if (Character.isISOControl(c)) {
                continue;
            }
            try {
                font.encode(String.valueOf(c));
                resultado.append(c);
            } catch (Exception ex) {
                resultado.append('?');
            }
        }
        return resultado.toString();
    }

    private static String estado(Cita.Estado estado) {
        switch (estado) {
            case PROGRAMADA:
                return "Programada";
            case ATENDIDA:
                return "Atendida";
            case CANCELADA:
                return "Cancelada";
            case NO_ASISTIO:
                return "No asistió";
            default:
                return "-";
        }
    }

    private static String usuarioActual() {
        SesionUsuario sesion = SesionUsuario.getActual();
        return sesion == null ? "Sistema" : sesion.getNombreUsuario();
    }
}
