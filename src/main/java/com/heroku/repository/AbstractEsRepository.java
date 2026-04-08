package com.heroku.repository;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.List;

import com.heroku.model.EsDocument;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.CreateRequest;
import co.elastic.clients.elasticsearch.core.DeleteRequest;
import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.CreateOperation;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.DeleteIndexRequest;

public abstract class AbstractEsRepository<T extends EsDocument> {
  private final ElasticsearchClient client;
  private final String indexName;
  private final Class<T> docClz;

  @SuppressWarnings("unchecked")
  protected AbstractEsRepository(ElasticsearchClient client, String indexName) {
    this.client = client;
    this.indexName = indexName;
    this.docClz = (Class<T>) ((ParameterizedType) getClass()
        .getGenericSuperclass())
        .getActualTypeArguments()[0];
  }

  /**
   * 建立 Index
   * 
   * @throws IOException
   */
  public void createIndex() throws IOException {
    var request = new CreateIndexRequest.Builder()
        .index(indexName)
        .build();
    client.indices().create(request);
  }

  /**
   * 刪除 Index
   * 
   * @throws IOException
   */
  public void deleteIndex() throws IOException {
    var request = new DeleteIndexRequest.Builder()
        .index(indexName)
        .build();
    client.indices().delete(request);
  }

  /**
   * 建立 Document
   * 
   * @param document
   * @throws IOException
   */
  public void insert(T document) throws IOException {
    var createReq = new CreateRequest.Builder<T>()
        .index(indexName)
        .id(document.getId())
        .document(document)
        .build();
    client.create(createReq);
  }

  /**
   * 取得 Document
   * 
   * @param id
   * @return
   * @throws IOException
   */
  public T findById(String id) throws IOException {
    var getReq = new GetRequest.Builder()
        .index(indexName)
        .id(id)
        .build();
    var getRes = client.get(getReq, docClz);

    return getRes.source();
  }

  /**
   * 更新 Document
   * 
   * @param document
   * @throws IOException
   */
  public void save(T document) throws IOException {
    var indexReq = new IndexRequest.Builder<T>()
        .index(indexName)
        .id(document.getId())
        .document(document)
        .build();
    client.index(indexReq);
  }

  /**
   * 刪除 Document
   * 
   * @param id
   * @throws IOException
   */
  public void deleteById(String id) throws IOException {
    var deleteReq = new DeleteRequest.Builder()
        .index(indexName)
        .id(id)
        .build();
    client.delete(deleteReq);
  }

  /**
   * 批次建立 Document
   * 
   * @param documents
   * @throws IOException
   */
  public void insert(Collection<T> documents) throws IOException {
    List<BulkOperation> bulkCreateOperations = documents.stream()
        .map(doc -> {
          var createOp = new CreateOperation.Builder<T>()
              .id(doc.getId())
              .document(doc)
              .build();
          return new BulkOperation.Builder()
              .create(createOp)
              .build();
        })
        .toList();

    var bulkReq = new BulkRequest.Builder()
        .index(indexName)
        .operations(bulkCreateOperations)
        .build();
    client.bulk(bulkReq);
  }
}