package com.heroku.translator;

import java.util.Map;
import java.util.Set;

import com.heroku.util.SearchUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;

// 欄位對應翻譯器
public class KeyMappingTranslator implements ParameterTranslator {
  private final String paramKey;
  private final String docField;

  public KeyMappingTranslator(String paramKey, String docField) {
    this.paramKey = paramKey;
    this.docField = docField;
  }

  @Override
  public Set<String> getRequestParamKeys() {
    return Set.of(paramKey);
  }

  @Override
  public Query toEsQuery(Map<String, Object> requestParam) {
    var value = requestParam.get(paramKey);
    return SearchUtils.createTermQuery(docField, value);
  }
}