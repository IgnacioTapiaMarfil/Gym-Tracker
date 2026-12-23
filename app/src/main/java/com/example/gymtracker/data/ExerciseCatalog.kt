package com.example.gymtracker.data

import com.example.gymtracker.data.Muscle.ABDOMINALES
import com.example.gymtracker.data.Muscle.ABDUCTORES
import com.example.gymtracker.data.Muscle.ADUCTORES
import com.example.gymtracker.data.Muscle.ANTEBRAZO
import com.example.gymtracker.data.Muscle.BICEPS
import com.example.gymtracker.data.Muscle.BRAQUIAL
import com.example.gymtracker.data.Muscle.CUADRICEPS
import com.example.gymtracker.data.Muscle.CUELLO
import com.example.gymtracker.data.Muscle.DORSAL
import com.example.gymtracker.data.Muscle.GEMELOS
import com.example.gymtracker.data.Muscle.GLUTEOS
import com.example.gymtracker.data.Muscle.GLUTEO_MEDIO
import com.example.gymtracker.data.Muscle.HOMBRO_ANT
import com.example.gymtracker.data.Muscle.HOMBRO_LAT
import com.example.gymtracker.data.Muscle.HOMBRO_POST
import com.example.gymtracker.data.Muscle.ISQUIOS
import com.example.gymtracker.data.Muscle.LUMBARES
import com.example.gymtracker.data.Muscle.OBLICUOS
import com.example.gymtracker.data.Muscle.PECHO
import com.example.gymtracker.data.Muscle.PECHO_SUP
import com.example.gymtracker.data.Muscle.REDONDO
import com.example.gymtracker.data.Muscle.SERRATO
import com.example.gymtracker.data.Muscle.TIBIAL
import com.example.gymtracker.data.Muscle.TRAPECIO
import com.example.gymtracker.data.Muscle.TRICEPS

/** Un ejercicio de la lista que trae la app. */
data class CatalogExercise(
    val name: String,
    val gear: String,
    val muscles: MuscleSelection,
    /** Compuesto (varias articulaciones) o de aislamiento. */
    val compound: Boolean,
    /** Id de su animación en [com.example.gymtracker.ui.exercise.Moves]; null si no tiene. */
    val move: String? = null,
    /** Otros nombres con los que se reconoce ("Contractor" = "Aperturas | Máquina"). */
    val aliases: List<String> = emptyList(),
) {
    /** Grupo de la lista: el del primer músculo principal. */
    val group: MuscleGroup get() = muscles.primary.first().group
}

private const val BAR = "Barra"
private const val DB = "Mancuernas"
private const val CAB = "Polea"
private const val MAC = "Máquina"
private const val BW = "Peso corporal"
private const val LAS = "Con lastre"
private const val OTR = "Otro"

/** La lista de ejercicios de fuerza que trae la app, con sus músculos. */
object ExerciseCatalog {

