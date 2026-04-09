package com.heroku.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.heroku.model.Student;
import com.heroku.repository.StudentEsRepository;

import co.elastic.clients.elasticsearch._types.ElasticsearchException;

@RestController
public class EsController {

  @Autowired
  private StudentEsRepository studentEsRepository;

  @PostMapping("/students")
  public ResponseEntity<String> insert(@RequestBody Student student) {
    studentEsRepository.insert(student);
    return ResponseEntity.ok("OK");
  }

  @GetMapping("/students/{id}")
  public ResponseEntity<Student> search(@PathVariable String id) throws ElasticsearchException, IOException {
    var student = studentEsRepository.search(Student.class, "student", id);
    return ResponseEntity.ok(student);
  }
}