
package Salesforce_Application.CRUD.service;

import java.net.URI;
import java.util.Map;
import java.util.Set;

import Salesforce_Application.CRUD.config.SalesforceInstanceUrlStore;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SalesforceService {

    private final OAuth2AuthorizedClientService authorizedClientService;
    private final SalesforceInstanceUrlStore instanceUrlStore;
    private final RestClient restClient;

    private static final String API_VERSION = "v65.0";

    private static final Set<String> ALLOWED_OBJECTS = Set.of(
            "Account", "Opportunity", "Lead", "Contact", "Case"
    );

    public SalesforceService(
            OAuth2AuthorizedClientService authorizedClientService,
            SalesforceInstanceUrlStore instanceUrlStore) {

        this.authorizedClientService = authorizedClientService;
        this.instanceUrlStore = instanceUrlStore;
        this.restClient = RestClient.create();
    }

    // Existing Account API
    public Map<String, Object> getAccounts() {
        return getObjectRecords("Account");
    }

    // Fetch records for any supported Salesforce object
    public Map<String, Object> getObjectRecords(String objectName) {

        if (!ALLOWED_OBJECTS.contains(objectName)) {
            throw new IllegalArgumentException("Invalid Salesforce object");
        }

        String fields = switch (objectName) {
            case "Account" ->
                    "Id, Name, Phone, Website, Industry";
            case "Opportunity" ->
                    "Id, Name, StageName, Amount, CloseDate";
            case "Lead" ->
                    "Id, FirstName, LastName, Company, Email, Status";
            case "Contact" ->
                    "Id, FirstName, LastName, Email, Phone, Title";
            case "Case" ->
                    "Id, CaseNumber, Subject, Status, Origin, Priority";
            default -> throw new IllegalArgumentException(
                    "Unsupported Salesforce object"
            );
        };

        String soql = "SELECT " + fields
                + " FROM " + objectName
                + " ORDER BY Id LIMIT 20";

        return executeQuery(
                "/services/data/" + API_VERSION + "/query",
                soql
        );
    }

    // Fetch next page of records
    public Map<String, Object> getNextRecords(String nextRecordsUrl) {

        if (nextRecordsUrl == null || nextRecordsUrl.isBlank()
                || !nextRecordsUrl.matches(
                "^/services/data/v[0-9]+\\.[0-9]+/query/[^?]+-\\d+$")) {

            throw new IllegalArgumentException(
                    "Invalid Salesforce pagination URL"
            );
        }

        return executeQuery(nextRecordsUrl, null);
    }

    // Common Salesforce REST API method
    private Map<String, Object> executeQuery(
            String path,
            String soql) {

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            throw new IllegalStateException(
                    "Please login with Salesforce first"
            );
        }

        OAuth2AuthorizedClient client =
                authorizedClientService.loadAuthorizedClient(
                        "salesforce", oauthToken.getName()
                );

        if (client == null) {
            throw new IllegalStateException(
                    "Salesforce login not found"
            );
        }

        String accessToken =
                client.getAccessToken().getTokenValue();

        String instanceUrl = instanceUrlStore.get(accessToken);

        if (instanceUrl == null) {
            throw new IllegalStateException(
                    "Salesforce instance URL not found"
            );
        }

        var request = restClient.get()
                .uri(uriBuilder -> {

                    var builder = uriBuilder
                            .scheme(URI.create(instanceUrl).getScheme())
                            .host(URI.create(instanceUrl).getHost())
                            .path(path);

                    if (soql != null) {
                        builder.queryParam("q", soql);
                    }

                    return builder.build();
                })
                .headers(headers -> headers.setBearerAuth(accessToken));

        return request.retrieve().body(Map.class);
    }

    public Map<String, Object> createRecord(
            String objectName,
            Map<String, Object> fields) {

        Set<String> allowedObjects = Set.of(
                "Account", "Opportunity", "Lead", "Contact", "Case"
        );

        if (!allowedObjects.contains(objectName)) {
            throw new IllegalArgumentException("Invalid Salesforce object");
        }

        if (fields == null || fields.isEmpty()) {
            throw new IllegalArgumentException("Record fields cannot be empty");
        }

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            throw new IllegalStateException(
                    "Please login with Salesforce first"
            );
        }

        OAuth2AuthorizedClient client =
                authorizedClientService.loadAuthorizedClient(
                        "salesforce", oauthToken.getName()
                );

        if (client == null) {
            throw new IllegalStateException("Salesforce login not found");
        }

        String accessToken = client.getAccessToken().getTokenValue();
        String instanceUrl = instanceUrlStore.get(accessToken);

        if (instanceUrl == null) {
            throw new IllegalStateException("Salesforce instance URL not found");
        }

        String path = "/services/data/" + API_VERSION
                + "/sobjects/" + objectName;

        return restClient.post()
                .uri(URI.create(instanceUrl + path))
                .headers(headers -> headers.setBearerAuth(accessToken))
                .body(fields)
                .retrieve()
                .body(Map.class);
    }

    public Map<String, Object> updateRecord(
            String objectName,
            String recordId,
            Map<String, Object> fields) {

        Set<String> allowedObjects = Set.of(
                "Account", "Opportunity", "Lead", "Contact", "Case"
        );

        if (!allowedObjects.contains(objectName)) {
            throw new IllegalArgumentException("Invalid Salesforce object");
        }

        if (recordId == null ||
                !recordId.matches("[a-zA-Z0-9]{15}([a-zA-Z0-9]{3})?")) {
            throw new IllegalArgumentException("Invalid Salesforce record ID");
        }

        if (fields == null || fields.isEmpty()) {
            throw new IllegalArgumentException("No fields provided for update");
        }

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            throw new IllegalStateException(
                    "Please login with Salesforce first"
            );
        }

        OAuth2AuthorizedClient client =
                authorizedClientService.loadAuthorizedClient(
                        "salesforce", oauthToken.getName()
                );

        if (client == null) {
            throw new IllegalStateException("Salesforce login not found");
        }

        String accessToken = client.getAccessToken().getTokenValue();
        String instanceUrl = instanceUrlStore.get(accessToken);

        if (instanceUrl == null) {
            throw new IllegalStateException("Salesforce instance URL not found");
        }

        String path = "/services/data/" + API_VERSION
                + "/sobjects/" + objectName + "/" + recordId;

        restClient.patch()
                .uri(URI.create(instanceUrl + path))
                .headers(headers -> headers.setBearerAuth(accessToken))
                .body(fields)
                .retrieve()
                .toBodilessEntity();

        return Map.of("message", "Record updated successfully");
    }

    public Map<String, Object> deleteRecord(
            String objectName,
            String recordId) {

        // Validate Salesforce object
        if (!ALLOWED_OBJECTS.contains(objectName)) {
            throw new IllegalArgumentException(
                    "Invalid Salesforce object"
            );
        }

        // Validate Salesforce record ID
        if (recordId == null ||
                !recordId.matches("[a-zA-Z0-9]{15}([a-zA-Z0-9]{3})?")) {
            throw new IllegalArgumentException(
                    "Invalid Salesforce record ID"
            );
        }

        // Get authenticated user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            throw new IllegalStateException(
                    "Please login with Salesforce first"
            );
        }

        // Get authorized Salesforce client
        OAuth2AuthorizedClient client =
                authorizedClientService.loadAuthorizedClient(
                        "salesforce",
                        oauthToken.getName()
                );

        if (client == null) {
            throw new IllegalStateException(
                    "Salesforce authorization not found"
            );
        }

        // Get access token
        String accessToken =
                client.getAccessToken().getTokenValue();

        // Get Salesforce instance URL
        String instanceUrl = instanceUrlStore.get(accessToken);

        if (instanceUrl == null || instanceUrl.isBlank()) {
            throw new IllegalStateException(
                    "Salesforce instance URL not found"
            );
        }

        // Build Salesforce API endpoint
        String path = "/services/data/" + API_VERSION
                + "/sobjects/" + objectName + "/" + recordId;

        // Execute DELETE request
        restClient.delete()
                .uri(URI.create(instanceUrl + path))
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .toBodilessEntity();

        return Map.of(
                "message", "Record deleted successfully",
                "recordId", recordId,
                "objectName", objectName
        );
    }
}