    val all: List<CatalogExercise> = buildList {
        fun ex(
            name: String,
            gear: String,
            p: List<Muscle>,
            s: List<Muscle> = emptyList(),
            compound: Boolean = false,
            move: String? = null,
            alias: List<String> = emptyList(),
        ) = add(CatalogExercise(name, gear, MuscleSelection(p.toSet(), s.toSet()), compound, move, alias))

        // ---------------------------------------------------------------- Pecho
        val banca = listOf("Press de banca", "Press plano", "Press banca plano", "Press de banca plano")
        ex("Press banca", BAR, listOf(PECHO, PECHO_SUP), listOf(HOMBRO_ANT, TRICEPS), true, "press_banca", banca)
        ex("Press banca", DB, listOf(PECHO, PECHO_SUP), listOf(HOMBRO_ANT, TRICEPS), true, "press_banca_m", banca)
        ex("Press banca en multipower", MAC, listOf(PECHO, PECHO_SUP), listOf(HOMBRO_ANT, TRICEPS), true, move = "press_banca_maq", alias = listOf("Press banca", "Press banca en máquina", "Press banca smith"))
        val inclinado = listOf("Press banca inclinado", "Press de banca inclinado", "Press inclinado con barra")
        ex("Press inclinado", BAR, listOf(PECHO_SUP), listOf(PECHO, HOMBRO_ANT, TRICEPS), true, "press_inclinado", inclinado)
        ex("Press inclinado", DB, listOf(PECHO_SUP), listOf(PECHO, HOMBRO_ANT, TRICEPS), true, "press_inclinado_m", inclinado + "Press inclinado con mancuernas")
        ex("Press inclinado en multipower", MAC, listOf(PECHO_SUP), listOf(PECHO, HOMBRO_ANT, TRICEPS), true, move = "press_inclinado_maq", alias = listOf("Press inclinado", "Press inclinado en máquina", "Press inclinado smith"))
        val declinado = listOf("Press banca declinado", "Press de banca declinado")
        ex("Press declinado", BAR, listOf(PECHO), listOf(TRICEPS, HOMBRO_ANT), true, move = "press_declinado", alias = declinado)
        ex("Press declinado", DB, listOf(PECHO), listOf(TRICEPS, HOMBRO_ANT), true, move = "press_declinado_m", alias = declinado)
        ex("Press de pecho", MAC, listOf(PECHO, PECHO_SUP), listOf(HOMBRO_ANT, TRICEPS), true, move = "press_pecho_maq", alias = listOf("Press pecho", "Chest press", "Press de pecho sentado"))
        ex("Aperturas", DB, listOf(PECHO, PECHO_SUP), listOf(HOMBRO_ANT), move = "aperturas", alias = listOf("Aperturas planas", "Aperturas con mancuernas", "Aperturas en banco plano"))
        ex("Aperturas inclinadas", DB, listOf(PECHO_SUP), listOf(PECHO, HOMBRO_ANT), move = "aperturas", alias = listOf("Aperturas en banco inclinado"))
        ex("Aperturas", MAC, listOf(PECHO, PECHO_SUP), listOf(HOMBRO_ANT), move = "aperturas_maq", alias = listOf("Contractor", "Pec deck", "Peck deck", "Mariposa", "Contractora"))
        ex("Cruces", CAB, listOf(PECHO), listOf(PECHO_SUP, HOMBRO_ANT), move = "cruces_polea", alias = listOf("Cruce de poleas", "Cruces en polea", "Crossover", "Cruces de polea", "Aperturas en polea"))
        ex("Cruces bajos", CAB, listOf(PECHO_SUP), listOf(PECHO, HOMBRO_ANT), move = "cruces_bajos", alias = listOf("Cruces de abajo arriba", "Cruces de polea baja"))
        ex("Fondos", BW, listOf(PECHO, TRICEPS), listOf(HOMBRO_ANT), true, "fondos", listOf("Fondos en paralelas", "Dips", "Fondos de pecho"))
        ex("Fondos", LAS, listOf(PECHO, TRICEPS), listOf(HOMBRO_ANT), true, "fondos_lastre", listOf("Fondos lastrados", "Fondos en paralelas"))
        ex("Fondos", MAC, listOf(PECHO, TRICEPS), listOf(HOMBRO_ANT), true, "fondos_maq", listOf("Fondos asistidos", "Fondos en máquina"))
        ex("Flexiones", BW, listOf(PECHO), listOf(TRICEPS, HOMBRO_ANT, ABDOMINALES), true, "flexiones", listOf("Flexiones de brazos", "Push ups", "Lagartijas"))
        ex("Flexiones diamante", BW, listOf(TRICEPS), listOf(PECHO, HOMBRO_ANT), true, move = "flexiones", alias = listOf("Flexiones cerradas"))
        ex("Pullover", DB, listOf(PECHO, DORSAL), listOf(TRICEPS, SERRATO), move = "pullover", alias = listOf("Pull over", "Pullover con mancuerna"))
        ex("Pullover", CAB, listOf(DORSAL), listOf(REDONDO, TRICEPS), move = "pullover_polea", alias = listOf("Jalón con brazos rectos", "Pulldown brazos rectos", "Pullover en polea"))

        // ---------------------------------------------------------------- Espalda
        ex("Dominadas", BW, listOf(DORSAL), listOf(BICEPS, REDONDO, BRAQUIAL, ANTEBRAZO), true, "dominadas", listOf("Pull ups", "Dominadas pronas", "Dominada"))
        ex("Dominadas", LAS, listOf(DORSAL), listOf(BICEPS, REDONDO, BRAQUIAL, ANTEBRAZO), true, "dominadas_lastre", listOf("Dominadas lastradas", "Dominada"))
        ex("Dominadas asistidas", MAC, listOf(DORSAL), listOf(BICEPS, REDONDO, BRAQUIAL), true, "dominadas_asistidas", listOf("Dominadas", "Dominada asistida", "Dominadas en máquina"))
        ex("Dominadas supinas", BW, listOf(DORSAL, BICEPS), listOf(REDONDO, BRAQUIAL), true, "dominadas_cerradas", listOf("Chin ups", "Dominadas agarre supino"))
        ex("Dominadas supinas", LAS, listOf(DORSAL, BICEPS), listOf(REDONDO, BRAQUIAL), true, "dominadas_cerradas_lastre", listOf("Chin ups lastradas"))
        ex("Jalón al pecho", CAB, listOf(DORSAL), listOf(BICEPS, REDONDO, BRAQUIAL), true, "jalon", listOf("Jalón", "Jalón dorsal", "Jalón polea alta", "Lat pulldown", "Jalón al pecho agarre ancho", "Jalón a la polea"))
        ex("Jalón al pecho", MAC, listOf(DORSAL), listOf(BICEPS, REDONDO, BRAQUIAL), true, "jalon_maq", listOf("Jalón", "Jalón en máquina", "Jalón dorsal"))
        ex("Jalón agarre estrecho", CAB, listOf(DORSAL), listOf(BICEPS, REDONDO, BRAQUIAL), true, "jalon_estrecho", listOf("Jalón cerrado", "Jalón agarre cerrado", "Jalón con triángulo"))
        ex("Jalón supino", CAB, listOf(DORSAL, BICEPS), listOf(REDONDO, BRAQUIAL), true, "jalon_supino", listOf("Jalón agarre supino", "Jalón al pecho supino"))
        ex("Remo", BAR, listOf(DORSAL, REDONDO, TRAPECIO), listOf(HOMBRO_POST, BICEPS, LUMBARES), true, "remo_barra", listOf("Remo con barra", "Remo inclinado", "Remo barra", "Remo inclinado con barra"))
        ex("Remo Pendlay", BAR, listOf(DORSAL, REDONDO, TRAPECIO), listOf(HOMBRO_POST, BICEPS, LUMBARES), true, "remo_pendlay")
        ex("Remo", DB, listOf(DORSAL, REDONDO), listOf(HOMBRO_POST, BICEPS, TRAPECIO), true, "remo_mancuerna", listOf("Remo con mancuerna", "Remo a una mano", "Remo unilateral", "Remo con mancuernas"))
        ex("Remo", CAB, listOf(DORSAL, REDONDO, TRAPECIO), listOf(BICEPS, HOMBRO_POST), true, "remo_polea", listOf("Remo en polea baja", "Remo sentado", "Remo polea baja", "Remo gironda", "Remo en polea"))
        ex("Remo", MAC, listOf(DORSAL, REDONDO, TRAPECIO), listOf(BICEPS, HOMBRO_POST), true, move = "remo_maq", alias = listOf("Remo en máquina", "Remo sentado en máquina"))
        ex("Remo en T", BAR, listOf(DORSAL, REDONDO, TRAPECIO), listOf(BICEPS, HOMBRO_POST, LUMBARES), true, move = "remo_t", alias = listOf("Remo T", "Remo en punta", "Remo con barra T"))
        ex("Remo en T", MAC, listOf(DORSAL, REDONDO, TRAPECIO), listOf(BICEPS, HOMBRO_POST), true, move = "remo_t_maq", alias = listOf("Remo T", "Remo en T con apoyo"))
        ex("Remo con apoyo en el pecho", DB, listOf(DORSAL, REDONDO, TRAPECIO), listOf(HOMBRO_POST, BICEPS), true, move = "remo_apoyo", alias = listOf("Remo en banco inclinado", "Remo con apoyo en pecho", "Remo pecho apoyado"))
        ex("Remo unilateral", CAB, listOf(DORSAL, REDONDO), listOf(BICEPS, HOMBRO_POST), true, move = "remo_unilateral_polea", alias = listOf("Remo a una mano en polea", "Remo unilateral en polea"))
        ex("Dominadas neutras", BW, listOf(DORSAL, BRAQUIAL), listOf(BICEPS, REDONDO), true, "dominadas_cerradas", listOf("Dominadas agarre neutro", "Dominadas en paralelo"))
        ex("Rack pull", BAR, listOf(LUMBARES, TRAPECIO, GLUTEOS), listOf(ISQUIOS, ANTEBRAZO), true, move = "rack_pull", alias = listOf("Peso muerto parcial", "Peso muerto desde bloques"))
        ex("Remo invertido", BW, listOf(DORSAL, REDONDO), listOf(BICEPS, HOMBRO_POST), true, move = "remo_invertido", alias = listOf("Remo australiano", "Dominadas australianas"))
        ex("Peso muerto", BAR, listOf(GLUTEOS, ISQUIOS, LUMBARES), listOf(CUADRICEPS, TRAPECIO, ANTEBRAZO, DORSAL), true, "peso_muerto", listOf("Peso muerto convencional", "Deadlift"))
        ex("Peso muerto", DB, listOf(GLUTEOS, ISQUIOS, LUMBARES), listOf(CUADRICEPS, TRAPECIO, ANTEBRAZO), true, move = "peso_muerto_m", alias = listOf("Peso muerto con mancuernas"))
        ex("Peso muerto sumo", BAR, listOf(GLUTEOS, ADUCTORES, CUADRICEPS), listOf(ISQUIOS, LUMBARES, TRAPECIO), true, move = "peso_muerto_sumo", alias = listOf("Sumo"))
        ex("Hiperextensiones", BW, listOf(LUMBARES), listOf(GLUTEOS, ISQUIOS), move = "hiperextensiones", alias = listOf("Extensiones lumbares", "Hiperextensión", "Banco romano", "Extensión lumbar"))
        ex("Hiperextensiones", LAS, listOf(LUMBARES), listOf(GLUTEOS, ISQUIOS), move = "hiperextensiones_lastre", alias = listOf("Hiperextensiones con disco", "Extensiones lumbares"))
        ex("Buenos días", BAR, listOf(ISQUIOS, LUMBARES), listOf(GLUTEOS), true, move = "buenos_dias", alias = listOf("Good morning"))
        ex("Encogimientos", DB, listOf(TRAPECIO), listOf(ANTEBRAZO), move = "encogimientos", alias = listOf("Encogimientos de hombros", "Shrugs", "Encogimiento de hombros"))
        ex("Encogimientos", BAR, listOf(TRAPECIO), listOf(ANTEBRAZO), move = "encogimientos_b", alias = listOf("Encogimientos de hombros", "Shrugs"))
        ex("Face pull", CAB, listOf(HOMBRO_POST), listOf(TRAPECIO, REDONDO), move = "face_pull", alias = listOf("Facepull", "Face pulls", "Tirón a la cara"))
        ex("Pájaros", DB, listOf(HOMBRO_POST), listOf(TRAPECIO, REDONDO), move = "pajaros", alias = listOf("Pájaro", "Elevaciones posteriores", "Vuelos posteriores", "Pájaros con mancuernas"))
        ex("Pájaros", MAC, listOf(HOMBRO_POST), listOf(TRAPECIO, REDONDO), move = "pajaros_maq", alias = listOf("Contractor invertido", "Pec deck invertido", "Aperturas invertidas", "Pájaros en máquina"))
        ex("Pájaros", CAB, listOf(HOMBRO_POST), listOf(TRAPECIO, REDONDO), move = "pajaros_polea", alias = listOf("Cruces invertidos", "Pájaros en polea"))

        // ---------------------------------------------------------------- Hombro
        ex("Press militar", BAR, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, TRICEPS, TRAPECIO), true, "press_militar", listOf("Press de hombro con barra", "Press militar de pie", "Overhead press", "Press militar con barra"))
        ex("Press de hombro", DB, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, TRICEPS), true, "press_hombro_m", listOf("Press militar con mancuernas", "Press de hombros", "Press hombro", "Press militar"))
        ex("Press de hombro", MAC, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, TRICEPS), true, move = "press_hombro_maq", alias = listOf("Press militar en máquina", "Press de hombros", "Press hombro", "Press militar"))
        ex("Press militar sentado", BAR, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, TRICEPS), true, move = "press_militar_sentado", alias = listOf("Press de hombro sentado con barra"))
        ex("Press Arnold", DB, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, TRICEPS), true, move = "press_arnold", alias = listOf("Arnold press"))
        ex("Elevaciones laterales", DB, listOf(HOMBRO_LAT), listOf(TRAPECIO, HOMBRO_ANT), move = "laterales", alias = listOf("Elevación lateral", "Laterales", "Vuelos laterales", "Elevaciones laterales con mancuernas"))
        ex("Elevaciones laterales", CAB, listOf(HOMBRO_LAT), listOf(TRAPECIO, HOMBRO_ANT), move = "laterales_polea", alias = listOf("Elevación lateral", "Laterales", "Laterales en polea"))
        ex("Elevaciones laterales", MAC, listOf(HOMBRO_LAT), listOf(TRAPECIO), move = "laterales_maq", alias = listOf("Elevación lateral", "Laterales", "Laterales en máquina"))
        ex("Elevaciones frontales", DB, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, PECHO_SUP), move = "elev_frontales", alias = listOf("Elevación frontal", "Frontales"))
        ex("Elevaciones frontales", BAR, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, PECHO_SUP), move = "elev_frontales_b", alias = listOf("Elevación frontal", "Frontales"))
        ex("Elevaciones frontales", CAB, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, PECHO_SUP), move = "elev_frontales_polea", alias = listOf("Elevación frontal", "Frontales"))
        ex("Elevaciones frontales con disco", OTR, listOf(HOMBRO_ANT), listOf(HOMBRO_LAT, PECHO_SUP), move = "elev_frontales_disco", alias = listOf("Elevaciones frontales", "Elevación frontal con disco", "Frontales con disco"))
        ex("Remo al mentón", BAR, listOf(HOMBRO_LAT, TRAPECIO), listOf(HOMBRO_ANT, BICEPS), true, move = "remo_menton", alias = listOf("Remo al cuello", "Remo vertical", "Remo al mentón con barra"))
        ex("Remo al mentón", CAB, listOf(HOMBRO_LAT, TRAPECIO), listOf(HOMBRO_ANT, BICEPS), true, move = "remo_menton_polea", alias = listOf("Remo al cuello", "Remo vertical"))
        ex("Remo al mentón", DB, listOf(HOMBRO_LAT, TRAPECIO), listOf(HOMBRO_ANT, BICEPS), true, move = "remo_menton_m", alias = listOf("Remo al cuello", "Remo vertical"))

        // ---------------------------------------------------------------- Brazos
        val curl = listOf("Curl de bíceps", "Curl bíceps", "Bíceps")
        ex("Curl", BAR, listOf(BICEPS), listOf(BRAQUIAL, ANTEBRAZO), move = "curl_barra", alias = curl + "Curl con barra")
        ex("Curl con barra Z", BAR, listOf(BICEPS), listOf(BRAQUIAL, ANTEBRAZO), move = "curl_barra", alias = listOf("Curl barra Z", "Curl EZ", "Curl con barra EZ"))
        ex("Curl", DB, listOf(BICEPS), listOf(BRAQUIAL, ANTEBRAZO), move = "curl_m", alias = curl + listOf("Curl con mancuernas", "Curl alterno", "Curl alterno con mancuernas"))
        ex("Curl martillo", DB, listOf(BRAQUIAL, ANTEBRAZO), listOf(BICEPS), move = "curl_martillo", alias = listOf("Martillo", "Curl de martillo", "Curl martillo con mancuernas"))
        ex("Curl martillo", CAB, listOf(BRAQUIAL, ANTEBRAZO), listOf(BICEPS), move = "curl_polea_cuerda", alias = listOf("Martillo en polea", "Curl martillo con cuerda"))
        ex("Curl", CAB, listOf(BICEPS), listOf(BRAQUIAL, ANTEBRAZO), move = "curl_polea", alias = curl + listOf("Curl en polea", "Curl polea baja"))
        ex("Curl predicador", BAR, listOf(BICEPS), listOf(BRAQUIAL), move = "curl_predicador", alias = listOf("Curl Scott", "Curl banco Scott", "Curl en banco Scott"))
        ex("Curl predicador", DB, listOf(BICEPS), listOf(BRAQUIAL), move = "curl_predicador_m", alias = listOf("Curl Scott", "Curl banco Scott"))
        ex("Curl predicador", MAC, listOf(BICEPS), listOf(BRAQUIAL), move = "curl_predicador_maq", alias = listOf("Curl Scott", "Curl Scott en máquina", "Curl", "Curl en máquina"))
        ex("Curl concentrado", DB, listOf(BICEPS), listOf(BRAQUIAL), move = "curl_concentrado", alias = listOf("Curl de concentración"))
        ex("Curl inclinado", DB, listOf(BICEPS), listOf(BRAQUIAL), move = "curl_inclinado", alias = listOf("Curl en banco inclinado"))
        ex("Curl araña", BAR, listOf(BICEPS), listOf(BRAQUIAL), move = "curl_arana", alias = listOf("Spider curl", "Curl spider"))
        ex("Curl invertido", BAR, listOf(ANTEBRAZO, BRAQUIAL), listOf(BICEPS), move = "curl_barra", alias = listOf("Curl agarre prono", "Curl inverso"))
        ex("Curl de muñeca", BAR, listOf(ANTEBRAZO), move = "curl_muneca_barra", alias = listOf("Flexión de muñeca", "Antebrazo con barra"))
        ex("Curl de muñeca", DB, listOf(ANTEBRAZO), move = "curl_muneca", alias = listOf("Flexión de muñeca", "Antebrazo con mancuerna"))
        val tricepsPolea = listOf("Extensión de tríceps en polea", "Tríceps en polea", "Jalón de tríceps", "Pushdown", "Tríceps polea", "Extensiones de tríceps")
        ex("Extensión de tríceps", CAB, listOf(TRICEPS), move = "ext_triceps", alias = tricepsPolea)
        ex("Extensión de tríceps con cuerda", CAB, listOf(TRICEPS), move = "ext_triceps_cuerda", alias = listOf("Tríceps con cuerda", "Tríceps en polea con cuerda", "Extensión con cuerda"))
        ex("Extensión de tríceps sobre la cabeza", CAB, listOf(TRICEPS), move = "ext_triceps_cabeza_polea", alias = listOf("Extensión de tríceps tras nuca", "Tríceps tras nuca", "Extensión tras nuca"))
        ex("Extensión de tríceps sobre la cabeza", DB, listOf(TRICEPS), move = "ext_triceps_cabeza", alias = listOf("Extensión tras nuca", "Tríceps tras nuca", "Copa", "Extensión de tríceps tras nuca"))
        ex("Extensión de tríceps", MAC, listOf(TRICEPS), move = "ext_triceps_maq", alias = listOf("Tríceps en máquina", "Extensiones de tríceps"))
        ex("Press francés", BAR, listOf(TRICEPS), move = "press_frances", alias = listOf("Press francés con barra Z", "Rompecráneos", "Skull crusher", "Press francés con barra"))
        ex("Press francés", DB, listOf(TRICEPS), move = "press_frances_m", alias = listOf("Press francés con mancuernas", "Rompecráneos"))
        ex("Patada de tríceps", DB, listOf(TRICEPS), move = "patada_triceps", alias = listOf("Patada de tríceps con mancuerna", "Kickback", "Patadas de tríceps"))
        ex("Patada de tríceps", CAB, listOf(TRICEPS), move = "patada_triceps_polea", alias = listOf("Patada de tríceps en polea", "Kickback en polea"))
        ex("Press banca agarre estrecho", BAR, listOf(TRICEPS, PECHO), listOf(HOMBRO_ANT), true, move = "press_banca", alias = listOf("Press cerrado", "Press banca cerrado", "Press de banca agarre cerrado"))
        ex("Fondos entre bancos", BW, listOf(TRICEPS), listOf(PECHO, HOMBRO_ANT), true, move = "fondos_bancos", alias = listOf("Fondos en banco", "Fondos de tríceps"))

        // ---------------------------------------------------------------- Pierna
        ex("Sentadilla", BAR, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS, LUMBARES), true, "sentadilla", listOf("Sentadilla trasera", "Sentadilla con barra", "Squat", "Sentadillas"))
        ex("Sentadilla frontal", BAR, listOf(CUADRICEPS), listOf(GLUTEOS, ADUCTORES, ABDOMINALES), true, move = "sentadilla_frontal", alias = listOf("Front squat"))
        ex("Sentadilla en multipower", MAC, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS), true, move = "sentadilla_multi", alias = listOf("Sentadilla", "Sentadilla en máquina", "Sentadilla smith", "Sentadillas"))
        ex("Sentadilla hack", MAC, listOf(CUADRICEPS), listOf(GLUTEOS, ADUCTORES), true, move = "sentadilla_hack", alias = listOf("Hack squat", "Sentadilla jaca", "Hack"))
        ex("Sentadilla goblet", DB, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ABDOMINALES), true, move = "sentadilla_goblet", alias = listOf("Sentadilla copa", "Goblet squat"))
        ex("Sentadilla", BW, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS), true, "sentadilla_pc", listOf("Sentadilla sin peso", "Sentadilla libre", "Sentadillas"))
        ex("Sentadilla sumo", DB, listOf(CUADRICEPS, ADUCTORES, GLUTEOS), listOf(ISQUIOS), true, move = "sentadilla_sumo", alias = listOf("Sentadilla sumo con mancuerna", "Sumo squat"))
        ex("Sentadilla pendular", MAC, listOf(CUADRICEPS), listOf(GLUTEOS, ADUCTORES), true, move = "sentadilla_pendular", alias = listOf("Péndulo", "Pendulum squat", "Sentadilla péndulo"))
        ex("Prensa horizontal", MAC, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS), true, move = "prensa_horizontal", alias = listOf("Prensa sentado", "Prensa horizontal de piernas"))
        val bulgara = listOf("Búlgara", "Split squat búlgaro", "Sentadilla búlgara con mancuernas", "Sentadillas búlgaras")
        ex("Sentadilla búlgara", DB, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS), true, "bulgara", bulgara)
        ex("Sentadilla búlgara", BW, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS), true, "bulgara_pc", bulgara)
        ex("Sentadilla búlgara", BAR, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS), true, move = "bulgara_b", alias = bulgara)
        ex("Prensa", MAC, listOf(CUADRICEPS, GLUTEOS), listOf(ADUCTORES, ISQUIOS), true, "prensa", listOf("Prensa de piernas", "Prensa inclinada", "Leg press", "Prensa 45", "Prensa de pierna"))
        ex("Extensión de cuádriceps", MAC, listOf(CUADRICEPS), move = "ext_cuadriceps", alias = listOf("Extensiones de cuádriceps", "Extensión de piernas", "Cuádriceps en máquina", "Sillón de cuádriceps", "Extensiones de piernas", "Cuádriceps"))
        ex("Curl femoral", MAC, listOf(ISQUIOS), listOf(GEMELOS), move = "curl_femoral", alias = listOf("Curl femoral tumbado", "Curl de isquios", "Femoral", "Curl de piernas", "Femorales", "Curl femoral acostado"))
        ex("Curl femoral sentado", MAC, listOf(ISQUIOS), listOf(GEMELOS), move = "curl_femoral_sentado", alias = listOf("Femoral sentado", "Curl de isquios sentado"))
        val zancada = listOf("Zancada", "Lunges", "Tijeras", "Estocadas", "Zancadas con mancuernas")
        ex("Zancadas", DB, listOf(CUADRICEPS, GLUTEOS), listOf(ISQUIOS, ADUCTORES), true, "zancadas", zancada)
        ex("Zancadas", BAR, listOf(CUADRICEPS, GLUTEOS), listOf(ISQUIOS, ADUCTORES), true, move = "zancadas_b", alias = zancada)
        ex("Zancadas", BW, listOf(CUADRICEPS, GLUTEOS), listOf(ISQUIOS, ADUCTORES), true, "zancadas_pc", zancada)
        ex("Zancadas caminando", DB, listOf(CUADRICEPS, GLUTEOS), listOf(ISQUIOS, ADUCTORES), true, move = "zancadas", alias = listOf("Zancadas andando", "Walking lunges", "Zancadas en movimiento"))
        ex("Zancada inversa", DB, listOf(GLUTEOS, CUADRICEPS), listOf(ISQUIOS), true, move = "zancadas", alias = listOf("Zancada hacia atrás", "Zancadas inversas", "Reverse lunge"))
        ex("Curl nórdico", BW, listOf(ISQUIOS), listOf(GEMELOS), move = "curl_nordico", alias = listOf("Nordic curl", "Curl femoral nórdico", "Nórdicos"))
        val rumano = listOf("Rumano", "PMR", "Peso muerto piernas rígidas", "Peso muerto con piernas rígidas", "Peso muerto rumano con barra")
        ex("Peso muerto rumano", BAR, listOf(ISQUIOS, GLUTEOS), listOf(LUMBARES, ANTEBRAZO), true, "rumano", rumano)
        ex("Peso muerto rumano", DB, listOf(ISQUIOS, GLUTEOS), listOf(LUMBARES, ANTEBRAZO), true, "rumano_m", rumano)
        ex("Hip thrust", BAR, listOf(GLUTEOS), listOf(ISQUIOS, CUADRICEPS, GLUTEO_MEDIO), true, "hip_thrust", listOf("Empuje de cadera", "Hip thrusts", "Puente de glúteo con barra"))
        ex("Hip thrust", MAC, listOf(GLUTEOS), listOf(ISQUIOS, GLUTEO_MEDIO), true, move = "hip_thrust_maq", alias = listOf("Empuje de cadera", "Hip thrust en máquina"))
        ex("Puente de glúteo", BW, listOf(GLUTEOS), listOf(ISQUIOS), move = "puente_gluteo", alias = listOf("Puente de glúteos", "Glute bridge", "Puente"))
        ex("Patada de glúteo", CAB, listOf(GLUTEOS), listOf(ISQUIOS, GLUTEO_MEDIO), move = "patada_gluteo_polea", alias = listOf("Patada de glúteo en polea", "Kickback de glúteo", "Patadas de glúteo"))
        ex("Patada de glúteo", MAC, listOf(GLUTEOS), listOf(ISQUIOS), move = "patada_gluteo", alias = listOf("Patada de glúteo en máquina", "Patadas de glúteo"))
        ex("Abducción de cadera", MAC, listOf(GLUTEO_MEDIO, ABDUCTORES), listOf(GLUTEOS), move = "abduccion_maq", alias = listOf("Abductores", "Máquina de abductores", "Abducción", "Abductor"))
        ex("Abducción de cadera", CAB, listOf(GLUTEO_MEDIO, ABDUCTORES), listOf(GLUTEOS), move = "abduccion_polea", alias = listOf("Abductores en polea", "Abducción en polea"))
        ex("Aducción de cadera", MAC, listOf(ADUCTORES), move = "aduccion_maq", alias = listOf("Aductores", "Máquina de aductores", "Aducción", "Aductor"))
        ex("Subidas al banco", DB, listOf(CUADRICEPS, GLUTEOS), listOf(ISQUIOS), true, move = "subidas_banco", alias = listOf("Step up", "Subida al cajón", "Step ups", "Subidas al cajón"))
        val gemelos = listOf("Gemelos", "Elevación de talones", "Elevaciones de gemelos", "Gemelo")
        ex("Elevación de gemelos", MAC, listOf(GEMELOS), move = "gemelos_maq", alias = gemelos + listOf("Elevación de gemelos de pie", "Gemelos de pie", "Gemelos en máquina"))
        ex("Elevación de gemelos sentado", MAC, listOf(GEMELOS), move = "gemelos_sentado", alias = listOf("Gemelos sentado", "Sóleo", "Gemelos sentado en máquina"))
        ex("Elevación de gemelos", DB, listOf(GEMELOS), move = "gemelos_m", alias = gemelos + "Gemelos con mancuernas")
        ex("Elevación de gemelos", BW, listOf(GEMELOS), move = "gemelos", alias = gemelos)
        ex("Elevación de gemelos", BAR, listOf(GEMELOS), move = "gemelos_b", alias = gemelos)
        ex("Gemelos en prensa", MAC, listOf(GEMELOS), move = "gemelos_prensa", alias = listOf("Gemelos prensa", "Elevación de gemelos en prensa"))
        ex("Elevación de puntas", BW, listOf(TIBIAL), move = "elev_puntas", alias = listOf("Tibiales", "Elevación de tibiales"))

        // ---------------------------------------------------------------- Abdomen y otros
        ex("Crunch", BW, listOf(ABDOMINALES), listOf(OBLICUOS), move = "crunch", alias = listOf("Abdominales", "Encogimientos abdominales", "Crunch abdominal", "Crunches"))
        ex("Crunch", CAB, listOf(ABDOMINALES), listOf(OBLICUOS), move = "crunch_polea", alias = listOf("Crunch en polea", "Crunch de rodillas", "Abdominales en polea"))
        ex("Crunch", MAC, listOf(ABDOMINALES), listOf(OBLICUOS), move = "crunch_maq", alias = listOf("Abdominales en máquina", "Crunch en máquina"))
        ex("Crunch inverso", BW, listOf(ABDOMINALES), listOf(OBLICUOS), move = "crunch_inverso", alias = listOf("Crunch invertido", "Encogimientos inversos"))
        ex("Sit up", BW, listOf(ABDOMINALES), listOf(OBLICUOS), move = "sit_up", alias = listOf("Sit ups", "Abdominales completos", "Sit-up"))
        ex("Escaladores", BW, listOf(ABDOMINALES), listOf(HOMBRO_ANT, CUADRICEPS, OBLICUOS), true, move = "escaladores", alias = listOf("Mountain climbers", "Escalador"))
        ex("Burpees", BW, listOf(CUADRICEPS, PECHO), listOf(GLUTEOS, HOMBRO_ANT, TRICEPS, ABDOMINALES), true, move = "burpees", alias = listOf("Burpee"))
        ex("Crunch bicicleta", BW, listOf(ABDOMINALES, OBLICUOS), move = "crunch_bicicleta", alias = listOf("Bicicleta", "Abdominales bicicleta"))
        ex("Plancha", BW, listOf(ABDOMINALES), listOf(OBLICUOS, HOMBRO_ANT, GLUTEOS), move = "plancha", alias = listOf("Plancha abdominal", "Plank", "Plancha frontal"))
        ex("Plancha lateral", BW, listOf(OBLICUOS), listOf(ABDOMINALES, GLUTEO_MEDIO), move = "plancha_lateral", alias = listOf("Side plank"))
        ex("Elevación de piernas", BW, listOf(ABDOMINALES), listOf(OBLICUOS), move = "elev_piernas", alias = listOf("Elevaciones de piernas", "Elevación de piernas tumbado", "Leg raises"))
        ex("Elevación de piernas colgado", BW, listOf(ABDOMINALES), listOf(OBLICUOS, ANTEBRAZO), move = "elev_piernas_colgado", alias = listOf("Elevación de rodillas colgado", "Elevaciones colgado", "Elevaciones de piernas colgado"))
        ex("Elevación de piernas en paralelas", BW, listOf(ABDOMINALES), listOf(OBLICUOS), move = "elev_piernas_paralelas", alias = listOf("Capitán", "Silla romana", "Elevación de rodillas en paralelas"))
        ex("Rueda abdominal", OTR, listOf(ABDOMINALES), listOf(DORSAL, OBLICUOS), move = "rueda_abdominal", alias = listOf("Rueda", "Ab wheel", "Rodillo abdominal"))
        ex("Giros rusos", OTR, listOf(OBLICUOS), listOf(ABDOMINALES), move = "giros_rusos", alias = listOf("Russian twist", "Giro ruso"))
        ex("Leñador", CAB, listOf(OBLICUOS), listOf(ABDOMINALES, HOMBRO_ANT), move = "lenador", alias = listOf("Woodchopper", "Leñadores"))
        ex("Pallof press", CAB, listOf(OBLICUOS, ABDOMINALES), move = "pallof", alias = listOf("Press Pallof"))
        ex("Dead bug", BW, listOf(ABDOMINALES), listOf(OBLICUOS), move = "dead_bug", alias = listOf("Bicho muerto"))
        ex("Paseo del granjero", DB, listOf(ANTEBRAZO, TRAPECIO), listOf(ABDOMINALES, OBLICUOS), true, move = "paseo_granjero", alias = listOf("Farmer walk", "Paseo de granjero"))
        ex("Swing con kettlebell", OTR, listOf(GLUTEOS, ISQUIOS), listOf(LUMBARES, HOMBRO_ANT), true, move = "swing", alias = listOf("Kettlebell swing", "Swing ruso"))
        ex("Cargada de potencia", BAR, listOf(GLUTEOS, CUADRICEPS, TRAPECIO), listOf(ISQUIOS, HOMBRO_ANT, LUMBARES), true, move = "cargada", alias = listOf("Power clean", "Cargada"))
    }

    /** Clave para comparar sin tildes, mayúsculas ni espacios de más: "jalon al pecho|Polea". */
    private fun key(name: String, gear: String): String = searchKey(name).replace(Regex("\\s+"), " ") + "|" + gear.trim()

    private val byKey: Map<String, CatalogExercise> = buildMap {
        // Primero los nombres principales, para que un alternativo nunca tape a uno principal.
        all.forEach { putIfAbsent(key(it.name, it.gear), it) }
        all.forEach { e -> e.aliases.forEach { putIfAbsent(key(it, e.gear), e) } }
    }

    /** El ejercicio de la lista con ese nombre (o uno alternativo) y material, si lo hay. */
    fun find(name: String, gear: String): CatalogExercise? = byKey[key(name, gear)]

    /** La lista como sugerencias al escribir un nombre. */
    val suggestions: List<ExerciseSuggestion> =
        all.map { ExerciseSuggestion(it.name, it.gear, ExerciseKind.STRENGTH, it.aliases) }
}
