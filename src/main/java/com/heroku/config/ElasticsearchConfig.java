package com.heroku.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import javax.net.ssl.SSLContext;

import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.ssl.SSLContexts;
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
  public ElasticsearchClient elasticsearchClient()
      throws CertificateException, KeyStoreException, NoSuchAlgorithmException, IOException, KeyManagementException {
    // 加載 .env 文件
    Dotenv dotenv = Dotenv.load();
    // Create a credentials provider with your username and password
    final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
    credentialsProvider.setCredentials(AuthScope.ANY,
        new UsernamePasswordCredentials(dotenv.get("USERNAME"), dotenv.get("PASSWORD")));
    // Build the RestClient with the credentials
    var httpHost = new HttpHost(dotenv.get("HOSTNAME"), Integer.valueOf(dotenv.get("PORT")), "https");

    // 1. 載入 http_ca.crt 檔案
    Path caCertificatePath = Paths.get("docker/http_ca.crt");
    CertificateFactory cf = CertificateFactory.getInstance("X.509");
    Certificate ca;
    try (InputStream is = Files.newInputStream(caCertificatePath)) {
      ca = cf.generateCertificate(is);
    }

    // 2. 建立包含該憑證的 TrustStore
    KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
    trustStore.load(null, null);
    trustStore.setCertificateEntry("ca", ca);

    // 3. 建立 SSLContext
    SSLContext sslContext = SSLContexts.custom()
        .loadTrustMaterial(trustStore, null)
        .build();

    var restClient = RestClient.builder(httpHost)
        .setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder
            .setSSLContext(sslContext)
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
