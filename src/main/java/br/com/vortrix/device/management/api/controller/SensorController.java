package br.com.vortrix.device.management.api.controller;

import br.com.vortrix.device.management.api.model.SensorInputDTO;
import br.com.vortrix.device.management.common.IdGenerator;
import br.com.vortrix.device.management.domain.model.Sensor;
import br.com.vortrix.device.management.domain.model.SensorId;
import br.com.vortrix.device.management.domain.repository.SensorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sensors")
@RequiredArgsConstructor // adiciona as dependencias no construtor
public class SensorController {

    private final SensorRepository sensorRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sensor create(@RequestBody SensorInputDTO sensorInputDTO) {
        Sensor sensor = Sensor.builder()
                .id(new SensorId(IdGenerator.generateTSID()))
                .name(sensorInputDTO.getName())
                .ip(sensorInputDTO.getIp())
                .location(sensorInputDTO.getLocation())
                .protocol(sensorInputDTO.getProtocol())
                .model(sensorInputDTO.getModel())
                .enabled(false)
                .build();

        return sensorRepository.saveAndFlush(sensor);
    }
}
