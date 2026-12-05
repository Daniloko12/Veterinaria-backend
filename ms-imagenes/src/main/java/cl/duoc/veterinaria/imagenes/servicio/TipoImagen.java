package cl.duoc.veterinaria.imagenes.servicio;

/**
 * Formatos que se aceptan al subir una foto. El tipo se reconoce por los primeros
 * bytes del archivo ("número mágico"), no por la extensión: así no se puede subir
 * otro tipo de archivo cambiándole el nombre.
 */
public enum TipoImagen {
    JPG("image/jpeg", "jpg"),
    PNG("image/png", "png"),
    WEBP("image/webp", "webp"),
    GIF("image/gif", "gif"),
    AVIF("image/avif", "avif");

    private final String mime;
    private final String extension;

    TipoImagen(String mime, String extension) {
        this.mime = mime;
        this.extension = extension;
    }

    public String mime() { return mime; }
    public String extension() { return extension; }

    /** Devuelve el tipo o null si los bytes no corresponden a una imagen aceptada */
    public static TipoImagen detectar(byte[] datos) {
        if (datos == null || datos.length < 12) {
            return null;
        }
        if ((datos[0] & 0xFF) == 0xFF && (datos[1] & 0xFF) == 0xD8 && (datos[2] & 0xFF) == 0xFF) {
            return JPG;
        }
        if ((datos[0] & 0xFF) == 0x89 && datos[1] == 'P' && datos[2] == 'N' && datos[3] == 'G') {
            return PNG;
        }
        if (datos[0] == 'G' && datos[1] == 'I' && datos[2] == 'F' && datos[3] == '8') {
            return GIF;
        }
        if (datos[0] == 'R' && datos[1] == 'I' && datos[2] == 'F' && datos[3] == 'F'
                && datos[8] == 'W' && datos[9] == 'E' && datos[10] == 'B' && datos[11] == 'P') {
            return WEBP;
        }
        // AVIF: caja "ftyp" con marca "avif" o "avis" (formato común en fotos descargadas de internet)
        if (datos[4] == 'f' && datos[5] == 't' && datos[6] == 'y' && datos[7] == 'p'
                && datos[8] == 'a' && datos[9] == 'v' && datos[10] == 'i' && (datos[11] == 'f' || datos[11] == 's')) {
            return AVIF;
        }
        return null;
    }
}
