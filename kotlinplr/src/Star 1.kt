fun main() {

    for (i in 0 until 6) {

        for (j in 0 until i) {
            print(" ")
        }

        for (j in i until 6) {
            print("* ")
        }

        println()
    }
}