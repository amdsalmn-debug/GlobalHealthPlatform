package com.salman.health.shared.workout

data class HomeWorkoutExercise(
    val name: String,
    val durationSeconds: Int? = null,
    val reps: Int? = null,
    val sets: Int = 3,
)

data class HomeWorkoutPlan(
    val title: String,
    val description: String,
    val exercises: List<HomeWorkoutExercise>,
)

/**
 * Dışarıda koşu için hava koşulları uygun olmadığında (düşük skor / fırtına vb.) otomatik
 * olarak önerilen, ekipman gerektirmeyen ev içi antrenman planları.
 */
object HomeWorkoutLibrary {

    fun defaultFallbackPlan(): HomeWorkoutPlan = HomeWorkoutPlan(
        title = "Ekipmansız Ev Kardiyo Antrenmanı",
        description = "Hava koşulları dışarıda koşmak için uygun değil. Bunun yerine kalp atış " +
            "hızınızı benzer şekilde yükseltecek bu ekipmansız devreyi deneyin.",
        exercises = listOf(
            HomeWorkoutExercise(name = "Yerinde yüksek diz koşusu", durationSeconds = 45),
            HomeWorkoutExercise(name = "Jumping jack", durationSeconds = 45),
            HomeWorkoutExercise(name = "Vücut ağırlığı squat", reps = 15),
            HomeWorkoutExercise(name = "Şınav (diz üstü varyasyon dahil)", reps = 10),
            HomeWorkoutExercise(name = "Plank", durationSeconds = 40),
            HomeWorkoutExercise(name = "Dağcı (mountain climber)", durationSeconds = 30),
        ),
    )
}
