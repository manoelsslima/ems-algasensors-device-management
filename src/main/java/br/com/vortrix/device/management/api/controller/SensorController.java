package br.com.vortrix.device.management.api.controller;

import br.com.vortrix.device.management.api.model.SensorInputDTO;
import br.com.vortrix.device.management.common.IdGenerator;
import br.com.vortrix.device.management.domain.model.Sensor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sensors")
public class SensorController {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sensor create(@RequestBody SensorInputDTO sensorInputDTO) {
        return Sensor.builder()
                .id(IdGenerator.generateTSID())
                .name(sensorInputDTO.getName())
                .ip(sensorInputDTO.getIp())
                .location(sensorInputDTO.getLocation())
                .protocol(sensorInputDTO.getProtocol())
                .model(sensorInputDTO.getModel())
                .enabled(false)
                .build();
    }
}
