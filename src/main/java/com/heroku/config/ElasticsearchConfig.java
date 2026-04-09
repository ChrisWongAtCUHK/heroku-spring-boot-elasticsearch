package com.heroku.config;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.elasticsearch.client.RestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.heroku.repository.StudentEsRepository;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest_client.RestClientTransport;

import io.github.cdimascio.dotenv.Dotenv;

@Configuration
public class ElasticsearchConfig {

  @Bean
  public ElasticsearchClient elasticsearchClient() {
    // 加載 .env 文件
    Dotenv dotenv = Dotenv.load();
    // Create a credentials provider with your username and password
    final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
    credentialsProvider.setCredentials(AuthScope.ANY,
        new UsernamePasswordCredentials(dotenv.get("USERNAME"), dotenv.get("PASSWORD")));
    // Build the RestClient with the credentials
    var httpHost = new HttpHost(dotenv.get("HOSTNAME"), Integer.valueOf(dotenv.get("PORT")));
    var restClient = RestClient.builder(httpHost)
        .setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder
            .setDefaultCredentialsProvider(credentialsProvider))
        .build();
    var transport = new RestClientTransport(restClient, new JacksonJsonpMapper());

    return new ElasticsearchClient(transport);
  }

  @Bean
  public StudentEsRepository studentEsRepository(ElasticsearchClient client) {
    return new StudentEsRepository(client, "student");
  }
}
