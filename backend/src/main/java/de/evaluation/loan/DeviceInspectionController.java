package java.de.evaluation.loan;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DeviceInspectionController {
    private final DeviceInspectionService service;

    DeviceInspectionController(DeviceInspectionService service) {
        this.service = service;
    }

    @GetMapping("/api/devices/{deviceId}/inspection")
    DeviceInspectionService.DeviceInspection inspectDevice(@PathVariable long deviceId) {
        return service.inspectDevice(deviceId);
    }
}
