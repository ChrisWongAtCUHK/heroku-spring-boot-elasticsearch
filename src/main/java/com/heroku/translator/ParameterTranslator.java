package com.heroku.translator;

import java.util.Map;
import java.util.Set;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;

public interface ParameterTranslator {
  Set<String> getRequestParamKeys();

  Query toEsQuery(Map<String, Object> requestParam);
}
