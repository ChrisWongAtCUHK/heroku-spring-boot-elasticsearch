# [【Elasticsearch】導入到 Spring Boot 並使用 Java API Client 實作 CRUD](https://ithelp.ithome.com.tw/articles/10338652)

## 快速開始 (使用 Docker)
```
docker run -p 9200:9200 -p 9300:9300 -e "discovery.type=single-node" docker.elastic.co/elasticsearch/elasticsearch:8.15.3
```
```
docker exec -it <container_id> bin/elasticsearch-reset-password -u elastic
```
```
curl -u elastic:"<password>" -k https://localhost:9200

```

# [【Elasticsearch】使用 Java API Client 建立搜尋條件與排序方式](https://ithelp.ithome.com.tw/articles/10339218)
  
## AND 邏輯
假設 document 的結構如下。
```
{
    "id": "100",
    "name": "Vincent",
    "grade": 3,
    "department": "資訊管理系"
}
```
以下範例程式所建立的搜尋條件，是「年級落在 2 ~ 4」且「科系為資訊管理系」。
```
Query gradeQuery = SearchUtils.createRangeQuery("grade", 2, 4);
Query departmentQuery = SearchUtils.createTermQuery("department.keyword", "資訊管理系");

Query allQuery = new BoolQuery.Builder()
    .filter(List.of(gradeQuery, departmentQuery))
    .build()
    ._toQuery();
```

## OR 邏輯
假設 document 的結構如下。
```
{
    "id": "100",
    "name": "Vincent",
    "department": "應用外語系",
    "englishCertificate": {
        "type": "TOEIC",
        "issuedDate": "2023-01-01"
    }
}
```
以下範例程式所建立的搜尋條件，是「擁有多益證書」或「科系為應用外語系」。
```
Query certificateQuery = SearchUtils.createTermQuery("englishCertificate.type.keyword", "TOEIC");
Query departmentQuery = SearchUtils.createTermQuery("department.keyword", "應用外語系");

Query allQuery = new BoolQuery.Builder()
        .should(List.of(certificateQuery, departmentQuery))
        .build()
        ._toQuery();
```

## NOT 邏輯
假設 document 的結構如下。
```
{
    "id": "100",
    "name": "Vincent",
    "grade": 1
}
```
以下範例程式所建立的搜尋條件為「非 1 年級」。
```
Query gradeQuery = SearchUtils.createTermQuery("grade", 1);
Query allQuery = new BoolQuery.Builder()
        .mustNot(gradeQuery)
        .build()
        ._toQuery();
```

# [【Elasticsearch】使用 Java API Client 完成簡易搜尋框架（上）](https://ithelp.ithome.com.tw/articles/10339546)
API 使用範例
```
GET http://localhost:5000/students
?grade=2
&sortFields=conductScore,name
&sortOrder=desc,asc
&from=0
&size=30
```
以上 query string 的搜尋條件為：
- 年級為 2
- 第一排序方式為依操行分數遞減
- 第二排序方式為依名字遞增
- 分頁方式為取前 30 筆資料

# [【Elasticsearch】使用 Java API Client 完成簡易搜尋框架（下）](https://ithelp.ithome.com.tw/articles/10340019)