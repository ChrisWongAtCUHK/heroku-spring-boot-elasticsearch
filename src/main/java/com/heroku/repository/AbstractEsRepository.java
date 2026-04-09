package com.heroku.repository;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.util.CollectionUtils;

import com.heroku.model.EsDocument;
import com.heroku.parameter.RequestParameter;
import com.heroku.util.SearchUtils;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.CreateRequest;
import co.elastic.clients.elasticsearch.core.DeleteRequest;
import co.elastic.clients.elasticsearch.core.GetRequest;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.CreateOperation;
import co.elastic.clients.elasticsearch.core.search.Hit;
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
   */
  public void createIndex() {
    var request = new CreateIndexRequest.Builder()
        .index(indexName)
        .build();
    execute(() -> client.indices().create(request));
  }

  /**
   * 刪除 Index
   * 
   */
  public void deleteIndex() {
    var request = new DeleteIndexRequest.Builder()
        .index(indexName)
        .build();
    execute(() -> client.indices().delete(request));
  }

  /**
   * 建立 Document
   * 
   * @param document
   */
  public void insert(T document) {
    var createReq = new CreateRequest.Builder<T>()
        .index(indexName)
        .id(document.getId())
        .document(document)
        .build();
    execute(() -> client.create(createReq));
  }

  /**
   * 取得 Document
   * 
   * @param id
   * @return
   */
  public T findById(String id) {
    var getReq = new GetRequest.Builder()
        .index(indexName)
        .id(id)
        .build();
    var getRes = execute(() -> client.get(getReq, docClz));

    return getRes.source();
  }

  /**
   * 更新 Document
   * 
   * @param document
   */
  public void save(T document) {
    var indexReq = new IndexRequest.Builder<T>()
        .index(indexName)
        .id(document.getId())
        .document(document)
        .build();
    execute(() -> client.index(indexReq));
  }

  /**
   * 刪除 Document
   * 
   * @param id
   */
  public void deleteById(String id) {
    var deleteReq = new DeleteRequest.Builder()
        .index(indexName)
        .id(id)
        .build();
    execute(() -> client.delete(deleteReq));
  }

  /**
   * 批次建立 Document
   * 
   * @param documents
   */
  public void insert(Collection<T> documents) {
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
    execute(() -> client.bulk(bulkReq));
  }

  /**
   * 搜尋 API 的使用方式
   * 
   * @param boolQuery
   * @param sortOptions
   * @param from
   * @param size
   * @return
   */
  public List<T> find(BoolQuery boolQuery, List<SortOptions> sortOptions, Integer from, Integer size) {
    var searchReq = new SearchRequest.Builder()
        .index(indexName)
        .query(boolQuery._toQuery())
        .sort(sortOptions)
        .from(from)
        .size(size)
        .build();

    return execute(() -> {
      SearchResponse<T> searchRes = client.search(searchReq, docClz);
      return searchRes
          .hits()
          .hits()
          .stream()
          .map(Hit::source)
          .filter(Objects::nonNull)
          .toList();
    });
  }

  public List<T> search(RequestParameter param, Class<T> clazz) {
    SearchRequest.Builder searchBuilder = new SearchRequest.Builder();
    BoolQuery.Builder queryBuilder = new BoolQuery.Builder();
    Map<String, Object> customizedParamMap = param.getCustomizedParamMap();

    // 排序
    assignSortOptions(param.getSortFields(), param.getSortOrders(), searchBuilder);

    // 相等條件
    assignEqualCondition(customizedParamMap, queryBuilder);

    try {
      // 使用傳入的 clazz 替代 "T"
      SearchResponse<T> response = client.search(searchBuilder
          .index("your_index_name") // 務必指定 index
          .query(queryBuilder.build()._toQuery())
          .build(),
          clazz);

      // 提取結果並轉為 List<T>
      return response.hits().hits().stream()
          .map(Hit::source)
          .filter(Objects::nonNull)
          .toList();

    } catch (ElasticsearchException | IOException e) {
      return null;
    }
  }

  /**
   * 例外處理
   * 
   * @param <V>
   * @param supplier
   * @return
   */
  private <V> V execute(IOSupplier<V> supplier) {
    try {
      return supplier.get();
    } catch (IOException e) {
      // 範例為求方便，只簡單做例外處理
      throw new RuntimeException(e);
    }
  }

  private void assignSortOptions(List<String> sortFields, List<String> sortOrders, SearchRequest.Builder builder) {
    if (CollectionUtils.isEmpty(sortFields) || CollectionUtils.isEmpty(sortOrders)) {
      return;
    }

    var optionSize = Math.min(sortFields.size(), sortOrders.size());
    var sortOptionList = new ArrayList<SortOptions>();
    for (var i = 0; i < optionSize; i++) {
      var sortOption = SearchUtils.createSortOption(
          sortFields.get(i), sortOrders.get(i));
      sortOptionList.add(sortOption);
    }

    builder.sort(sortOptionList);
  }

  private void assignEqualCondition(Map<String, Object> paramMap, BoolQuery.Builder builder) {
    paramMap.forEach((key, value) -> {
      if (value != null) {
        Query query = SearchUtils.createTermQuery(key, value);
        builder.filter(query);
      }
    });
  }
}