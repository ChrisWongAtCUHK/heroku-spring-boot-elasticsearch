package com.heroku.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.heroku.model.Student;
import com.heroku.parameter.StudentRequestParameter;
import com.heroku.repository.StudentEsRepository;

@RestController
public class EsController {

  @Autowired
  private StudentEsRepository studentEsRepository;

  @PostMapping("/students")
  public ResponseEntity<String> insert(@RequestBody Student student) {
    studentEsRepository.insert(student);
    return ResponseEntity.ok("OK");
  }

  @GetMapping("/students")
  public ResponseEntity<List<Student>> search(@ModelAttribute StudentRequestParameter param) {
    var students = studentEsRepository.search(param, Student.class);
    return ResponseEntity.ok(students);
  }
}