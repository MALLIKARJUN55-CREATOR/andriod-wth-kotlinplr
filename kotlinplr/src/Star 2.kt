fun main() {

    val radius = 5

    for (i in -radius..radius) {
        for (j in -radius..radius) {

            val distance = i * i + j * j

            if (distance >= radius * radius - 2 &&
                distance <= radius * radius + 2
            ) {
                print("*")
            } else {
                print(" ")
            }
        }
        println()
    }
}