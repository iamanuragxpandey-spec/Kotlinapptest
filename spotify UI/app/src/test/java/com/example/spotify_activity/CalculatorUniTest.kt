package com.example.spotify_activity
import org.junit.Test
import org.junit.Assert.assertEquals

class CalculatorUniTest {
    @Test
    fun addTest(){

        //Given Calculator class
        // when adding two numbers
        // Then add function should return the sum


        //GIVEN
        val calculator = Calculator()

        //WHEN
        val result=calculator.add(a=2,b=3)

        //THEN

        assertEquals(5, result)
    }



}