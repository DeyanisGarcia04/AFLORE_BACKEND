package com.Egresados.backend_p.e.Utils;

import java.util.Random;

public class IdAleatorio {

    public String generarIdAleatorio() {
        Random random = new Random();
        int num = random.nextInt(9000) + 1000;
        return String.valueOf(num);
    }

}
