package com.heroku.parameter;

public class StudentRequestParameter extends RequestParameter {
  private Integer grade;

  public Integer getGrade() {
    return grade;
  }

  public void setGrade(Integer grade) {
    this.grade = grade;
  }
}
