package cl.duoc.catdog.service;

import cl.duoc.catdog.dao.ValidacionException;

public final class Validador {

    private Validador() {
    }

    public static String validarCodigo(String codigo) throws ValidacionException {
        String c = codigo == null ? "" : codigo.trim().toUpperCase();
        boolean valido = c.length() == 6;
        for (int i = 0; valido && i < 6; i++) {
            char ch = c.charAt(i);
            valido = i < 3 ? (ch >= 'A' && ch <= 'Z') : (ch >= '0' && ch <= '9');
        }
        if (!valido) {
            throw new ValidacionException("El código de ficha debe tener 3 letras y 3 números (ej. MAS123).");
        }
        return c;
    }

    public static String validarNombre(String valor, String campo) throws ValidacionException {
        return validarTexto(valor, campo, 30);
    }

    public static String validarApellidoPaterno(String valor, String campo) throws ValidacionException {
        return validarTexto(valor, campo, 30);
    }

    public static String validarApellidoMaterno(String valor, String campo) throws ValidacionException {
        return validarTexto(valor, campo, 30);
    }

    public static String validarRaza(String valor, String campo) throws ValidacionException {
        return validarTexto(valor, campo, 30);
    }

    public static int validarEdad(int edad) throws ValidacionException {
        if (edad < 0 || edad > 25) {
            throw new ValidacionException("La edad debe estar entre 0 y 25 años.");
        }
        return edad;
    }

    public static double validarPeso(double peso) throws ValidacionException {
        if (peso < 0.5 || peso > 80) {
            throw new ValidacionException("El peso debe estar entre 0,5 y 80 kg.");
        }
        return peso;
    }

    public static String validarTelefono(String telefono) throws ValidacionException {
        String t = telefono == null ? "" : telefono.trim();
        boolean valido = t.length() == 9;
        for (int i = 0; valido && i < t.length(); i++) {
            valido = Character.isDigit(t.charAt(i));
        }
        if (!valido) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos.");
        }
        return t;
    }

    public static String validarRut(String rut) throws ValidacionException {
        String r = rut == null ? "" : rut.trim().toUpperCase();
        int guion = r.indexOf('-');
        String cuerpo = guion > 0 ? r.substring(0, guion) : "";
        String dv = guion > 0 ? r.substring(guion + 1) : "";
        boolean valido = cuerpo.length() >= 7 && cuerpo.length() <= 8 && dv.length() == 1;
        for (int i = 0; valido && i < cuerpo.length(); i++) {
            valido = Character.isDigit(cuerpo.charAt(i));
        }
        if (!valido || calcularDigito(cuerpo) != dv.charAt(0)) {
            throw new ValidacionException("El RUT no es válido. Use el formato 12345678-5 (sin puntos).");
        }
        return r;
    }

    private static char calcularDigito(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    private static String validarTexto(String valor, String campo, int maximo) throws ValidacionException {
        String v = valor == null ? "" : valor.trim();
        if (v.isEmpty()) {
            throw new ValidacionException(campo + " es obligatorio.");
        }
        if (v.length() > maximo) {
            throw new ValidacionException(campo + " no puede superar los " + maximo + " caracteres.");
        }
        for (int i = 0; i < v.length(); i++) {
            char ch = v.charAt(i);
            if (!Character.isLetter(ch) && ch != ' ' && ch != '-' && ch != '\'') {
                throw new ValidacionException(campo + " solo puede contener letras.");
            }
        }
        return v;
    }
}