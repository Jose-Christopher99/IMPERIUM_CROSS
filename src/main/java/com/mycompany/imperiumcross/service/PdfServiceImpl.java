package com.mycompany.imperiumcross.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.Rectangle;
import com.mycompany.imperiumcross.model.DetalleVenta;
import com.mycompany.imperiumcross.model.OrdenVenta;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.awt.Color;

@Service
public class PdfServiceImpl implements PdfService {

    private final OrdenVentaService ordenVentaService;

    public PdfServiceImpl(OrdenVentaService ordenVentaService) {
        this.ordenVentaService = ordenVentaService;
    }

    @Override
    public void generarFacturaPedido(Integer idPedido, HttpServletResponse response) throws Exception {

        OrdenVenta orden = ordenVentaService.buscarPorId(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=pedido_" + idPedido + ".pdf");

        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter writer = PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        // COLORES
        Color negroMate = new Color(18, 18, 18);
        Color grafitoDark = new Color(30, 30, 32);
        Color rojoImperium = new Color(220, 0, 24);
        Color blanco = Color.WHITE;
        Color grisTexto = new Color(210, 210, 210);

        PdfContentByte canvas = writer.getDirectContentUnder();
        canvas.setColorFill(negroMate);
        canvas.rectangle(0, 0, PageSize.A4.getWidth(), PageSize.A4.getHeight());
        canvas.fill();

        // TIPOGRAFÍA
        Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA, 22, Font.BOLD, blanco);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA, 14, Font.BOLD, blanco);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.BOLD, grisTexto);
        Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.NORMAL, blanco);
        Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Font.BOLD, blanco);
        Font totalFont = FontFactory.getFont(FontFactory.HELVETICA, 18, Font.BOLD, rojoImperium);

        // LOGO
        try {
            Image logo = Image.getInstance(
                    getClass().getClassLoader().getResource("static/img/logo-texto.png")
            );
            logo.scaleToFit(90, 90);
            logo.setAbsolutePosition(36, 760);
            doc.add(logo);
        } catch (Exception e) {
            System.out.println("No se pudo cargar el logo: " + e.getMessage());
        }

        float hx = 36, hy = 700;
        float hw = PageSize.A4.getWidth() - 72;
        float hh = 55;
        float radius = 12;

        PdfContentByte cb = writer.getDirectContent();
        cb.setColorFill(rojoImperium);
        drawRoundedRect(cb, hx, hy, hw, hh, radius);
        cb.fill();

        ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                new Phrase("COMPROBANTE DE PEDIDO", tituloFont),
                PageSize.A4.getWidth() / 2,
                hy + hh / 2 - 6, 0);

        doc.add(new Paragraph("\n\n\n\n"));

        // INFO CLIENTE
        doc.add(new Paragraph("Información del Cliente", sectionFont));
        doc.add(new Paragraph("\n"));

        PdfPTable info = new PdfPTable(2);
        info.setWidthPercentage(100);
        info.setSpacingAfter(20);

        info.addCell(cardLabel("Cliente:", labelFont, grafitoDark));
        info.addCell(cardValue(orden.getCliente().getNombre() + " "
                + orden.getCliente().getApellidoP(), textFont, grafitoDark));

        info.addCell(cardLabel("Fecha:", labelFont, grafitoDark));
        info.addCell(cardValue(String.valueOf(orden.getFechaVenta()), textFont, grafitoDark));

        info.addCell(cardLabel("Hora:", labelFont, grafitoDark));
        info.addCell(cardValue(String.valueOf(orden.getHoraVenta()), textFont, grafitoDark));

        info.addCell(cardLabel("Método Pago:", labelFont, grafitoDark));
        info.addCell(cardValue(
                orden.getMetodoPago() != null ? orden.getMetodoPago().getNombreMetodo() : "—",
                textFont, grafitoDark));

        info.addCell(cardLabel("Entrega:", labelFont, grafitoDark));
        info.addCell(cardValue(
                orden.getMetodoEntrega() != null ? orden.getMetodoEntrega().getTipoEntrega() : "—",
                textFont, grafitoDark));

        doc.add(info);

        // TABLA DETALLE
        doc.add(new Paragraph("Detalle del Pedido", sectionFont));
        doc.add(new Paragraph("\n"));

        PdfPTable tabla = new PdfPTable(new float[]{4, 1, 2});
        tabla.setWidthPercentage(100);

        tabla.addCell(tableHeader("Producto", tableHeaderFont, rojoImperium));
        tabla.addCell(tableHeader("Cant.", tableHeaderFont, rojoImperium));
        tabla.addCell(tableHeader("Subtotal", tableHeaderFont, rojoImperium));

        for (DetalleVenta d : orden.getDetalles()) {
            tabla.addCell(tableCell(d.getProducto().getNombre(), textFont));
            tabla.addCell(tableCell(String.valueOf(d.getCantidad()), textFont));
            tabla.addCell(tableCell("S/ " + d.getPrecioUnitario(), textFont));
        }

        tabla.setSpacingAfter(25);
        doc.add(tabla);

        // TOTAL
        PdfPTable totalBox = new PdfPTable(1);
        totalBox.setWidthPercentage(100);

        PdfPCell totalCell = new PdfPCell(new Phrase("TOTAL: S/ " + orden.getMontoTotal(), totalFont));
        totalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalCell.setPadding(15);
        totalCell.setBackgroundColor(negroMate);
        totalCell.setBorder(Rectangle.NO_BORDER);

        totalBox.addCell(totalCell);
        doc.add(totalBox);

        doc.close();
    }

    // HELPERS
    private PdfPCell cardLabel(String text, Font font, Color bg) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(bg);
        c.setPadding(8);
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private PdfPCell cardValue(String text, Font font, Color bg) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(bg);
        c.setPadding(8);
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private PdfPCell tableHeader(String text, Font font, Color bg) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(bg);
        c.setPadding(8);
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private PdfPCell tableCell(String text, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setBackgroundColor(new Color(25, 25, 25));
        c.setPadding(8);
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private void drawRoundedRect(PdfContentByte cb, float x, float y, float w, float h, float r) {
        cb.moveTo(x + r, y);
        cb.lineTo(x + w - r, y);
        cb.curveTo(x + w, y, x + w, y, x + w, y + r);

        cb.lineTo(x + w, y + h - r);
        cb.curveTo(x + w, y + h, x + w, y + h, x + w - r, y + h);

        cb.lineTo(x + r, y + h);
        cb.curveTo(x, y + h, x, y + h, x, y + h - r);

        cb.lineTo(x, y + r);
        cb.curveTo(x, y, x, y, x + r, y);

        cb.closePath();
    }
}
