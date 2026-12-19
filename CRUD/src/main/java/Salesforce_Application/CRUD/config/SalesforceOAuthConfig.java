
package Salesforce_Application.CRUD.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.security.oauth2.client.endpoint.RestClientAuthorizationCodeTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.core.endpoint.DefaultMapOAuth2AccessTokenResponseConverter;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.security.oauth2.client.http.OAuth2ErrorResponseErrorHandler;
import org.springframework.web.client.RestClient;

@Configuration
public class SalesforceOAuthConfig {


    @Bean
    public RestClientAuthorizationCodeTokenResponseClient
    authorizationCodeTokenResponseClient(
            SalesforceInstanceUrlStore instanceUrlStore) {

        var converter =
                new OAuth2AccessTokenResponseHttpMessageConverter();

        Converter<Map<String, Object>, OAuth2AccessTokenResponse>
                defaultConverter =
                new DefaultMapOAuth2AccessTokenResponseConverter();

        Converter<Map<String, Object>, OAuth2AccessTokenResponse>
                responseConverter = source -> {

            Map<String, Object> parameters =
                    new HashMap<>(source);

            Object instanceUrl = parameters.get("instance_url");
            Object accessToken = parameters.get("access_token");

            if (instanceUrl != null && accessToken != null) {
                instanceUrlStore.save(
                        accessToken.toString(),
                        instanceUrl.toString()
                );
            }
            Object instanceUr = parameters.remove("instance_url");

            OAuth2AccessTokenResponse response =
                    defaultConverter.convert(parameters);

            if (instanceUr == null) {
                return response;
            }

            Map<String, Object> additional =
                    new HashMap<>(response.getAdditionalParameters());

            additional.put("instance_url", instanceUr);

            return OAuth2AccessTokenResponse.withResponse(response)
                    .additionalParameters(additional)
                    .build();
        };

        converter.setAccessTokenResponseConverter(responseConverter);

        RestClient restClient = RestClient.builder()
                .messageConverters(messageConverters -> {
                    messageConverters.clear();
                    messageConverters.add(new FormHttpMessageConverter());
                    messageConverters.add(converter);
                })
                .defaultStatusHandler(new OAuth2ErrorResponseErrorHandler())
                .build();

        var client = new RestClientAuthorizationCodeTokenResponseClient();
        client.setRestClient(restClient);

        return client;
    }
}
