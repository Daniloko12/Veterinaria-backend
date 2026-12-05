package cl.duoc.veterinaria.imagenes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import cl.duoc.veterinaria.imagenes.servicio.TipoImagen;

/** El tipo de imagen se reconoce por sus primeros bytes, no por la extensión del archivo */
class TipoImagenTest {

    private static byte[] bytes(int... valores) {
        byte[] datos = new byte[16];
        for (int i = 0; i < valores.length; i++) {
            datos[i] = (byte) valores[i];
        }
        return datos;
    }

    private static byte[] texto(String inicio) {
        byte[] datos = new byte[16];
        byte[] letras = inicio.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(letras, 0, datos, 0, letras.length);
        return datos;
    }

    @Test
    void reconoceLosFormatosAceptados() {
        assertEquals(TipoImagen.JPG, TipoImagen.detectar(bytes(0xFF, 0xD8, 0xFF, 0xE0)));
        assertEquals(TipoImagen.PNG, TipoImagen.detectar(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)));
        assertEquals(TipoImagen.GIF, TipoImagen.detectar(texto("GIF89a")));
        assertEquals(TipoImagen.WEBP, TipoImagen.detectar(texto("RIFF\0\0\0\0WEBPVP8 ")));
        assertEquals(TipoImagen.AVIF, TipoImagen.detectar(texto("\0\0\0\u001cftypavif")));
    }

    @Test
    void rechazaArchivosQueNoSonImagenes() {
        assertNull(TipoImagen.detectar(texto("%PDF-1.7")));
        assertNull(TipoImagen.detectar(texto("<svg xmlns=")));
        assertNull(TipoImagen.detectar(new byte[3]));
    }

    @Test
    void cadaTipoTieneSuExtension() {
        assertEquals("image/webp", TipoImagen.WEBP.mime());
        assertEquals("jpg", TipoImagen.JPG.extension());
    }
}
