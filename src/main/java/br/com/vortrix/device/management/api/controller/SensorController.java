package br.com.vortrix.device.management.api.controller;

import br.com.vortrix.device.management.api.client.SensorMonitoringClient;
import br.com.vortrix.device.management.api.model.SensorDetailOutputDTO;
import br.com.vortrix.device.management.api.model.SensorInputDTO;
import br.com.vortrix.device.management.api.model.SensorMonitoringOutputDTO;
import br.com.vortrix.device.management.api.model.SensorOutputDTO;
import br.com.vortrix.device.management.common.IdGenerator;
import br.com.vortrix.device.management.domain.model.Sensor;
import br.com.vortrix.device.management.domain.model.SensorId;
import br.com.vortrix.device.management.domain.repository.SensorRepository;
import io.hypersistence.tsid.TSID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/sensors")
@RequiredArgsConstructor // adiciona as dependencias no construtor
public class SensorController {

    private final SensorRepository sensorRepository;
    private final SensorMonitoringClient sensorMonitoringClient;

    @GetMapping
    public Page<SensorOutputDTO> search(@PageableDefault Pageable pageable) {
        Page<Sensor> sensors = sensorRepository.findAll(pageable);
        return sensors.map(this::convertToModel);
    }

    @GetMapping("{sensorId}")
    public SensorOutputDTO getOne(@PathVariable TSID sensorId) {
        Sensor sensor = sensorRepository.findById(new SensorId(sensorId)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return convertToModel(sensor);
    }

    @GetMapping("{sensorId}/detail")
    public SensorDetailOutputDTO getOneWithDetail(@PathVariable TSID sensorId) {
        Sensor sensor = sensorRepository.findById(new SensorId(sensorId)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        SensorMonitoringOutputDTO sensorMonitoringOutputDTO = sensorMonitoringClient.getDetail(sensorId);
        SensorOutputDTO sensorOutputDTO = convertToModel(sensor);

        return SensorDetailOutputDTO.builder()
                .monitoring(sensorMonitoringOutputDTO)
                .sensor(sensorOutputDTO)
                .build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SensorOutputDTO create(@RequestBody SensorInputDTO sensorInputDTO) {
        Sensor sensor = Sensor.builder()
                .id(new SensorId(IdGenerator.generateTSID()))
                .name(sensorInputDTO.getName())
                .ip(sensorInputDTO.getIp())
                .location(sensorInputDTO.getLocation())
                .protocol(sensorInputDTO.getProtocol())
                .model(sensorInputDTO.getModel())
                .enabled(false)
                .build();

        sensor = sensorRepository.saveAndFlush(sensor);
        return convertToModel(sensor);
    }

    @PutMapping("{sensorId}")
    //@ResponseStatus(HttpStatus.NO_CONTENT)
    public SensorOutputDTO update(@PathVariable TSID sensorId, @RequestBody SensorInputDTO sensorInputDTO) {
        Sensor sensor = sensorRepository.findById(new SensorId(sensorId)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        sensor.setName(sensorInputDTO.getName());
        sensor.setIp(sensorInputDTO.getIp());
        sensor.setLocation(sensorInputDTO.getLocation());
        sensor.setProtocol(sensorInputDTO.getProtocol());
        sensor.setModel(sensorInputDTO.getModel());
        sensor = sensorRepository.saveAndFlush(sensor);
        return convertToModel(sensor);
    }

    @DeleteMapping("{sensorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable TSID sensorId) {
        Sensor sensor = sensorRepository.findById(new SensorId(sensorId)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        sensorRepository.deleteById(sensor.getId());

        sensorMonitoringClient.disableMonitoring(sensorId);
    }

    @PutMapping("{sensorId}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ativar(@PathVariable TSID sensorId) {
        Sensor sensor = sensorRepository.findById(new SensorId(sensorId)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        sensor.setEnabled(true);
        sensorRepository.saveAndFlush(sensor);

        sensorMonitoringClient.enableMonitoring(sensorId);
    }

    @DeleteMapping("{sensorId}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable TSID sensorId) {
        Sensor sensor = sensorRepository.findById(new SensorId(sensorId)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        sensor.setEnabled(false);
        sensorRepository.saveAndFlush(sensor);

        sensorMonitoringClient.disableMonitoring(sensorId);
    }

    private SensorOutputDTO convertToModel(Sensor sensor) {
        return SensorOutputDTO.builder()
                .id(sensor.getId().getValue())
                .name(sensor.getName())
                .ip(sensor.getIp())
                .location(sensor.getLocation())
                .protocol(sensor.getProtocol())
                .model(sensor.getModel())
                .enabled(sensor.getEnabled())
                .build();
    }
}
