package com.heroku.parameter;

public class StudentRequestParameter extends RequestParameter {
  private Integer gradeFrom;
  private Integer gradeTo;
  private String engCert;
  private Boolean bloodTypeExist;

  public Integer getGradeFrom() {
    return gradeFrom;
  }

  public void setGradeFrom(Integer gradeFrom) {
    this.gradeFrom = gradeFrom;
  }

  public Integer getGradeTo() {
    return gradeTo;
  }

  public void setGradeTo(Integer gradeTo) {
    this.gradeTo = gradeTo;
  }

  public String getEngCert() {
    return engCert;
  }

  public void setEngCert(String engCert) {
    this.engCert = engCert;
  }

  public Boolean getBloodTypeExist() {
    return bloodTypeExist;
  }

  public void setBloodTypeExist(Boolean bloodTypeExist) {
    this.bloodTypeExist = bloodTypeExist;
  }

}
