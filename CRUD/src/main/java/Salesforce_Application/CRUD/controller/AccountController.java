
package Salesforce_Application.CRUD.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import Salesforce_Application.CRUD.service.SalesforceService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final SalesforceService salesforceService;

    public AccountController(SalesforceService salesforceService) {
        this.salesforceService = salesforceService;
    }

    @GetMapping
    public Map<String, Object> getAccounts() {
        return salesforceService.getAccounts();
    }

    @GetMapping("/next")
    public Map<String, Object> getNextAccounts(
            @RequestParam String nextRecordsUrl) {

        return salesforceService.getNextRecords(nextRecordsUrl);
    }



}
