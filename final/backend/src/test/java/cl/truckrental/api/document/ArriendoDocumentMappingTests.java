package cl.truckrental.api.document;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.convert.DbRefResolver;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

/**
 * Verifica que los documentos del seed de MongoDB (snake_case) se lean
 * correctamente en ArriendoDocument y sus objetos embebidos.
 * No requiere un servidor MongoDB.
 */
class ArriendoDocumentMappingTests {

    private MappingMongoConverter converter;

    @BeforeEach
    void setUp() {
        MongoCustomConversions conversions = MongoCustomConversions.create(cfg -> { });

        MongoMappingContext context = new MongoMappingContext();
        context.setInitialEntitySet(Set.of(
                ArriendoDocument.class, ClienteEmbedded.class, CamionEmbedded.class));
        // Sin esto Spring Data intenta reflejar constructores de java.time y falla en JDK 21.
        context.setSimpleTypeHolder(conversions.getSimpleTypeHolder());
        context.afterPropertiesSet();

        converter = new MappingMongoConverter(mock(DbRefResolver.class), context);
        converter.setCustomConversions(conversions);
        converter.afterPropertiesSet();
    }

    @Test
    void leeDocumentoConCamposSnakeCase() {
        Document doc = Document.parse("""
                {
                  "id_arriendo": 1,
                  "fecha_ini_arriendo": "2024-03-03",
                  "dias_solicitados": 1,
                  "fecha_devolucion": "2024-03-07",
                  "cliente": { "numrun_cli": 10639521, "nombre": "MIGUEL UVAL", "id_comuna": 85 },
                  "camion": { "nro_patente": "AA1001", "marca": "Toyota",
                              "tipo": "Trailer", "valor_arriendo_dia": 23000 }
                }
                """);

        ArriendoDocument arriendo = converter.read(ArriendoDocument.class, doc);

        assertEquals(1, arriendo.getIdArriendo());
        assertEquals("2024-03-03", arriendo.getFechaIniArriendo().toString());
        assertNotNull(arriendo.getCliente());
        assertEquals(10639521L, arriendo.getCliente().getNumrunCli());
        assertEquals(85, arriendo.getCliente().getIdComuna());
        assertNotNull(arriendo.getCamion());
        assertEquals("AA1001", arriendo.getCamion().getNroPatente());
        assertEquals(23000, arriendo.getCamion().getValorArriendoDia());
    }

    @Test
    void escribeDocumentoConCamposSnakeCase() {
        ArriendoDocument arriendo = new ArriendoDocument();
        arriendo.setIdArriendo(2);
        arriendo.setCliente(new ClienteEmbedded(11657132L, "RONNY ACUÑA", 97));
        arriendo.setCamion(new CamionEmbedded("AA1001", "Toyota", "Trailer", 23000));

        Document doc = new Document();
        converter.write(arriendo, doc);

        assertEquals(2, doc.get("id_arriendo"));
        Document cliente = (Document) doc.get("cliente");
        Document camion = (Document) doc.get("camion");
        assertEquals(11657132L, cliente.get("numrun_cli"));
        assertEquals(97, cliente.get("id_comuna"));
        assertEquals("AA1001", camion.get("nro_patente"));
        assertEquals(23000, camion.get("valor_arriendo_dia"));
    }
}
