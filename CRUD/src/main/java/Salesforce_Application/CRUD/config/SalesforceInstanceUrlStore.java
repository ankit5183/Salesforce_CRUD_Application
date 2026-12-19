package Salesforce_Application.CRUD.config;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Component;

@Component
public class SalesforceInstanceUrlStore {

    private final ConcurrentMap<String, String> urls =
            new ConcurrentHashMap<>();

    public void save(String accessToken, String instanceUrl) {
        urls.put(accessToken, instanceUrl);
    }

    public String get(String accessToken) {
        return urls.get(accessToken);
    }
}
