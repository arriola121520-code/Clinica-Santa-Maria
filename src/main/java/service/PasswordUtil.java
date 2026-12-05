package service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERACIONES = 65536;
    private static final int LONGITUD_BITS = 256;

    private PasswordUtil() {}

    /** Devuelve "salHex:hashHex". */
    public static String hash(String password) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return aHex(sal) + ":" + aHex(derivar(password, sal));
    }

    /** Acepta hash nuevo o contraseña antigua en texto plano. */
    public static boolean verificar(String password, String almacenado) {
        if (password == null || almacenado == null) {
            return false;
        }
        if (!esHash(almacenado)) {
            return almacenado.equals(password);
        }
        String[] partes = almacenado.split(":");
        byte[] esperado = deHex(partes[1]);
        byte[] calculado = derivar(password, deHex(partes[0]));
        return MessageDigest.isEqual(esperado, calculado);
    }

    public static boolean esHash(String almacenado) {
        return almacenado != null && almacenado.matches("^[0-9a-f]{32}:[0-9a-f]{64}$");
    }

    private static byte[] derivar(String password, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), sal, ITERACIONES, LONGITUD_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", ex);
        }
    }

    private static String aHex(byte[] datos) {
        StringBuilder sb = new StringBuilder();
        for (byte b : datos) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] deHex(String hex) {
        byte[] datos = new byte[hex.length() / 2];
        for (int i = 0; i < datos.length; i++) {
            datos[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return datos;
    }
}