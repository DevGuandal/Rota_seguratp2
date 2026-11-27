package rotasegura.gui;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

import javax.swing.JFormattedTextField;
import javax.swing.text.MaskFormatter;

import rotasegura.excecoes.DadosInvalidosException;

/** Conversão entre o que o usuário digita (texto) e os tipos do modelo. Entrada ruim vira DadosInvalidosException. */
public final class Formatos {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(BR);

    private Formatos() { }

    public static String moeda(double v) { return MOEDA.format(v); }
    public static String data(LocalDate d) { return d == null ? "" : d.format(DATA); }

    public static LocalDate lerData(String texto, String campo) throws DadosInvalidosException {
        try {
            return LocalDate.parse(texto == null ? "" : texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new DadosInvalidosException(campo + " inválida. Use o formato dd/mm/aaaa (ex.: 25/12/2026).");
        }
    }

    /** Aceita "12000", "12000,5", "12.000,5" ou "12000.5". */
    public static double lerNumero(String texto, String campo) throws DadosInvalidosException {
        String t = texto == null ? "" : texto.trim().replace(" ", "");
        if (t.isEmpty()) throw new DadosInvalidosException(campo + " é obrigatório(a).");
        if (t.contains(",")) t = t.replace(".", "").replace(',', '.');
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException(campo + " deve ser um número (ex.: 12500).");
        }
    }

    public static int lerInteiro(String texto, String campo) throws DadosInvalidosException {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException(campo + " deve ser um número inteiro (ex.: 2024).");
        }
    }

    /** Campo com máscara dd/mm/aaaa. */
    public static JFormattedTextField campoData(LocalDate inicial) {
        try {
            MaskFormatter mascara = new MaskFormatter("##/##/####");
            mascara.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(mascara);
            campo.setColumns(9);
            if (inicial != null) campo.setText(data(inicial));
            return campo;
        } catch (java.text.ParseException e) {
            throw new IllegalStateException(e); // máscara fixa: não acontece
        }
    }
}
