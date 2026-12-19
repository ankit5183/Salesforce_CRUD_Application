package Salesforce_Application.CRUD.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import Salesforce_Application.CRUD.service.SalesforceService;
import Salesforce_Application.CRUD.service.SalesforceObjectService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
@RestController
@RequestMapping("/api/salesforce")
public class SalesforceObjectController {

    private final SalesforceObjectService objectService;
    private final SalesforceService salesforceService;

    public SalesforceObjectController(
            SalesforceObjectService objectService,   SalesforceService salesforceService) {
        this.objectService = objectService;
        this.salesforceService = salesforceService;
    }

    @GetMapping("/records/{objectName}")
    public Map<String, Object> getRecords(
            @PathVariable String objectName) {

        return objectService.getRecords(objectName);
    }

    @PostMapping("/records/{objectName}")
    public Map<String, Object> createRecord(
            @PathVariable String objectName,
            @RequestBody Map<String, Object> fields) {

        return objectService.createRecord(objectName, fields);
    }

    @PutMapping("/records/{objectName}/{recordId}")
    public Map<String, Object> updateRecord(
            @PathVariable String objectName,
            @PathVariable String recordId,
            @RequestBody Map<String, Object> fields) {

        return objectService.updateRecord(
                objectName, recordId, fields
        );
    }

    @DeleteMapping("/records/{objectName}/{recordId}")
    public Map<String, Object> deleteRecord(
            @PathVariable String objectName,
            @PathVariable String recordId) {

        return objectService.deleteRecord(objectName, recordId);
    }

    @GetMapping("/next")
    public Map<String, Object> getNextRecords(
            @RequestParam String nextRecordsUrl) {

        return salesforceService.getNextRecords(nextRecordsUrl);
    }


}

