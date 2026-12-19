
package Salesforce_Application.CRUD.service;

import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class SalesforceObjectService {

    private final SalesforceService salesforceService;

    public SalesforceObjectService(SalesforceService salesforceService) {
        this.salesforceService = salesforceService;
    }

    public Map<String, Object> getRecords(String objectName) {
        return salesforceService.getObjectRecords(objectName);
    }


    public Map<String, Object> createRecord(
            String objectName,
            Map<String, Object> fields) {

        return salesforceService.createRecord(objectName, fields);
    }

    public Map<String, Object> updateRecord(
            String objectName,
            String recordId,
            Map<String, Object> fields) {

        return salesforceService.updateRecord(
                objectName, recordId, fields
        );
    }

    public Map<String, Object> deleteRecord(String objectName, String recordId) {
        return salesforceService.deleteRecord(objectName, recordId);
    }


}
