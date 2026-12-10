package com.gimnasio.ms_membresias;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requiere base de datos real; pruebas funcionales en MembresiaServiceTest y CatalogoServiceTest")
class MsMembresiasApplicationTests {
    @Test
    void contextLoads() {}
}
