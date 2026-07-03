package com.thwait.financials.ingest.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "account-mappings")
@Getter
@Setter
public class AccountMappingProperties {
    private Map<String, String> mappings;
}
