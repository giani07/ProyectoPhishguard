package util;

import java.util.Scanner;

public final class Validacion {
    private Validacion() {}

    public static int leerInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException ex) {
                System.out.println("Entrada inválida. Debe ser entero.");
            }
        }
    }

    public static String leerNoVacio(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine();
            if (s != null && !s.trim().isEmpty()) return s.trim();
            System.out.println("No puede estar vacío.");
        }
    }

    public static String leerOpcional(Scanner sc, String prompt) {
        System.out.print(prompt);
        String s = sc.nextLine();
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }
}