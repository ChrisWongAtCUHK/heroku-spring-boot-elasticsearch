package com.heroku.util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortMode;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.ExistsQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.json.JsonData;

public class SearchUtils {
  /**
   * 相等條件
   * 
   * @param field
   * @param value
   * @return
   */
  public static Query createTermQuery(String field, String value) {
    if (!field.endsWith(".keyword")) {
      field = field.concat(".keyword");
    }

    return new TermQuery.Builder()
        .field(field)
        .value(value)
        .build()
        ._toQuery();
  }

  /**
   * 相等條件
   * 
   * @param field
   * @param value
   * @return
   */
  public static Query createTermQuery(String field, Integer value) {
    return new TermQuery.Builder()
        .field(field)
        .value(value)
        .build()
        ._toQuery();
  }

  /**
   * 相等條件
   * 
   * @param field
   * @param value
   * @return
   */
  public static Query createTermQuery(String field, Object value) {
    if (value instanceof String s) {
      return createTermQuery(field, s);
    } else if (value instanceof Integer i) {
      return createTermQuery(field, i);
    } else {
      // 可自行實作其他型態的相等條件
      return new Query.Builder().build();
    }
  }

  /**
   * 數值範圍
   * 
   * @param field
   * @param gte
   * @param lte
   * @return
   */
  public static Query createRangeQuery(String field, Number gte, Number lte) {
    return Query.of(q -> q
        .range(r -> r
            .untyped(u -> {
              u.field(field); // 這裡的 field 是定義在 UntypedRangeQuery.Builder 裡的
              if (gte != null)
                u.gte(JsonData.of(gte));
              if (lte != null)
                u.lte(JsonData.of(lte));
              return u;
            })));
  }

  /**
   * 日期範圍
   * 
   * @param field
   * @param gte
   * @param lte
   * @return
   */
  public static Query createRangeQuery(String field, LocalDate gte, LocalDate lte) {
    return Query.of(q -> q
        .range(r -> r
            .untyped(u -> {
              u.field(field); // 這裡的 field 是定義在 UntypedRangeQuery.Builder 裡的
              if (gte != null)
                u.gte(JsonData.of(gte));
              if (lte != null)
                u.lte(JsonData.of(lte));
              return u;
            })));
  }

  /**
   * 判斷欄位存在
   * 
   * @param field
   * @return
   */
  public static Query createFieldExistsQuery(String field) {
    return new ExistsQuery.Builder()
        .field(field)
        .build()
        ._toQuery();
  }

  /**
   * 關鍵字搜尋（全文檢索）
   * 
   * @param fields
   * @param searchText
   * @return
   */
  public static Query createMatchQuery(Set<String> fields, String searchText) {
    List<Query> matchQueries = new ArrayList<>();
    for (String field : fields) {
      Query matchQuery = new MatchQuery.Builder()
          .field(field)
          .query(searchText)
          .build()
          ._toQuery();
      matchQueries.add(matchQuery);
    }

    return new BoolQuery.Builder()
        .should(matchQueries)
        .build()
        ._toQuery();
  }

  /**
   * 排序與分頁
   * 
   * @param field
   * @param order
   * @param mode
   * @return
   */
  public static SortOptions createSortOption(String field, SortOrder order, SortMode mode) {
    var fieldSort = new FieldSort.Builder()
        .field(field)
        .order(order)
        .mode(mode)
        .build();
    return new SortOptions.Builder()
        .field(fieldSort)
        .build();
  }

  /**
   * 排序與分頁
   * 
   * @param field
   * @param order
   * @return
   */
  public static SortOptions createSortOption(String field, SortOrder order) {
    return createSortOption(field, order, null);
  }

  /**
   * 排序與分頁
   * 
   * @param field
   * @param order
   * @return
   */
  public static SortOptions createSortOption(String field, String order) {
    SortOrder sortOrder;
    if (SortOrder.Asc.name().equalsIgnoreCase(order)) {
      sortOrder = SortOrder.Asc;
    } else if (SortOrder.Desc.name().equalsIgnoreCase(order)) {
      sortOrder = SortOrder.Desc;
    } else {
      throw new IllegalArgumentException("Unknown sort order: " + order);
    }

    return createSortOption(field, sortOrder);
  }
}
