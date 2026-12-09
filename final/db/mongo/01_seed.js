// ============================================================
// TRUCK RENTAL - Seed MongoDB (mongosh)
// Uso: mongosh mongodb://localhost:27017/truck_rental db/mongo/01_seed.js
//
// Deja 3 documentos espejo de los primeros arriendos de MySQL para
// poder probar las consultas de MongoDB desde el primer arranque.
// El resto se reconstruye con:
//   POST /api/arriendos/mongo/sincronizar
// La colección log_arriendo se llena con la actividad del backend
// (nivel SENTENCIA) y de los triggers de MySQL (nivel FILA).
// ============================================================

use("truck_rental");

db.arriendos.drop();
db.log_arriendo.drop();

// Índices útiles para las consultas del backend
db.arriendos.createIndex({ id_arriendo: 1 }, { unique: true });
db.arriendos.createIndex({ "camion.nro_patente": 1 });
db.arriendos.createIndex({ "cliente.numrun_cli": 1 });
db.log_arriendo.createIndex({ id_arriendo: 1, fecha: -1 });

// ------------------------------------------------------------
// Documentos espejo de arriendo_camion (ids 1, 2 y 3)
// Los datos coinciden con db/mysql/02_data.sql
// ------------------------------------------------------------
db.arriendos.insertMany([
  {
    id_arriendo: 1,
    fecha_ini_arriendo: new Date("2024-03-03"),
    dias_solicitados: 1,
    fecha_devolucion: new Date("2024-03-07"),
    cliente: { numrun_cli: 10639521, nombre: "MIGUEL UVAL", id_comuna: 85 },
    camion: { nro_patente: "AA1001", marca: "Toyota", tipo: "Trailer", valor_arriendo_dia: 23000 }
  },
  {
    id_arriendo: 2,
    fecha_ini_arriendo: new Date("2024-03-05"),
    dias_solicitados: 5,
    fecha_devolucion: new Date("2024-03-10"),
    cliente: { numrun_cli: 11657132, nombre: "RONNY ACUÑA", id_comuna: 97 },
    camion: { nro_patente: "AA1001", marca: "Toyota", tipo: "Trailer", valor_arriendo_dia: 23000 }
  },
  {
    id_arriendo: 3,
    fecha_ini_arriendo: new Date("2024-03-13"),
    dias_solicitados: 8,
    fecha_devolucion: new Date("2024-03-23"),
    cliente: { numrun_cli: 11657132, nombre: "RONNY ACUÑA", id_comuna: 97 },
    camion: { nro_patente: "AA1001", marca: "Toyota", tipo: "Trailer", valor_arriendo_dia: 23000 }
  }
]);

print("Documentos en arriendos: " + db.arriendos.countDocuments());
printjson(db.arriendos.find({ "camion.nro_patente": "AA1001" }).toArray());
