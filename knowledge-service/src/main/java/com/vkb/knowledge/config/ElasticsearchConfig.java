package com.vkb.knowledge.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.vkb.knowledge.repository")
public class ElasticsearchConfig {
}
