package com.dentvision.pacientes.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba instrumentada del DAO de Pacientes contra una base de datos Room en memoria.
 * Requiere un dispositivo o emulador Android para ejecutarse (./gradlew connectedAndroidTest).
 */
@RunWith(AndroidJUnit4::class)
class PacienteDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: PacienteDao

    @Before
    fun crearBaseDeDatosEnMemoria() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.pacienteDao()
    }

    @After
    fun cerrarBaseDeDatos() {
        db.close()
    }

    @Test
    fun insertarYObtenerPacienteDevuelveLosMismosDatos() = runBlocking {
        val paciente = Paciente(
            nombreCompleto = "Carlos Ramírez",
            cedula = "1000111222",
            fechaNacimiento = "10/03/1985",
            telefono = "3011234567",
            email = "carlos@correo.com",
            direccion = "Calle 10 # 5-20",
            notas = "Control de rutina"
        )
        val id = dao.insertar(paciente)

        val recuperado = dao.obtenerPorId(id)
        assertEquals(paciente.nombreCompleto, recuperado?.nombreCompleto)
        assertEquals(paciente.cedula, recuperado?.cedula)
    }

    @Test
    fun eliminarPacienteLoRemueveDeLaBaseDeDatos() = runBlocking {
        val paciente = Paciente(
            nombreCompleto = "Laura Gómez",
            cedula = "1000333444",
            fechaNacimiento = "01/01/2000",
            telefono = "3021234567",
            email = null,
            direccion = null,
            notas = null
        )
        val id = dao.insertar(paciente)
        val guardado = dao.obtenerPorId(id)!!

        dao.eliminar(guardado)

        assertNull(dao.obtenerPorId(id))
    }

    @Test
    fun contarPorCedulaDetectaDuplicados() = runBlocking {
        dao.insertar(
            Paciente(
                nombreCompleto = "Paciente Uno",
                cedula = "1000555666",
                fechaNacimiento = "01/01/1995",
                telefono = "3001112233",
                email = null,
                direccion = null,
                notas = null
            )
        )

        val duplicados = dao.contarPorCedula("1000555666")
        assertEquals(1, duplicados)
    }
}
