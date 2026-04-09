package com.heroku.parameter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class RequestParameter {

  @JsonIgnore
  private String searchText;

  @JsonIgnore
  private Integer from;

  @JsonIgnore
  private Integer size;

  @JsonIgnore
  private List<String> sortFields;

  @JsonIgnore
  private List<String> sortOrders;

  @JsonIgnore
  public Map<String, Object> getCustomizedParamMap() {
    try {
      var customizedParamMap = new ObjectMapper().convertValue(
          this,
          new TypeReference<Map<String, Object>>() {
          });

      return customizedParamMap;
    } catch (Exception e) {
      return null;
    }
  }

  public String getSearchText() {
    return searchText;
  }

  public void setSearchText(String searchText) {
    this.searchText = searchText;
  }

  public Integer getFrom() {
    return from;
  }

  public void setFrom(Integer from) {
    this.from = from;
  }

  public Integer getSize() {
    return size;
  }

  public void setSize(Integer size) {
    this.size = size;
  }

  public List<String> getSortFields() {
    return sortFields;
  }

  public void setSortFields(List<String> sortFields) {
    this.sortFields = sortFields;
  }

  public List<String> getSortOrders() {
    return sortOrders;
  }

  public void setSortOrders(List<String> sortOrders) {
    this.sortOrders = sortOrders;
  }
}
