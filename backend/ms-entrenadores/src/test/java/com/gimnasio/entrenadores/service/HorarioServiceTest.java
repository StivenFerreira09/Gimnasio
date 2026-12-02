package com.gimnasio.entrenadores.service;
import com.gimnasio.entrenadores.dto.*;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
class HorarioServiceTest {
     @Test void horarioValido() { assertDoesNotThrow(()->HorarioService.validar(List.of(new BloqueHorario(DiaSemana.Lunes,LocalTime.of(8,0),LocalTime.of(12,0))))); }
     @Test void horarioInvertido() { assertThrows(ResponseStatusException.class,()->HorarioService.validar(List.of(new BloqueHorario(DiaSemana.Lunes,LocalTime.of(12,0),LocalTime.of(8,0))))); }
     @Test void horarioIgual() { assertThrows(ResponseStatusException.class,()->HorarioService.validar(List.of(new BloqueHorario(DiaSemana.Lunes,LocalTime.NOON,LocalTime.NOON)))); }
     @Test void horarioVacio() { assertThrows(ResponseStatusException.class,()->HorarioService.validar(List.of())); }
}
