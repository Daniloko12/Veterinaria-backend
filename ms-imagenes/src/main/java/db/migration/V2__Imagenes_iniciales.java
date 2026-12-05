package db.migration;

import java.io.IOException;
import java.io.InputStream;
import java.sql.PreparedStatement;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

/**
 * ms-imagenes · V2: carga las fotos iniciales (productos y blog).
 *
 * Es una migración en Java (no SQL) porque tiene que leer los archivos de
 * src/main/resources/imagenes-iniciales y guardarlos como LONGBLOB.
 * Flyway la ejecuta una sola vez y la anota en flyway_schema_history igual que los scripts SQL.
 */
public class V2__Imagenes_iniciales extends BaseJavaMigration {

    /** nombre público, nombre original, tipo MIME */
    private static final String[][] IMAGENES = {
        {"ali-001-alimento-perro.webp", "Alimento para perros (bolsa 15 kg)", "image/webp"},
        {"jug-001-juguete-gato.webp", "Juguete para gatos", "image/webp"},
        {"acc-001-correa-perro.webp", "Correa para perros", "image/webp"},
        {"ali-002-alimento-gato.webp", "Alimento para gatos (bolsa 7 kg)", "image/webp"},
        {"jug-002-pelota-goma.webp", "Pelota de goma para perros", "image/webp"},
        {"acc-002-collar-gato.webp", "Collar ajustable para gatos", "image/webp"},
        {"hig-001-shampoo.webp", "Shampoo hipoalergénico", "image/webp"},
        {"hig-002-arena-gato.webp", "Arena sanitaria para gatos", "image/webp"},
        {"sal-001-pipeta.webp", "Pipeta antiparasitaria", "image/webp"},
        {"ali-003-snack-dental.webp", "Snack dental para perros", "image/webp"},
        {"importancia-vacunas.jpg", "Importancia de las vacunas", "image/jpeg"},
        {"cuidados-animales.jpg", "Cuidados en días calurosos", "image/jpeg"},
    };

    @Override
    public void migrate(Context context) throws Exception {
        String sql = "INSERT INTO imagenes (nombre, nombre_original, tipo, tamano, datos, creada_en) "
                + "VALUES (?, ?, ?, ?, ?, UTC_TIMESTAMP(6))";
        try (PreparedStatement insertar = context.getConnection().prepareStatement(sql)) {
            for (String[] imagen : IMAGENES) {
                byte[] datos = leer("imagenes-iniciales/" + imagen[0]);
                insertar.setString(1, imagen[0]);
                insertar.setString(2, imagen[1]);
                insertar.setString(3, imagen[2]);
                insertar.setLong(4, datos.length);
                insertar.setBytes(5, datos);
                insertar.executeUpdate();
            }
        }
    }

    private byte[] leer(String ruta) throws IOException {
        try (InputStream entrada = V2__Imagenes_iniciales.class.getClassLoader().getResourceAsStream(ruta)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontró el archivo " + ruta);
            }
            return entrada.readAllBytes();
        }
    }
}
