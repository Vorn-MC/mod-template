package dev.vornmc.examplemod

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ExampleModTest {
    @Test
    fun modIdIsStable() {
        assertEquals("examplemod", ExampleMod.MOD_ID)
    }
}
