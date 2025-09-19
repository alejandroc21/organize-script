package org.alejandroct;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MainTest {


    @Test
    void testExtension(){

        String value = "/home/alejandro/Desktop/1754845132095.gif";

        int index = value.lastIndexOf(".");
        System.out.println(value.substring(index+1));

    }

}
