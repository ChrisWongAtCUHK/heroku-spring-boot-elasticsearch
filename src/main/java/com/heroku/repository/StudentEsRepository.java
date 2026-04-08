package com.heroku.repository;

import com.heroku.model.Student;

import co.elastic.clients.elasticsearch.ElasticsearchClient;

public class StudentEsRepository extends AbstractEsRepository<Student> {

  public StudentEsRepository(ElasticsearchClient client, String indexName) {
    super(client, indexName);
  }
}
