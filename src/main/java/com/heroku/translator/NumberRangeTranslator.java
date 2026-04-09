package com.heroku.translator;

import java.util.Map;
import java.util.Set;

import com.heroku.util.SearchUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;

// 數值範圍翻譯器
public class NumberRangeTranslator implements ParameterTranslator {
  private final String docField;
  private final String gteKey;
  private final String lteKey;

  public NumberRangeTranslator(String gteKey, String lteKey, String docField) {
    this.gteKey = gteKey;
    this.lteKey = lteKey;
    this.docField = docField;
  }

  @Override
  public Set<String> getRequestParamKeys() {
    return Set.of(gteKey, lteKey);
  }

  @Override
  public Query toEsQuery(Map<String, Object> requestParam) {
    var gteValue = (Integer) requestParam.get(gteKey);
    var lteValue = (Integer) requestParam.get(lteKey);

    return SearchUtils.createRangeQuery(docField, gteValue, lteValue);
  }
}