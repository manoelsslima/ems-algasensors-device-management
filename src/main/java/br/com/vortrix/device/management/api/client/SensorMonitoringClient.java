package br.com.vortrix.device.management.api.client;

import br.com.vortrix.device.management.api.model.SensorMonitoringOutputDTO;
import io.hypersistence.tsid.TSID;

public interface SensorMonitoringClient {

    void enableMonitoring(TSID sensorId);
    void disableMonitoring(TSID sensorId);
    SensorMonitoringOutputDTO getDetail(TSID sensorId);
}
