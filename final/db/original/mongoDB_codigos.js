

// Paso 1: entrar a la base de datos (se crea al insertar el primer dato)
use truck_rental

// Paso 2: empezar limpio (solo si ya se ejecutó antes)
db.arriendos.drop()
db.log_arriendo.drop()

// Paso 3: CREATE
db.arriendos.insertMany([
  {
    id_arriendo: 1,
    fecha_ini_arriendo: new Date("2026-01-10"),
    dias_solicitados: 5,
    fecha_devolucion: null,
    cliente: { numrun_cli: 10639521, nombre: "Juan Pérez", id_comuna: 80 },
    camion: { nro_patente: "AA1001", marca: "Volvo", tipo: "Tolva", valor_arriendo_dia: 50000 }
  },
  {
    id_arriendo: 2,
    fecha_ini_arriendo: new Date("2026-02-15"),
    dias_solicitados: 10,
    fecha_devolucion: null,
    cliente: { numrun_cli: 11111111, nombre: "María Soto", id_comuna: 81 },
    camion: { nro_patente: "AA1002", marca: "Scania", tipo: "Frigorífico", valor_arriendo_dia: 65000 }
  },
  {
    id_arriendo: 3,
    fecha_ini_arriendo: new Date("2026-03-01"),
    dias_solicitados: 3,
    fecha_devolucion: null,
    cliente: { numrun_cli: 10639521, nombre: "Juan Pérez", id_comuna: 80 },
    camion: { nro_patente: "AA1001", marca: "Volvo", tipo: "Tolva", valor_arriendo_dia: 50000 }
  }
])

// Paso 4: READ
db.arriendos.find({ "camion.nro_patente": "AA1001" })

// Paso 5: UPDATE
db.arriendos.updateOne({ id_arriendo: 1 }, { $set: { dias_solicitados: 7 } })
db.arriendos.findOne({ id_arriendo: 1 })

// Paso 6: DELETE
db.arriendos.deleteOne({ id_arriendo: 3 })
db.arriendos.find()

// Paso 7: LOG de auditoría
db.log_arriendo.insertMany([
  { nivel: "FILA", operacion: "INSERT", id_arriendo: 1, fecha: new Date(), usuario: "C##TRUCK_RENTAL" },
  { nivel: "FILA", operacion: "UPDATE", id_arriendo: 1, fecha: new Date(), usuario: "C##TRUCK_RENTAL" },
  { nivel: "FILA", operacion: "DELETE", id_arriendo: 3, fecha: new Date(), usuario: "C##TRUCK_RENTAL" }
])
db.log_arriendo.find()
