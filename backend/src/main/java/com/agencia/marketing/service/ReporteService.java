package com.agencia.marketing.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ReporteService {

    @Autowired
    private AnaliticaService analiticaService;

    @Autowired
    private GastoService gastoService;

    public String financieroCSV(Long proyectoId, LocalDate desde, LocalDate hasta) {
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("periodo;ingresos;gastos;rentabilidad\n");
        for (Map<String, Object> fila : analiticaService.serieTemporal(desde, hasta, "MES", proyectoId)) {
            sb.append(fila.get("periodo")).append(';')
                    .append(fmt((Double) fila.get("ingresos"))).append(';')
                    .append(fmt((Double) fila.get("gastos"))).append(';')
                    .append(fmt((Double) fila.get("rentabilidad"))).append('\n');
        }
        return sb.toString();
    }

    public String financieroHTML(Long proyectoId, LocalDate desde, LocalDate hasta) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Reporte Financiero</title>");
        sb.append("<style>body{font-family:Arial,sans-serif;margin:30px;color:#222}h1{font-size:18px;border-bottom:2px solid #2a6;padding-bottom:8px}");
        sb.append("table{border-collapse:collapse;width:100%;margin-top:16px}th,td{border:1px solid #ccc;padding:8px 10px;text-align:right}");
        sb.append("th{background:#2a6;color:#fff;text-align:left}td{font-variant-numeric:tabular-nums}</style></head><body>");
        sb.append("<h1>Reporte Financiero</h1>");
        sb.append("<table><thead><tr><th>Periodo</th><th>Ingresos</th><th>Gastos</th><th>Rentabilidad</th></tr></thead><tbody>");
        List<Map<String, Object>> filas = analiticaService.serieTemporal(desde, hasta, "MES", proyectoId);
        if (filas.isEmpty()) {
            sb.append("<tr><td colspan=\"4\">Sin datos</td></tr>");
        }
        for (Map<String, Object> fila : filas) {
            sb.append("<tr><td>").append(fila.get("periodo")).append("</td>")
                    .append("<td>").append(fmt((Double) fila.get("ingresos"))).append("</td>")
                    .append("<td>").append(fmt((Double) fila.get("gastos"))).append("</td>")
                    .append("<td>").append(fmt((Double) fila.get("rentabilidad"))).append("</td></tr>");
        }
        sb.append("</tbody></table></body></html>");
        return sb.toString();
    }

    public String cuentasCobrarCSV() {
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("cliente;pendiente\n");
        for (Map<String, Object> fila : gastoService.cuentasPorCobrar()) {
            sb.append(escapeCsv(String.valueOf(fila.get("clienteNombre")))).append(';')
                    .append(fmt((Double) fila.get("totalPendiente"))).append('\n');
        }
        return sb.toString();
    }

    public String cuentasCobrarHTML() {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Cuentas por Cobrar</title>");
        sb.append("<style>body{font-family:Arial,sans-serif;margin:30px;color:#222}h1{font-size:18px;border-bottom:2px solid #c33;padding-bottom:8px}");
        sb.append("table{border-collapse:collapse;width:100%;margin-top:16px}th,td{border:1px solid #ccc;padding:8px 10px;text-align:right}");
        sb.append("th{background:#c33;color:#fff;text-align:left}td{font-variant-numeric:tabular-nums}</style></head><body>");
        sb.append("<h1>Cuentas por Cobrar</h1>");
        sb.append("<table><thead><tr><th>Cliente</th><th>Pendiente</th></tr></thead><tbody>");
        List<Map<String, Object>> filas = gastoService.cuentasPorCobrar();
        if (filas.isEmpty()) {
            sb.append("<tr><td colspan=\"2\">Sin datos</td></tr>");
        }
        for (Map<String, Object> fila : filas) {
            sb.append("<tr><td>").append(String.valueOf(fila.get("clienteNombre"))).append("</td>")
                    .append("<td>").append(fmt((Double) fila.get("totalPendiente"))).append("</td></tr>");
        }
        sb.append("</tbody></table></body></html>");
        return sb.toString();
    }

    private String fmt(Double valor) {
        return String.format(Locale.ROOT, "%.2f", valor != null ? valor : 0.0);
    }

    private String escapeCsv(String valor) {
        String v = valor != null ? valor : "";
        v = v.replace("\r", " ").replace("\n", " ");
        if (v.indexOf(';') >= 0 || v.indexOf('"') >= 0) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}